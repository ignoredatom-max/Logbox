package com.atomyn.logger;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ensureFirebaseInitialized();
        super.onCreate(savedInstanceState);
        configureSystemWindow();
        configureWebViewPersistence();
        enableHighRefreshRate(true);
        setupNativeImeBridge();
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        enableHighRefreshRate(!displayModeApplied);
    }

    @Override
    public void onStart() {
        super.onStart();
        nudgeWebViewFrame();
    }

    @Override
    public void onResume() {
        super.onResume();
        enableHighRefreshRate(false);
        nudgeWebViewFrame();
    }

    /**
     * Retains WebView GPU raster layers across brief background switches so returning
     * from Android Recents does not flash a blank screen before the first repaint.
     */
    private void configureWebViewPersistence() {
        try {
            WebView webView = (getBridge() != null) ? getBridge().getWebView() : null;
            if (webView == null) {
                return;
            }
            webView.setBackgroundColor(appBgColor);
            webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            WebSettings settings = webView.getSettings();
            if (settings != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                settings.setOffscreenPreRaster(true);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
            }
        } catch (Throwable ignored) {
        }
    }

    private void nudgeWebViewFrame() {
        try {
            WebView webView = (getBridge() != null) ? getBridge().getWebView() : null;
            if (webView != null) {
                webView.postInvalidateOnAnimation();
            }
        } catch (Throwable ignored) {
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
        window.getDecorView().setBackgroundColor(appBgColor);
        if (getBridge() != null && getBridge().getWebView() != null) {
            getBridge().getWebView().setBackgroundColor(appBgColor);
        }
        window.setStatusBarColor(statusBarColor);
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
                    if (statusBarHeightPx > 0) {
                        paint.setColor(statusBarColor);
                        canvas.drawRect(0, 0, w, statusBarHeightPx, paint);
                    }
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
                v.setPadding(bars.left, bars.top, bars.right, bottom);
                v.invalidate();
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

    @SuppressWarnings("deprecation")
    private void applyStatusBarColor(String hexColor) {
        if (hexColor == null || hexColor.isEmpty()) {
            return;
        }
        try {
            statusBarColor = Color.parseColor(hexColor);
            Window window = getWindow();
            if (window != null) {
                window.setStatusBarColor(statusBarColor);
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
                    public void setStatusBarColor(String hexColor) {
                        runOnUiThread(() -> applyStatusBarColor(hexColor));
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
}
