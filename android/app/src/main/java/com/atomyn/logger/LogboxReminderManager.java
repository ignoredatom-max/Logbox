package com.atomyn.logger;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Manages local Watchlist & Planned Watch Date notifications in Logbox APK.
 * Supports daytime scheduled reminders, multi-slot release reminders, and
 * persistent per-title notification dismissal directly from notification shade actions.
 */
public final class LogboxReminderManager {
    public static final String CHANNEL_ID = "logbox_updates";
    public static final String ACTION_FIRE_REMINDER = "com.atomyn.logger.ACTION_FIRE_REMINDER";
    public static final String ACTION_DISMISS_REMINDER = "com.atomyn.logger.ACTION_DISMISS_REMINDER";
    public static final String EXTRA_REMINDER_KEY = "reminder_key";
    public static final String EXTRA_ITEM_KEY = "item_key";
    public static final String EXTRA_NOTIF_ID = "notif_id";

    private static final String PREFS_NAME = "logbox_reminders_prefs";
    private static final String KEY_SCHEDULED_JSON = "scheduled_json";
    private static final String KEY_DISMISSED_JSON = "dismissed_items_json";
    private static final String KEY_ALARM_PREFIX = "alarm_item_";

    private LogboxReminderManager() {}

    public static void ensureChannel(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) {
            return;
        }
        NotificationChannel existing = nm.getNotificationChannel(CHANNEL_ID);
        if (existing == null) {
            NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID,
                "Watchlist & Calendar",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            ch.setDescription("Planned watch nights, releases, and India OTT alerts");
            nm.createNotificationChannel(ch);
        }
    }

    private static JSONObject loadDismissedObject(SharedPreferences prefs) {
        try {
            String raw = prefs.getString(KEY_DISMISSED_JSON, "{}");
            return new JSONObject(raw == null || raw.trim().isEmpty() ? "{}" : raw);
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    public static boolean isItemDismissed(Context context, String itemKey) {
        if (context == null || itemKey == null || itemKey.trim().isEmpty()) {
            return false;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONObject dismissed = loadDismissedObject(prefs);
        return dismissed.has(itemKey.trim());
    }

    public static String getDismissedKeysJson(Context context) {
        if (context == null) {
            return "{}";
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return loadDismissedObject(prefs).toString();
    }

    public static void dismissItemNotifications(Context context, String itemKey, int notifId) {
        if (context == null) {
            return;
        }
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null && notifId != 0) {
            try { nm.cancel(notifId); } catch (Throwable ignored) {}
        }
        String cleanItemKey = itemKey != null ? itemKey.trim() : "";
        if (cleanItemKey.isEmpty()) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        SharedPreferences.Editor editor = prefs.edit();

        JSONObject dismissed = loadDismissedObject(prefs);
        try {
            dismissed.put(cleanItemKey, System.currentTimeMillis());
            if (dismissed.length() > 500) {
                List<String> keys = new ArrayList<>();
                Iterator<String> it = dismissed.keys();
                while (it.hasNext()) keys.add(it.next());
                keys.sort((a, b) -> Long.compare(dismissed.optLong(a, 0L), dismissed.optLong(b, 0L)));
                for (int i = 0; i < keys.size() - 500; i++) {
                    dismissed.remove(keys.get(i));
                }
            }
            editor.putString(KEY_DISMISSED_JSON, dismissed.toString());
        } catch (Throwable ignored) {}

        // Cancel all alarms & notifications belonging to this itemKey
        try {
            String raw = prefs.getString(KEY_SCHEDULED_JSON, "[]");
            JSONArray oldArr = new JSONArray(raw);
            JSONArray keptArr = new JSONArray();
            for (int i = 0; i < oldArr.length(); i++) {
                JSONObject obj = oldArr.optJSONObject(i);
                if (obj == null) continue;
                String objKey = obj.optString("key", "");
                String objItemKey = obj.optString("itemKey", "").trim();
                if (cleanItemKey.equals(objItemKey) && !objKey.isEmpty()) {
                    cancelAlarmForKey(context, am, objKey);
                    editor.remove(KEY_ALARM_PREFIX + objKey);
                    if (nm != null) {
                        try { nm.cancel(objKey.hashCode()); } catch (Throwable ignored) {}
                    }
                } else {
                    keptArr.put(obj);
                }
            }
            editor.putString(KEY_SCHEDULED_JSON, keptArr.toString());
        } catch (Throwable ignored) {}

        if (nm != null) {
            try { nm.cancel(cleanItemKey.hashCode()); } catch (Throwable ignored) {}
        }
        editor.apply();
    }

    public static void syncScheduledReminders(Context context, String remindersJson) {
        if (context == null) {
            return;
        }
        ensureChannel(context);
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        JSONObject dismissed = loadDismissedObject(prefs);

        // Cancel previously scheduled alarms cleanly
        String oldRaw = prefs.getString(KEY_SCHEDULED_JSON, "[]");
        SharedPreferences.Editor editor = prefs.edit();
        try {
            JSONArray oldArr = new JSONArray(oldRaw);
            for (int i = 0; i < oldArr.length(); i++) {
                JSONObject obj = oldArr.optJSONObject(i);
                if (obj == null) continue;
                String oldKey = obj.optString("key", "");
                if (!oldKey.isEmpty()) {
                    cancelAlarmForKey(context, am, oldKey);
                    editor.remove(KEY_ALARM_PREFIX + oldKey);
                }
            }
        } catch (Throwable ignored) {}

        String safeJson = (remindersJson == null || remindersJson.trim().isEmpty()) ? "[]" : remindersJson;
        JSONArray filteredArr = new JSONArray();
        long now = System.currentTimeMillis();

        try {
            JSONArray arr = new JSONArray(safeJson);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String key = obj.optString("key", "");
                String itemKey = obj.optString("itemKey", "").trim();
                long fireAtMs = obj.optLong("fireAtMs", 0L);
                if (!itemKey.isEmpty() && dismissed.has(itemKey)) {
                    continue;
                }
                if (key.isEmpty() || fireAtMs <= now) continue;
                filteredArr.put(obj);
                editor.putString(KEY_ALARM_PREFIX + key, obj.toString());
                scheduleAlarm(context, am, key, fireAtMs);
            }
        } catch (Throwable ignored) {}

        editor.putString(KEY_SCHEDULED_JSON, filteredArr.toString());
        editor.apply();
    }

    public static void rescheduleAllFromPrefs(Context context) {
        if (context == null) {
            return;
        }
        ensureChannel(context);
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        JSONObject dismissed = loadDismissedObject(prefs);
        String raw = prefs.getString(KEY_SCHEDULED_JSON, "[]");
        long now = System.currentTimeMillis();
        long maxMissedWindow = 6L * 60L * 60L * 1000L;

        // Track at most the latest missed alarm per itemKey on reboot recovery
        Map<String, JSONObject> latestMissedByItem = new HashMap<>();

        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String key = obj.optString("key", "");
                String itemKey = obj.optString("itemKey", "").trim();
                long fireAtMs = obj.optLong("fireAtMs", 0L);
                if (key.isEmpty()) continue;
                if (!itemKey.isEmpty() && dismissed.has(itemKey)) {
                    prefs.edit().remove(KEY_ALARM_PREFIX + key).apply();
                    continue;
                }
                if (fireAtMs > now) {
                    prefs.edit().putString(KEY_ALARM_PREFIX + key, obj.toString()).apply();
                    scheduleAlarm(context, am, key, fireAtMs);
                } else if ((now - fireAtMs) <= maxMissedWindow) {
                    String storedRaw = prefs.getString(KEY_ALARM_PREFIX + key, "");
                    if (!storedRaw.isEmpty()) {
                        String groupKey = itemKey.isEmpty() ? key : itemKey;
                        JSONObject prev = latestMissedByItem.get(groupKey);
                        if (prev == null || fireAtMs > prev.optLong("fireAtMs", 0L)) {
                            latestMissedByItem.put(groupKey, obj);
                        }
                    }
                    prefs.edit().remove(KEY_ALARM_PREFIX + key).apply();
                }
            }
            for (JSONObject missedObj : latestMissedByItem.values()) {
                String k = missedObj.optString("key", "");
                String ik = missedObj.optString("itemKey", "");
                String title = missedObj.optString("title", "Logbox");
                String body = missedObj.optString("body", "Watchlist reminder");
                String mediaJson = missedObj.optString("mediaJson", "");
                boolean allowDismiss = missedObj.optBoolean("allowDismiss", !ik.isEmpty());
                showImmediateNotification(context, k, title, body, mediaJson, ik, allowDismiss);
            }
        } catch (Throwable ignored) {}
    }

    public static void showStoredReminder(Context context, String key) {
        if (context == null || key == null || key.isEmpty()) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String itemRaw = prefs.getString(KEY_ALARM_PREFIX + key, "");
        if (itemRaw.isEmpty()) {
            return;
        }
        prefs.edit().remove(KEY_ALARM_PREFIX + key).apply();
        try {
            JSONObject obj = new JSONObject(itemRaw);
            String itemKey = obj.optString("itemKey", "").trim();
            if (!itemKey.isEmpty() && isItemDismissed(context, itemKey)) {
                return;
            }
            String title = obj.optString("title", "Logbox");
            String body = obj.optString("body", "Watchlist reminder");
            String mediaJson = obj.optString("mediaJson", "");
            boolean allowDismiss = obj.optBoolean("allowDismiss", !itemKey.isEmpty());
            showImmediateNotification(context, key, title, body, mediaJson, itemKey, allowDismiss);
        } catch (Throwable ignored) {}
    }

    public static void showImmediateNotification(Context context, String key, String title, String body, String mediaJson) {
        showImmediateNotification(context, key, title, body, mediaJson, "", false);
    }

    public static void showImmediateNotification(Context context, String key, String title, String body, String mediaJson, String itemKey, boolean allowDismiss) {
        if (context == null || title == null || title.trim().isEmpty()) {
            return;
        }
        String cleanItemKey = itemKey != null ? itemKey.trim() : "";
        if (!cleanItemKey.isEmpty() && isItemDismissed(context, cleanItemKey)) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 33) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        ensureChannel(context);
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) {
            return;
        }

        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (mediaJson != null && !mediaJson.trim().isEmpty()) {
            launchIntent.setAction(PosterWidgetManager.ACTION_OPEN_WIDGET_ENTRY);
            launchIntent.putExtra(PosterWidgetManager.EXTRA_WIDGET_ENTRY_JSON, mediaJson);
        }

        String groupOrKey = !cleanItemKey.isEmpty() ? cleanItemKey : (key != null ? key : String.valueOf(System.currentTimeMillis()));
        int notifId = groupOrKey.hashCode();
        int contentReqCode = ("open:" + groupOrKey).hashCode();
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent contentPi = PendingIntent.getActivity(context, contentReqCode, launchIntent, flags);

        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            ? new Notification.Builder(context, CHANNEL_ID)
            : new Notification.Builder(context);

        builder.setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body != null && !body.isEmpty() ? body : "Watchlist update")
            .setAutoCancel(true)
            .setContentIntent(contentPi);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            builder.setColor(Color.parseColor("#191C20"));
        }

        if (allowDismiss && !cleanItemKey.isEmpty()) {
            Intent dismissIntent = new Intent(context, LogboxReminderReceiver.class);
            dismissIntent.setAction(ACTION_DISMISS_REMINDER);
            dismissIntent.putExtra(EXTRA_ITEM_KEY, cleanItemKey);
            dismissIntent.putExtra(EXTRA_NOTIF_ID, notifId);
            int dismissReqCode = ("dismiss:" + groupOrKey).hashCode();
            PendingIntent dismissPi = PendingIntent.getBroadcast(context, dismissReqCode, dismissIntent, flags);
            builder.addAction(0, "Dismiss", dismissPi);
        }

        nm.notify(notifId, builder.build());
    }

    private static PendingIntent buildAlarmPendingIntent(Context context, String key, boolean noCreate) {
        Intent intent = new Intent(context, LogboxReminderReceiver.class);
        intent.setAction(ACTION_FIRE_REMINDER);
        intent.putExtra(EXTRA_REMINDER_KEY, key);
        int flags = (noCreate ? PendingIntent.FLAG_NO_CREATE : PendingIntent.FLAG_UPDATE_CURRENT)
            | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        return PendingIntent.getBroadcast(context, key.hashCode(), intent, flags);
    }

    private static void scheduleAlarm(Context context, AlarmManager am, String key, long fireAtMs) {
        if (am == null) return;
        PendingIntent pi = buildAlarmPendingIntent(context, key, false);
        if (pi == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fireAtMs, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, fireAtMs, pi);
            }
        } catch (Throwable ignored) {}
    }

    private static void cancelAlarmForKey(Context context, AlarmManager am, String key) {
        PendingIntent pi = buildAlarmPendingIntent(context, key, true);
        if (pi != null) {
            if (am != null) {
                try { am.cancel(pi); } catch (Throwable ignored) {}
            }
            pi.cancel();
        }
    }
}
