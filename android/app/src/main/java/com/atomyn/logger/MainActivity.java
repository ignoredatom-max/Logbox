package com.atomyn.logger;

import android.app.SearchManager;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.hardware.display.DisplayManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Display;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import java.util.List;

public class MainActivity extends BridgeActivity {
    private boolean displayModeApplied = false;
    private final int appBgColor = Color.parseColor("#191C20");
    private int statusBarColor = Color.parseColor("#111318");
    private int statusBarHeightPx = 0;
    private boolean lastImeVisible = false;
    private long lastProgrammaticImeHideAtMs = 0L;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Bitmap resumeSnapshotBitmap = null;
    private ImageView resumeSnapshotView = null;
    private long resumeCaptureSeq = 0L;
    private boolean activityWasStopped = false;
    private Runnable pendingSnapshotDismissRunnable = null;
    private String pendingWidgetEntryJson = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ensureFirebaseInitialized();
        super.onCreate(savedInstanceState);
        captureWidgetIntent(getIntent());
        configureSystemWindow();
        configureWebViewPersistence();
        enableHighRefreshRate(true);
        setupNativeImeBridge();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        captureWidgetIntent(intent);
        dispatchPendingWidgetTapToWebView();
    }

    private synchronized void captureWidgetIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        String action = intent.getAction();
        if (PosterWidgetManager.ACTION_OPEN_WIDGET_ENTRY.equals(action)
                && intent.hasExtra(PosterWidgetManager.EXTRA_WIDGET_ENTRY_JSON)) {
            String json = intent.getStringExtra(PosterWidgetManager.EXTRA_WIDGET_ENTRY_JSON);
            if (json != null && !json.trim().isEmpty()) {
                pendingWidgetEntryJson = json;
            }
            intent.removeExtra(PosterWidgetManager.EXTRA_WIDGET_ENTRY_JSON);
        }
    }

    private synchronized String takePendingWidgetEntryJson() {
        String out = pendingWidgetEntryJson;
        pendingWidgetEntryJson = null;
        return out == null ? "" : out;
    }

    private void dispatchPendingWidgetTapToWebView() {
        final String payload;
        synchronized (this) {
            payload = pendingWidgetEntryJson;
        }
        if (payload == null || payload.isEmpty()) {
            return;
        }
        runOnUiThread(() -> {
            try {
                final android.webkit.WebView webView = (getBridge() != null) ? getBridge().getWebView() : null;
                if (webView == null) {
                    return;
                }
                final String js = "if (typeof window.__handleNativeWidgetTap === 'function') { window.__handleNativeWidgetTap("
                    + org.json.JSONObject.quote(payload)
                    + "); }";
                webView.evaluateJavascript(js, null);
            } catch (Throwable ignored) {
            }
        });
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        enableHighRefreshRate(!displayModeApplied);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (activityWasStopped && resumeSnapshotView != null && resumeSnapshotView.getVisibility() == View.VISIBLE) {
            resumeSnapshotView.bringToFront();
        }
    }

    @Override
    public void onPause() {
        activityWasStopped = false;
        captureResumeSnapshot();
        super.onPause();
    }

    @Override
    public void onStop() {
        activityWasStopped = true;
        showResumeSnapshotOverlay();
        super.onStop();
    }

    @Override
    public void onResume() {
        super.onResume();
        enableHighRefreshRate(false);
        releaseResumeSnapshotAfterWebViewReady();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            clearResumeSnapshotImmediate();
        }
    }

    @Override
    public void onDestroy() {
        clearResumeSnapshotImmediate();
        super.onDestroy();
    }

    /**
     * Retains WebView offscreen pre-rastering and renderer priority without wrapping the
     * WebView in a redundant Android View hardware layer FBO (which gets purged on
     * multi-minute background trims and causes a blank frame until reallocated).
     */
    private void configureWebViewPersistence() {
        try {
            WebView webView = (getBridge() != null) ? getBridge().getWebView() : null;
            if (webView == null) {
                return;
            }
            webView.setBackgroundColor(appBgColor);
            webView.setLayerType(View.LAYER_TYPE_NONE, null);
            webView.setVerticalScrollBarEnabled(false);
            webView.setHorizontalScrollBarEnabled(false);
            WebSettings settings = webView.getSettings();
            if (settings != null) {
                settings.setMediaPlaybackRequiresUserGesture(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    settings.setOffscreenPreRaster(true);
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Captures the visible WebView frame via PixelCopy right before backgrounding so a
     * multi-minute return never exposes an empty #191C20 canvas while Chromium re-uploads
     * evicted GPU compositor tiles.
     */
    private void captureResumeSnapshot() {
        cancelPendingSnapshotDismiss();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        try {
            Window window = getWindow();
            WebView webView = (getBridge() != null) ? getBridge().getWebView() : null;
            if (window == null || webView == null || webView.getWidth() <= 0 || webView.getHeight() <= 0) {
                return;
            }
            final int w = webView.getWidth();
            final int h = webView.getHeight();
            int[] loc = new int[2];
            webView.getLocationInWindow(loc);
            Rect srcRect = new Rect(loc[0], loc[1], loc[0] + w, loc[1] + h);
            if (srcRect.width() <= 0 || srcRect.height() <= 0) {
                return;
            }
            final Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            final long seq = ++resumeCaptureSeq;
            PixelCopy.request(window, srcRect, bmp, copyResult -> {
                if (copyResult == PixelCopy.SUCCESS && seq == resumeCaptureSeq && !isFinishing() && !isDestroyed()) {
                    if (resumeSnapshotBitmap != null && resumeSnapshotBitmap != bmp && !resumeSnapshotBitmap.isRecycled()) {
                        resumeSnapshotBitmap.recycle();
                    }
                    resumeSnapshotBitmap = bmp;
                    if (activityWasStopped) {
                        showResumeSnapshotOverlay();
                    }
                } else if (!bmp.isRecycled()) {
                    bmp.recycle();
                }
            }, mainHandler);
        } catch (Throwable ignored) {
        }
    }

    private void showResumeSnapshotOverlay() {
        if (resumeSnapshotBitmap == null || resumeSnapshotBitmap.isRecycled()) {
            return;
        }
        try {
            View content = findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) {
                return;
            }
            ViewGroup root = (ViewGroup) content;
            if (resumeSnapshotView == null) {
                resumeSnapshotView = new ImageView(this);
                resumeSnapshotView.setScaleType(ImageView.ScaleType.FIT_XY);
                resumeSnapshotView.setClickable(false);
                resumeSnapshotView.setFocusable(false);
                resumeSnapshotView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                root.addView(
                    resumeSnapshotView,
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                );
            } else if (resumeSnapshotView.getParent() != root) {
                if (resumeSnapshotView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) resumeSnapshotView.getParent()).removeView(resumeSnapshotView);
                }
                root.addView(
                    resumeSnapshotView,
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                );
            }
            resumeSnapshotView.animate().cancel();
            resumeSnapshotView.setAlpha(1f);
            resumeSnapshotView.setImageBitmap(resumeSnapshotBitmap);
            resumeSnapshotView.setVisibility(View.VISIBLE);
            resumeSnapshotView.bringToFront();
        } catch (Throwable ignored) {
        }
    }

    private void releaseResumeSnapshotAfterWebViewReady() {
        cancelPendingSnapshotDismiss();
        WebView webView = (getBridge() != null) ? getBridge().getWebView() : null;
        if (!activityWasStopped || resumeSnapshotView == null || resumeSnapshotView.getVisibility() != View.VISIBLE) {
            clearResumeSnapshotImmediate();
            return;
        }
        if (webView == null || resumeSnapshotBitmap == null || resumeSnapshotBitmap.isRecycled()
                || webView.getWidth() != resumeSnapshotBitmap.getWidth()
                || webView.getHeight() != resumeSnapshotBitmap.getHeight()) {
            clearResumeSnapshotImmediate();
            return;
        }

        final long seq = resumeCaptureSeq;
        pendingSnapshotDismissRunnable = () -> fadeOutResumeSnapshot(seq);
        mainHandler.postDelayed(pendingSnapshotDismissRunnable, 750L);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                webView.postVisualStateCallback(seq, new WebView.VisualStateCallback() {
                    @Override
                    public void onComplete(long requestId) {
                        if (requestId != resumeCaptureSeq) {
                            return;
                        }
                        mainHandler.postDelayed(() -> fadeOutResumeSnapshot(seq), 48L);
                    }
                });
            } catch (Throwable t) {
                fadeOutResumeSnapshot(seq);
            }
        } else {
            mainHandler.postDelayed(() -> fadeOutResumeSnapshot(seq), 160L);
        }
        webView.postInvalidateOnAnimation();
    }

    private void fadeOutResumeSnapshot(long seq) {
        if (seq != resumeCaptureSeq) {
            return;
        }
        cancelPendingSnapshotDismiss();
        activityWasStopped = false;
        if (resumeSnapshotView == null || resumeSnapshotView.getVisibility() != View.VISIBLE) {
            clearResumeSnapshotImmediate();
            return;
        }
        resumeSnapshotView.animate()
            .alpha(0f)
            .setDuration(110L)
            .withEndAction(() -> {
                if (seq == resumeCaptureSeq) {
                    clearResumeSnapshotImmediate();
                }
            })
            .start();
    }

    private void cancelPendingSnapshotDismiss() {
        if (pendingSnapshotDismissRunnable != null) {
            mainHandler.removeCallbacks(pendingSnapshotDismissRunnable);
            pendingSnapshotDismissRunnable = null;
        }
    }

    private void clearResumeSnapshotImmediate() {
        ++resumeCaptureSeq;
        cancelPendingSnapshotDismiss();
        activityWasStopped = false;
        if (resumeSnapshotView != null) {
            try {
                resumeSnapshotView.animate().cancel();
                resumeSnapshotView.setImageDrawable(null);
                resumeSnapshotView.setVisibility(View.GONE);
            } catch (Throwable ignored) {
            }
        }
        if (resumeSnapshotBitmap != null) {
            try {
                if (!resumeSnapshotBitmap.isRecycled()) {
                    resumeSnapshotBitmap.recycle();
                }
            } catch (Throwable ignored) {
            }
            resumeSnapshotBitmap = null;
        }
    }

    /**
     * Requests the highest refresh rate matching the display's native resolution once on
     * window setup (avoiding DisplayManager mode-switch black flashes during onResume)
     * and keeps Android 15+ Adaptive Refresh Rate at high frame rate.
     */
    private void enableHighRefreshRate(boolean updateWindowDisplayMode) {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        if (updateWindowDisplayMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Display display = window.getDecorView().getDisplay();
            if (display == null) {
                DisplayManager dm = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
                if (dm != null) {
                    display = dm.getDisplay(Display.DEFAULT_DISPLAY);
                }
            }
            if (display != null) {
                Display.Mode currentMode = display.getMode();
                Display.Mode[] supportedModes = display.getSupportedModes();
                Display.Mode bestMode = null;
                float maxHz = currentMode != null ? currentMode.getRefreshRate() : 60f;
                for (Display.Mode mode : supportedModes) {
                    boolean sameRes = currentMode == null
                        || (mode.getPhysicalWidth() == currentMode.getPhysicalWidth()
                            && mode.getPhysicalHeight() == currentMode.getPhysicalHeight());
                    if (sameRes && mode.getRefreshRate() > maxHz) {
                        maxHz = mode.getRefreshRate();
                        bestMode = mode;
                    }
                }
                if (bestMode != null) {
                    WindowManager.LayoutParams params = window.getAttributes();
                    if (params.preferredDisplayModeId != bestMode.getModeId()) {
                        params.preferredDisplayModeId = bestMode.getModeId();
                        window.setAttributes(params);
                    }
                }
                displayModeApplied = true;
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            window.getDecorView().setRequestedFrameRate(View.REQUESTED_FRAME_RATE_CATEGORY_HIGH);
            if (getBridge() != null && getBridge().getWebView() != null) {
                getBridge().getWebView().setRequestedFrameRate(View.REQUESTED_FRAME_RATE_CATEGORY_HIGH);
            }
        }
    }

    /**
     * Initializes the default FirebaseApp from Logger's Firebase project config when
     * google-services.json is absent so native plugins using FirebaseAuth.getInstance()
     * do not fail at startup.
     */
    private void ensureFirebaseInitialized() {
        try {
            Class<?> appClass = Class.forName("com.google.firebase.FirebaseApp");
            List<?> apps = (List<?>) appClass.getMethod("getApps", Context.class).invoke(null, this);
            if (apps != null && !apps.isEmpty()) {
                return;
            }
            Class<?> optionsClass = Class.forName("com.google.firebase.FirebaseOptions");
            Class<?> builderClass = Class.forName("com.google.firebase.FirebaseOptions$Builder");
            Object builder = builderClass.getDeclaredConstructor().newInstance();
            builderClass.getMethod("setApiKey", String.class).invoke(builder, "AIzaSyBie_QQ8tmHDnuosR7Goi5k7K87ft6zRXU");
            builderClass.getMethod("setApplicationId", String.class).invoke(builder, "1:966109923364:web:c4b672666c2c132e2230b1");
            builderClass.getMethod("setProjectId", String.class).invoke(builder, "movie-logs");
            builderClass.getMethod("setGcmSenderId", String.class).invoke(builder, "966109923364");
            builderClass.getMethod("setStorageBucket", String.class).invoke(builder, "movie-logs.firebasestorage.app");
            Object options = builderClass.getMethod("build").invoke(builder);
            appClass.getMethod("initializeApp", Context.class, optionsClass).invoke(null, this, options);
        } catch (Throwable ignored) {
            // Leave Firebase initialization to google-services or Web SDK if unavailable.
        }
    }

    @SuppressWarnings("deprecation")
    private void configureSystemWindow() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        WindowCompat.setDecorFitsSystemWindows(window, false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            window.setAttributes(lp);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        window.getDecorView().setBackgroundColor(appBgColor);
        if (getBridge() != null && getBridge().getWebView() != null) {
            getBridge().getWebView().setBackgroundColor(appBgColor);
        }
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(appBgColor);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }
        View contentView = findViewById(android.R.id.content);
        if (contentView != null) {
            contentView.setBackground(new Drawable() {
                private final Paint paint = new Paint();

                @Override
                public void draw(Canvas canvas) {
                    int w = getBounds().width();
                    int h = getBounds().height();
                    paint.setColor(appBgColor);
                    canvas.drawRect(0, 0, w, h, paint);
                }

                @Override
                public void setAlpha(int alpha) {}

                @Override
                public void setColorFilter(ColorFilter colorFilter) {}

                @Override
                @SuppressWarnings("deprecation")
                public int getOpacity() {
                    return PixelFormat.OPAQUE;
                }
            });
            ViewCompat.setOnApplyWindowInsetsListener(contentView, (v, windowInsets) -> {
                Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );
                Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
                boolean imeVisible = windowInsets.isVisible(WindowInsetsCompat.Type.ime());
                boolean imeWasVisible = lastImeVisible;
                lastImeVisible = imeVisible;
                int bottom = imeVisible ? Math.max(bars.bottom, ime.bottom) : bars.bottom;
                statusBarHeightPx = bars.top;
                // Keep top inset 0 so fullscreen artwork can extend behind status bar icons;
                // headers pad down via --native-safe-top injected into the WebView.
                v.setPadding(bars.left, 0, bars.right, bottom);
                v.invalidate();
                WebView webViewForInsets = (getBridge() != null) ? getBridge().getWebView() : null;
                if (webViewForInsets != null) {
                    final int cssTopPx = getStatusBarInsetCssPx();
                    webViewForInsets.post(() -> webViewForInsets.evaluateJavascript(
                        "if(window.__updateNativeSafeTop)window.__updateNativeSafeTop(" + cssTopPx + ");",
                        null
                    ));
                }
                if (imeVisible != imeWasVisible) {
                    WebView webViewForImeState = (getBridge() != null) ? getBridge().getWebView() : null;
                    if (webViewForImeState != null) {
                        final boolean finalImeVisible = imeVisible;
                        webViewForImeState.post(() -> webViewForImeState.evaluateJavascript(
                            "if(window.__onNativeImeVisibility)window.__onNativeImeVisibility(" + finalImeVisible + ");",
                            null
                        ));
                    }
                }
                if (imeWasVisible && !imeVisible && hasWindowFocus()
                        && (SystemClock.uptimeMillis() - lastProgrammaticImeHideAtMs) > 450L) {
                    WebView webView = (getBridge() != null) ? getBridge().getWebView() : null;
                    if (webView != null) {
                        webView.post(() -> webView.evaluateJavascript(
                            "if(window.__onNativeImeHidden)window.__onNativeImeHidden();",
                            null
                        ));
                    }
                }
                return WindowInsetsCompat.CONSUMED;
            });
            ViewCompat.requestApplyInsets(contentView);
        }
    }

    private int getStatusBarInsetCssPx() {
        int px = statusBarHeightPx;
        if (px <= 0) {
            int resId = getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                px = getResources().getDimensionPixelSize(resId);
            }
        }
        float density = getResources().getDisplayMetrics().density;
        return (px > 0 && density > 0f) ? Math.round(px / density) : 0;
    }

    @SuppressWarnings("deprecation")
    private void applyStatusBarColor(String hexColor) {
        if (hexColor == null || hexColor.isEmpty()) {
            return;
        }
        try {
            statusBarColor = Color.parseColor(hexColor);
            Window window = getWindow();
            if (window != null) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }
            View contentView = findViewById(android.R.id.content);
            if (contentView != null) {
                contentView.invalidate();
            }
        } catch (IllegalArgumentException ignored) {
        }
    }

    /**
     * Exposes native Android bridges for IME dismissal and dynamic status bar color matching.
     */
    private void setupNativeImeBridge() {
        try {
            if (getBridge() != null && getBridge().getWebView() != null) {
                getBridge().getWebView().addJavascriptInterface(new Object() {
                    @JavascriptInterface
                    public void hideKeyboard() {
                        runOnUiThread(() -> hideSoftKeyboardNative());
                    }

                    @JavascriptInterface
                    public void showKeyboard() {
                        runOnUiThread(() -> showSoftKeyboardNative());
                    }

                    @JavascriptInterface
                    public int getStatusBarInsetCssPx() {
                        return MainActivity.this.getStatusBarInsetCssPx();
                    }

                    @JavascriptInterface
                    public void setStatusBarColor(String hexColor) {
                        runOnUiThread(() -> applyStatusBarColor(hexColor));
                    }

                    @JavascriptInterface
                    public boolean openExternalUrl(String url) {
                        if (url == null) {
                            return false;
                        }
                        final String trimmed = url.trim();
                        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
                            return false;
                        }
                        runOnUiThread(() -> {
                            try {
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(trimmed));
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                            } catch (Throwable ignored) {
                            }
                        });
                        return true;
                    }

                    @JavascriptInterface
                    public boolean openAppOrUrl(String packageName, String fallbackUrl) {
                        final String rawPkgs = (packageName == null) ? "" : packageName.trim();
                        final String url = (fallbackUrl == null) ? "" : fallbackUrl.trim();
                        final boolean validUrl = url.startsWith("https://") || url.startsWith("http://");
                        if (rawPkgs.isEmpty() && !validUrl) {
                            return false;
                        }
                        final String[] pkgList = rawPkgs.isEmpty() ? new String[0] : rawPkgs.split(",");
                        runOnUiThread(() -> {
                            for (String rawPkg : pkgList) {
                                String pkg = rawPkg == null ? "" : rawPkg.trim();
                                if (pkg.isEmpty()) {
                                    continue;
                                }
                                try {
                                    Intent launchIntent = getPackageManager().getLaunchIntentForPackage(pkg);
                                    if (launchIntent != null) {
                                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(launchIntent);
                                        return;
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                            if (validUrl) {
                                try {
                                    Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                                    fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(fallbackIntent);
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                        return true;
                    }

                    @JavascriptInterface
                    public boolean openDeepLinkOrApp(String packageName, String deepUrl) {
                        final String rawPkgs = (packageName == null) ? "" : packageName.trim();
                        final String url = (deepUrl == null) ? "" : deepUrl.trim();
                        final boolean validUrl = url.startsWith("https://") || url.startsWith("http://");
                        if (!validUrl && rawPkgs.isEmpty()) {
                            return false;
                        }
                        final String[] pkgList = rawPkgs.isEmpty() ? new String[0] : rawPkgs.split(",");
                        runOnUiThread(() -> {
                            if (validUrl) {
                                final Uri uri = Uri.parse(url);
                                for (String rawPkg : pkgList) {
                                    String pkg = rawPkg == null ? "" : rawPkg.trim();
                                    if (pkg.isEmpty()) {
                                        continue;
                                    }
                                    try {
                                        Intent appDeepIntent = new Intent(Intent.ACTION_VIEW, uri);
                                        appDeepIntent.setPackage(pkg);
                                        appDeepIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(appDeepIntent);
                                        return;
                                    } catch (Throwable ignored) {
                                    }
                                }
                                try {
                                    Intent webOrAppIntent = new Intent(Intent.ACTION_VIEW, uri);
                                    webOrAppIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(webOrAppIntent);
                                    return;
                                } catch (Throwable ignored) {
                                }
                            }
                            for (String rawPkg : pkgList) {
                                String pkg = rawPkg == null ? "" : rawPkg.trim();
                                if (pkg.isEmpty()) {
                                    continue;
                                }
                                try {
                                    Intent launchIntent = getPackageManager().getLaunchIntentForPackage(pkg);
                                    if (launchIntent != null) {
                                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(launchIntent);
                                        return;
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                        return true;
                    }

                    @JavascriptInterface
                    public boolean openGoogleSearch(String query) {
                        final String trimmed = (query == null) ? "" : query.trim();
                        if (trimmed.isEmpty()) {
                            return false;
                        }
                        runOnUiThread(() -> {
                            final String searchUrl = "https://www.google.com/search?q=" + Uri.encode(trimmed);
                            // 1. Direct native Google App Web Search intent
                            try {
                                Intent googleIntent = new Intent(Intent.ACTION_WEB_SEARCH);
                                googleIntent.putExtra(SearchManager.QUERY, trimmed);
                                googleIntent.setPackage("com.google.android.googlequicksearchbox");
                                googleIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(googleIntent);
                                return;
                            } catch (Throwable ignored) {
                            }
                            // 2. Fallback to Google App VIEW intent for Search URL
                            try {
                                Intent googleView = new Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl));
                                googleView.setPackage("com.google.android.googlequicksearchbox");
                                googleView.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(googleView);
                                return;
                            } catch (Throwable ignored) {
                            }
                            // 3. Final fallback to default browser / system handler
                            try {
                                Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl));
                                fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(fallbackIntent);
                            } catch (Throwable ignored) {
                            }
                        });
                        return true;
                    }

                    @JavascriptInterface
                    public void syncPosterWidgetEntries(final String entriesJson) {
                        PosterWidgetManager.syncEntriesFromJs(MainActivity.this, entriesJson);
                    }

                    @JavascriptInterface
                    public String consumePendingWidgetTap() {
                        return takePendingWidgetEntryJson();
                    }

                    @JavascriptInterface
                    public void syncScheduledNotifications(final String remindersJson) {
                        LogboxReminderManager.syncScheduledReminders(MainActivity.this, remindersJson);
                    }

                    @JavascriptInterface
                    public void showImmediateNotification(final String key, final String title, final String body, final String mediaJson, final String itemKey, final boolean allowDismiss) {
                        LogboxReminderManager.showImmediateNotification(MainActivity.this, key, title, body, mediaJson, itemKey, allowDismiss);
                    }

                    @JavascriptInterface
                    public void dismissReminderItem(final String itemKey) {
                        LogboxReminderManager.dismissItemNotifications(MainActivity.this, itemKey, 0);
                    }

                    @JavascriptInterface
                    public String getDismissedReminderKeys() {
                        return LogboxReminderManager.getDismissedKeysJson(MainActivity.this);
                    }

                    @JavascriptInterface
                    public void requestNotificationPermission() {
                        if (Build.VERSION.SDK_INT >= 33) {
                            runOnUiThread(() -> {
                                try {
                                    if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                                            != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                        requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 4102);
                                    }
                                } catch (Throwable ignored) {}
                            });
                        }
                    }
                }, "LoggerNativeBridge");
            }
        } catch (Throwable ignored) {
        }
    }

    private void hideSoftKeyboardNative() {
        lastProgrammaticImeHideAtMs = SystemClock.uptimeMillis();
        Window window = getWindow();
        if (window == null) {
            return;
        }
        View decorView = window.getDecorView();
        View webView = (getBridge() != null) ? getBridge().getWebView() : null;
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            View focused = getCurrentFocus();
            if (focused != null) {
                imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
            }
            if (webView != null) {
                imm.hideSoftInputFromWindow(webView.getWindowToken(), 0);
            }
            imm.hideSoftInputFromWindow(decorView.getWindowToken(), 0);
        }
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, decorView);
        if (controller != null) {
            controller.hide(WindowInsetsCompat.Type.ime());
        }
    }

    private void showSoftKeyboardNative() {
        Window window = getWindow();
        View webView = (getBridge() != null) ? getBridge().getWebView() : null;
        if (webView == null && window != null) {
            webView = window.getDecorView();
        }
        if (webView == null) {
            return;
        }
        webView.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(webView, InputMethodManager.SHOW_IMPLICIT);
        }
        if (window != null) {
            WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
            if (controller != null) {
                controller.show(WindowInsetsCompat.Type.ime());
            }
        }
    }
}
