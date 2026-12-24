package com.atomyn.logger;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Coordinates Logbox Poster Widget persistence, hourly poster rotation,
 * full-deck cyclic shuffling without premature repeats, maximum-API-resolution
 * poster caching, and RemoteViews updates.
 */
public final class PosterWidgetManager {
    public static final String POSTER_DIR = "widget_posters";
    public static final String ACTION_OPEN_WIDGET_ENTRY = "com.atomyn.logger.OPEN_WIDGET_ENTRY";
    public static final String EXTRA_WIDGET_ENTRY_JSON = "widget_entry_json";

    private static final String PREFS_NAME = "logbox_widget_prefs";
    private static final String KEY_ENTRIES_JSON = "entries_json";
    private static final String KEY_ENTRIES_SIG = "entries_sig";
    private static final String KEY_CURRENT_INDEX = "current_index";
    private static final String KEY_LAST_ROTATE_MS = "last_rotate_ms";

    // 50 minutes prevents skipping a cycle when JobScheduler/AppWidget flexes slightly early
    private static final long ROTATE_INTERVAL_MS = 50L * 60L * 1000L;
    private static final int CONNECT_TIMEOUT_MS = 4500;
    private static final int READ_TIMEOUT_MS = 6500;
    private static final int MAX_POSTER_WIDTH = 900;
    private static final int MAX_POSTER_HEIGHT = 1350;
    private static final int JPEG_QUALITY = 94;
    private static final int MAX_DOWNLOAD_BYTES = 16 * 1024 * 1024;
    private static final int PREFETCH_AHEAD_COUNT = 2;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final ExecutorService PREWARM_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final AtomicInteger PREWARM_GENERATION = new AtomicInteger(0);
    private static final Object FILE_WRITE_LOCK = new Object();

    private PosterWidgetManager() {
    }

    public static void syncEntriesFromJs(Context context, String entriesJson) {
        if (context == null) {
            return;
        }
        final Context appCtx = context.getApplicationContext();
        final String rawJson = (entriesJson == null || entriesJson.trim().isEmpty()) ? "[]" : entriesJson;
        IO_EXECUTOR.execute(() -> {
            try {
                JSONArray incomingRaw = new JSONArray(rawJson);
                JSONArray incoming = deduplicateEntries(incomingRaw);
                String newSig = buildSignature(incoming);
                SharedPreferences prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                String prevSig = prefs.getString(KEY_ENTRIES_SIG, "");
                boolean listChanged = !newSig.equals(prevSig);

                if (listChanged) {
                    int prevIdx = prefs.getInt(KEY_CURRENT_INDEX, 0);
                    String prevEntriesRaw = prefs.getString(KEY_ENTRIES_JSON, "[]");
                    JSONArray reconciled = reconcileCycleOrder(prevEntriesRaw, prevIdx, incoming);
                    int nextIdx = resolvePreservedIndex(prevEntriesRaw, prevIdx, reconciled);
                    long lastRotate = prefs.getLong(KEY_LAST_ROTATE_MS, 0L);
                    if (lastRotate <= 0L || reconciled.length() == 0) {
                        lastRotate = System.currentTimeMillis();
                    }
                    prefs.edit()
                        .putString(KEY_ENTRIES_JSON, reconciled.toString())
                        .putString(KEY_ENTRIES_SIG, newSig)
                        .putInt(KEY_CURRENT_INDEX, nextIdx)
                        .putLong(KEY_LAST_ROTATE_MS, lastRotate)
                        .apply();
                    pruneUnusedPosters(appCtx, reconciled);
                }

                JSONArray activeEntries = new JSONArray(prefs.getString(KEY_ENTRIES_JSON, "[]"));
                int activeIdx = clampIndex(prefs.getInt(KEY_CURRENT_INDEX, 0), activeEntries.length());
                if (activeEntries.length() > 0) {
                    scheduleFullDeckWarm(appCtx, activeEntries, activeIdx);
                }

                int[] widgetIds = getWidgetIds(appCtx);
                if (widgetIds.length == 0) {
                    return;
                }
                if (activeEntries.length() == 0) {
                    PosterRotateJobService.cancel(appCtx);
                    pushEmptyWidgets(appCtx, widgetIds);
                    return;
                }
                PosterRotateJobService.schedule(appCtx);
                if (listChanged || !hasCurrentCachedPoster(appCtx, activeEntries, activeIdx)) {
                    renderCurrentAndPrefetch(appCtx, widgetIds, 0, false);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static void handleUpdateAsync(Context context, int[] widgetIds, boolean checkRotation, Runnable onComplete) {
        handleInternalAsync(context, widgetIds, 0, checkRotation, onComplete);
    }

    public static void handleStepAsync(Context context, int stepDelta, Runnable onComplete) {
        handleInternalAsync(context, null, stepDelta, false, onComplete);
    }

    private static void handleInternalAsync(
        Context context,
        int[] widgetIds,
        int stepDelta,
        boolean checkRotation,
        Runnable onComplete
    ) {
        if (context == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        final Context appCtx = context.getApplicationContext();
        final int[] explicitIds = widgetIds;
        IO_EXECUTOR.execute(() -> {
            try {
                renderCurrentAndPrefetch(appCtx, explicitIds, stepDelta, checkRotation);
            } catch (Throwable ignored) {
            } finally {
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
    }

    public static int[] getWidgetIds(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        if (mgr == null) {
            return new int[0];
        }
        return mgr.getAppWidgetIds(new ComponentName(context, PosterWidgetProvider.class));
    }

    private static void renderCurrentAndPrefetch(Context ctx, int[] explicitIds, int stepDelta, boolean checkRotation) {
        int[] targetIds = (explicitIds != null && explicitIds.length > 0) ? explicitIds : getWidgetIds(ctx);
        if (targetIds.length == 0) {
            return;
        }
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONArray entries;
        try {
            entries = new JSONArray(prefs.getString(KEY_ENTRIES_JSON, "[]"));
        } catch (Throwable e) {
            entries = new JSONArray();
        }
        int count = entries.length();
        if (count == 0) {
            PosterRotateJobService.cancel(ctx);
            pushEmptyWidgets(ctx, targetIds);
            return;
        }
        PosterRotateJobService.schedule(ctx);

        int idx = clampIndex(prefs.getInt(KEY_CURRENT_INDEX, 0), count);
        long now = System.currentTimeMillis();
        long lastRotate = prefs.getLong(KEY_LAST_ROTATE_MS, 0L);

        boolean shouldRotateHourly = (stepDelta == 0 && checkRotation && lastRotate > 0L && (now - lastRotate) >= ROTATE_INTERVAL_MS && count > 1);
        int effectiveStep = (stepDelta != 0) ? stepDelta : (shouldRotateHourly ? 1 : 0);

        if (effectiveStep != 0 && count > 1) {
            if (effectiveStep > 0) {
                int rawNext = idx + effectiveStep;
                if (rawNext >= count) {
                    JSONObject lastShown = entries.optJSONObject(idx);
                    entries = shuffleFreshCycle(entries, lastShown);
                    idx = rawNext % count;
                    prefs.edit()
                        .putString(KEY_ENTRIES_JSON, entries.toString())
                        .putInt(KEY_CURRENT_INDEX, idx)
                        .putLong(KEY_LAST_ROTATE_MS, now)
                        .apply();
                } else {
                    idx = rawNext;
                    prefs.edit()
                        .putInt(KEY_CURRENT_INDEX, idx)
                        .putLong(KEY_LAST_ROTATE_MS, now)
                        .apply();
                }
            } else {
                idx = clampIndex(idx + effectiveStep, count);
                prefs.edit()
                    .putInt(KEY_CURRENT_INDEX, idx)
                    .putLong(KEY_LAST_ROTATE_MS, now)
                    .apply();
            }
        } else if (lastRotate <= 0L) {
            prefs.edit().putLong(KEY_LAST_ROTATE_MS, now).apply();
        }

        JSONObject activeEntry = entries.optJSONObject(idx);
        File activeFile = ensurePosterFile(ctx, activeEntry);

        // Offline resilience: if download failed for this index, scan in the requested direction for a cached poster
        if (activeFile == null && count > 1) {
            int scanDir = (stepDelta < 0) ? -1 : 1;
            for (int step = 1; step < count; step++) {
                int candidateIdx = clampIndex(idx + (step * scanDir), count);
                JSONObject candidate = entries.optJSONObject(candidateIdx);
                File cached = getExistingPosterFile(ctx, candidate);
                if (cached != null) {
                    idx = candidateIdx;
                    activeEntry = candidate;
                    activeFile = cached;
                    prefs.edit().putInt(KEY_CURRENT_INDEX, idx).apply();
                    break;
                }
            }
        }

        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        if (mgr != null) {
            RemoteViews views = buildRemoteViews(ctx, activeFile, activeEntry, idx);
            for (int appWidgetId : targetIds) {
                mgr.updateAppWidget(appWidgetId, views);
            }
        }

        // Pre-warm neighboring posters synchronously (+/-1) and enqueue full-deck background cache
        if (count > 1) {
            int[] offsets = new int[]{1, -1};
            Set<Integer> prefetched = new HashSet<>();
            prefetched.add(idx);
            int warmed = 0;
            for (int offset : offsets) {
                if (warmed >= PREFETCH_AHEAD_COUNT) {
                    break;
                }
                int neighborIdx = clampIndex(idx + offset, count);
                if (prefetched.add(neighborIdx)) {
                    ensurePosterFile(ctx, entries.optJSONObject(neighborIdx));
                    warmed++;
                }
            }
            scheduleFullDeckWarm(ctx, entries, idx);
        }
    }

    private static void pushEmptyWidgets(Context ctx, int[] widgetIds) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        if (mgr == null || widgetIds == null) {
            return;
        }
        RemoteViews views = buildRemoteViews(ctx, null, null, 0);
        for (int appWidgetId : widgetIds) {
            mgr.updateAppWidget(appWidgetId, views);
        }
    }

    private static RemoteViews buildRemoteViews(Context ctx, File posterFile, JSONObject entry, int slotIndex) {
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget_poster);
        boolean hasPoster = (posterFile != null && posterFile.isFile() && posterFile.length() > 0L);

        if (hasPoster) {
            String v = (entry != null ? entry.optString("id", "0") : "0")
                + "_" + slotIndex + "_" + posterFile.lastModified();
            Uri contentUri = new Uri.Builder()
                .scheme("content")
                .authority(PosterContentProvider.AUTHORITY)
                .appendPath(posterFile.getName())
                .appendQueryParameter("v", v)
                .build();
            views.setViewVisibility(R.id.widgetPosterImage, View.VISIBLE);
            views.setViewVisibility(R.id.widgetPosterEmpty, View.GONE);
            views.setImageViewUri(R.id.widgetPosterImage, contentUri);
        } else {
            views.setViewVisibility(R.id.widgetPosterImage, View.GONE);
            views.setViewVisibility(R.id.widgetPosterEmpty, View.VISIBLE);
        }

        Intent tapIntent = new Intent(ctx, MainActivity.class);
        tapIntent.setAction(ACTION_OPEN_WIDGET_ENTRY);
        tapIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (entry != null) {
            tapIntent.putExtra(EXTRA_WIDGET_ENTRY_JSON, entry.toString());
        }
        int openReqCode = (entry != null ? ("entry_" + entry.optString("id", "0")).hashCode() : 1001);
        if (openReqCode == 2001 || openReqCode == 2002) {
            openReqCode += 17;
        }
        PendingIntent openPendingIntent = PendingIntent.getActivity(
            ctx,
            openReqCode,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (hasPoster) {
            views.setViewVisibility(R.id.widgetTouchZones, View.VISIBLE);
            views.setOnClickPendingIntent(R.id.widgetTapPrev, buildNavPendingIntent(ctx, PosterWidgetProvider.ACTION_WIDGET_PREV, 2001));
            views.setOnClickPendingIntent(R.id.widgetTapOpen, openPendingIntent);
            views.setOnClickPendingIntent(R.id.widgetTapNext, buildNavPendingIntent(ctx, PosterWidgetProvider.ACTION_WIDGET_NEXT, 2002));
        } else {
            views.setViewVisibility(R.id.widgetTouchZones, View.GONE);
        }
        views.setOnClickPendingIntent(android.R.id.background, openPendingIntent);
        return views;
    }

    private static PendingIntent buildNavPendingIntent(Context ctx, String action, int requestCode) {
        Intent intent = new Intent(ctx, PosterWidgetProvider.class);
        intent.setAction(action);
        intent.setPackage(ctx.getPackageName());
        return PendingIntent.getBroadcast(
            ctx,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static boolean hasCurrentCachedPoster(Context ctx, JSONArray entries, int rawIndex) {
        if (entries == null || entries.length() == 0) {
            return false;
        }
        JSONObject current = entries.optJSONObject(clampIndex(rawIndex, entries.length()));
        return getExistingPosterFile(ctx, current) != null;
    }

    private static File getExistingPosterFile(Context ctx, JSONObject entry) {
        if (entry == null) {
            return null;
        }
        File dir = new File(ctx.getFilesDir(), POSTER_DIR);
        String name = buildCacheFilename(entry);
        if (name == null) {
            return null;
        }
        File f = new File(dir, name);
        return (f.isFile() && f.length() > 0L) ? f : null;
    }

    private static File ensurePosterFile(Context ctx, JSONObject entry) {
        if (entry == null) {
            return null;
        }
        File existing = getExistingPosterFile(ctx, entry);
        if (existing != null) {
            return existing;
        }
        File dir = new File(ctx.getFilesDir(), POSTER_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            return null;
        }
        String name = buildCacheFilename(entry);
        if (name == null) {
            return null;
        }

        List<String> urls = collectCandidateUrls(entry);
        for (String urlStr : urls) {
            byte[] rawBytes = downloadBytes(urlStr);
            if (rawBytes == null || rawBytes.length == 0) {
                continue;
            }
            File outFile = new File(dir, name);
            if (decodeAndSavePoster(rawBytes, outFile)) {
                return outFile;
            }
        }
        return null;
    }

    private static List<String> collectCandidateUrls(JSONObject entry) {
        List<String> urls = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        JSONArray arr = entry.optJSONArray("urls");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                String u = arr.optString(i, "").trim();
                if (!u.isEmpty() && seen.add(u)) {
                    urls.add(u);
                }
            }
        }
        String fallback = entry.optString("poster", "").trim();
        if (!fallback.isEmpty() && seen.add(fallback)) {
            urls.add(fallback);
        }
        return urls;
    }

    private static void scheduleFullDeckWarm(Context ctx, JSONArray entries, int startIdx) {
        if (ctx == null || entries == null || entries.length() == 0) {
            return;
        }
        final Context appCtx = ctx.getApplicationContext();
        final JSONArray snapshot = entries;
        final int gen = PREWARM_GENERATION.incrementAndGet();
        PREWARM_EXECUTOR.execute(() -> {
            int count = snapshot.length();
            for (int step = 0; step < count; step++) {
                if (PREWARM_GENERATION.get() != gen) {
                    return;
                }
                int i = clampIndex(startIdx + step, count);
                JSONObject entry = snapshot.optJSONObject(i);
                if (entry != null && getExistingPosterFile(appCtx, entry) == null) {
                    ensurePosterFile(appCtx, entry);
                }
            }
        });
    }

    private static byte[] downloadBytes(String urlStr) {
        if (urlStr == null || (!urlStr.startsWith("https://") && !urlStr.startsWith("http://"))) {
            return null;
        }
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", "Logbox-Android-Widget/1.0");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            int contentLen = conn.getContentLength();
            if (contentLen > MAX_DOWNLOAD_BYTES) {
                return null;
            }
            try (InputStream in = conn.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int total = 0;
                int n;
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > MAX_DOWNLOAD_BYTES) {
                        return null;
                    }
                    out.write(buf, 0, n);
                }
                return out.toByteArray();
            }
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static boolean decodeAndSavePoster(byte[] rawBytes, File targetFile) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return false;
        }

        int sampleSize = 1;
        while ((bounds.outWidth / sampleSize) > (MAX_POSTER_WIDTH * 2)
            || (bounds.outHeight / sampleSize) > (MAX_POSTER_HEIGHT * 2)) {
            sampleSize *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, opts);
        if (decoded == null) {
            return false;
        }

        Bitmap finalBmp = decoded;
        try {
            int w = decoded.getWidth();
            int h = decoded.getHeight();
            if (w > MAX_POSTER_WIDTH || h > MAX_POSTER_HEIGHT) {
                float scale = Math.min((float) MAX_POSTER_WIDTH / w, (float) MAX_POSTER_HEIGHT / h);
                int targetW = Math.max(1, Math.round(w * scale));
                int targetH = Math.max(1, Math.round(h * scale));
                Bitmap scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true);
                if (scaled != null && scaled != decoded) {
                    finalBmp = scaled;
                    decoded.recycle();
                }
            }
            File tmp = new File(targetFile.getParentFile(), targetFile.getName() + "." + Thread.currentThread().getId() + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                if (!finalBmp.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                    return false;
                }
                fos.flush();
            }
            synchronized (FILE_WRITE_LOCK) {
                if (targetFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    targetFile.delete();
                }
                if (!tmp.renameTo(targetFile)) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                    return false;
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (!finalBmp.isRecycled()) {
                finalBmp.recycle();
            }
        }
    }

    private static void pruneUnusedPosters(Context ctx, JSONArray entries) {
        File dir = new File(ctx.getFilesDir(), POSTER_DIR);
        if (!dir.isDirectory()) {
            return;
        }
        Set<String> keepNames = new HashSet<>();
        for (int i = 0; i < entries.length(); i++) {
            String name = buildCacheFilename(entries.optJSONObject(i));
            if (name != null) {
                keepNames.add(name);
            }
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isFile() && !keepNames.contains(f.getName())) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    private static String buildCacheFilename(JSONObject entry) {
        if (entry == null) {
            return null;
        }
        String keySource = entry.optString("poster", "").trim();
        JSONArray urls = entry.optJSONArray("urls");
        if (urls != null && urls.length() > 0) {
            keySource = urls.optString(0, keySource) + "|" + keySource;
        }
        if (keySource.isEmpty()) {
            return null;
        }
        return "p_" + sha256Short(keySource) + ".jpg";
    }

    private static String sha256Short(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(12, digest.length); i++) {
                sb.append(String.format(Locale.US, "%02x", digest[i] & 0xff));
            }
            return sb.toString();
        } catch (Throwable e) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private static JSONArray deduplicateEntries(JSONArray incoming) {
        JSONArray out = new JSONArray();
        if (incoming == null || incoming.length() == 0) {
            return out;
        }
        Set<String> seenMedia = new HashSet<>();
        Set<String> seenFiles = new HashSet<>();
        for (int i = 0; i < incoming.length(); i++) {
            JSONObject obj = incoming.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String mediaKey = buildEntryIdentityKey(obj);
            String fileName = buildCacheFilename(obj);
            if (mediaKey.isEmpty() || fileName == null) {
                continue;
            }
            if (!seenMedia.add(mediaKey) || !seenFiles.add(fileName)) {
                continue;
            }
            out.put(obj);
        }
        return out;
    }

    private static String buildEntryIdentityKey(JSONObject obj) {
        if (obj == null) {
            return "";
        }
        String type = obj.optString("type", "movie").toLowerCase(Locale.US).trim();
        if ("film".equals(type)) {
            type = "movie";
        } else if ("tv".equals(type)) {
            type = "series";
        }
        long tmdb = obj.optLong("tmdbId", 0L);
        long igdb = obj.optLong("igdbId", 0L);
        if ("game".equals(type) && igdb > 0L) {
            return "game:igdb:" + igdb;
        }
        if (!"game".equals(type) && tmdb > 0L) {
            return type + ":tmdb:" + tmdb;
        }
        String normTitle = obj.optString("title", "").toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
        return type + ":title:" + normTitle;
    }

    private static JSONArray shuffleFreshCycle(JSONArray incoming, JSONObject avoidFirst) {
        JSONArray out = new JSONArray();
        if (incoming == null || incoming.length() == 0) {
            return out;
        }
        List<JSONObject> items = new ArrayList<>(incoming.length());
        for (int i = 0; i < incoming.length(); i++) {
            JSONObject obj = incoming.optJSONObject(i);
            if (obj != null) {
                items.add(obj);
            }
        }
        Collections.shuffle(items, new Random());
        if (avoidFirst != null && items.size() > 1) {
            String avoidMedia = buildEntryIdentityKey(avoidFirst);
            String avoidFile = buildCacheFilename(avoidFirst);
            JSONObject first = items.get(0);
            boolean sameFirst = (!avoidMedia.isEmpty() && avoidMedia.equals(buildEntryIdentityKey(first)))
                || (avoidFile != null && avoidFile.equals(buildCacheFilename(first)));
            if (sameFirst) {
                for (int swapIdx = 1; swapIdx < items.size(); swapIdx++) {
                    JSONObject cand = items.get(swapIdx);
                    boolean sameCand = (!avoidMedia.isEmpty() && avoidMedia.equals(buildEntryIdentityKey(cand)))
                        || (avoidFile != null && avoidFile.equals(buildCacheFilename(cand)));
                    if (!sameCand) {
                        Collections.swap(items, 0, swapIdx);
                        break;
                    }
                }
            }
        }
        for (JSONObject item : items) {
            out.put(item);
        }
        return out;
    }

    private static JSONArray reconcileCycleOrder(String prevEntriesRaw, int prevIdx, JSONArray incoming) {
        if (incoming == null || incoming.length() == 0) {
            return new JSONArray();
        }
        try {
            JSONArray prevArr = new JSONArray(prevEntriesRaw);
            if (prevArr.length() == 0) {
                return shuffleFreshCycle(incoming, null);
            }
            Map<String, JSONObject> incomingMap = new HashMap<>();
            List<String> incomingOrder = new ArrayList<>();
            for (int i = 0; i < incoming.length(); i++) {
                JSONObject obj = incoming.optJSONObject(i);
                String k = buildEntryIdentityKey(obj);
                if (obj != null && !k.isEmpty()) {
                    incomingMap.put(k, obj);
                    incomingOrder.add(k);
                }
            }
            int clampedPrev = clampIndex(prevIdx, prevArr.length());
            List<JSONObject> shownPortion = new ArrayList<>();
            List<JSONObject> remainingPortion = new ArrayList<>();
            Set<String> placedKeys = new HashSet<>();
            for (int i = 0; i < prevArr.length(); i++) {
                String k = buildEntryIdentityKey(prevArr.optJSONObject(i));
                if (k.isEmpty() || !incomingMap.containsKey(k) || !placedKeys.add(k)) {
                    continue;
                }
                JSONObject updated = incomingMap.get(k);
                if (i <= clampedPrev) {
                    shownPortion.add(updated);
                } else {
                    remainingPortion.add(updated);
                }
            }
            List<JSONObject> newlyAdded = new ArrayList<>();
            for (String k : incomingOrder) {
                if (placedKeys.add(k)) {
                    newlyAdded.add(incomingMap.get(k));
                }
            }
            if (!newlyAdded.isEmpty()) {
                Random rng = new Random();
                for (JSONObject item : newlyAdded) {
                    int insertPos = remainingPortion.isEmpty() ? 0 : rng.nextInt(remainingPortion.size() + 1);
                    remainingPortion.add(insertPos, item);
                }
            }
            JSONArray out = new JSONArray();
            for (JSONObject item : shownPortion) {
                out.put(item);
            }
            for (JSONObject item : remainingPortion) {
                out.put(item);
            }
            return out;
        } catch (Throwable ignored) {
            return shuffleFreshCycle(incoming, null);
        }
    }

    private static String buildSignature(JSONArray arr) {
        if (arr == null || arr.length() == 0) {
            return "v3_deck:0";
        }
        String[] parts = new String[arr.length()];
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            String key = buildEntryIdentityKey(obj);
            String file = buildCacheFilename(obj);
            parts[i] = key + "|" + (file != null ? file : "");
        }
        Arrays.sort(parts);
        StringBuilder sb = new StringBuilder();
        sb.append("v3_deck:").append(parts.length).append(':');
        for (String p : parts) {
            sb.append(p).append(';');
        }
        return sha256Short(sb.toString());
    }

    private static int resolvePreservedIndex(String prevEntriesRaw, int prevIdx, JSONArray nextEntries) {
        if (nextEntries == null || nextEntries.length() == 0) {
            return 0;
        }
        try {
            JSONArray prevArr = new JSONArray(prevEntriesRaw);
            if (prevArr.length() == 0) {
                return 0;
            }
            JSONObject curr = prevArr.optJSONObject(clampIndex(prevIdx, prevArr.length()));
            if (curr == null) {
                return 0;
            }
            String targetIdentity = buildEntryIdentityKey(curr);
            if (!targetIdentity.isEmpty()) {
                for (int i = 0; i < nextEntries.length(); i++) {
                    JSONObject cand = nextEntries.optJSONObject(i);
                    if (cand != null && targetIdentity.equals(buildEntryIdentityKey(cand))) {
                        return i;
                    }
                }
            }
            String targetId = curr.optString("id", "");
            if (!targetId.isEmpty()) {
                for (int i = 0; i < nextEntries.length(); i++) {
                    JSONObject cand = nextEntries.optJSONObject(i);
                    if (cand != null && targetId.equals(cand.optString("id", ""))) {
                        return i;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return clampIndex(prevIdx, nextEntries.length());
    }

    private static int clampIndex(int idx, int count) {
        if (count <= 0) {
            return 0;
        }
        int mod = idx % count;
        return mod < 0 ? (mod + count) : mod;
    }
}
