package com.atomyn.logger;

import android.content.Context;
import android.graphics.Color;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Display;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import java.util.List;

public class MainActivity extends BridgeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ensureFirebaseInitialized();
        super.onCreate(savedInstanceState);
        configureSystemWindow();
        enableHighRefreshRate();
        setupNativeImeBridge();
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        enableHighRefreshRate();
    }

    @Override
    public void onResume() {
        super.onResume();
        enableHighRefreshRate();
    }

    /**
     * Requests the highest refresh rate matching the display's native resolution
     * (e.g. 90Hz/120Hz/144Hz) and signals Android 15+ Adaptive Refresh Rate to keep
     * WebView scrolling and animations at peak frame rate.
     */
    private void enableHighRefreshRate() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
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
        int darkBg = Color.parseColor("#0d0d0f");
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.getDecorView().setBackgroundColor(darkBg);
        window.getDecorView().setHapticFeedbackEnabled(true);
        if (getBridge() != null && getBridge().getWebView() != null) {
            getBridge().getWebView().setBackgroundColor(darkBg);
            getBridge().getWebView().setHapticFeedbackEnabled(true);
        }
        window.setStatusBarColor(darkBg);
        window.setNavigationBarColor(darkBg);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }
        View contentView = findViewById(android.R.id.content);
        if (contentView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(contentView, (v, windowInsets) -> {
                Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );
                Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
                boolean imeVisible = windowInsets.isVisible(WindowInsetsCompat.Type.ime());
                int bottom = imeVisible ? Math.max(bars.bottom, ime.bottom) : bars.bottom;
                v.setPadding(bars.left, bars.top, bars.right, bottom);
                return WindowInsetsCompat.CONSUMED;
            });
            ViewCompat.requestApplyInsets(contentView);
        }
    }

    /**
     * Exposes native Android bridges for immediate IME dismissal and crisp hardware waveform
     * haptics (replacing legacy motor buzzes with OS-calibrated HapticFeedbackConstants).
     */
    private void setupNativeImeBridge() {
        try {
            if (getBridge() != null && getBridge().getWebView() != null) {
                getBridge().getWebView().setHapticFeedbackEnabled(true);
                getBridge().getWebView().addJavascriptInterface(new Object() {
                    @JavascriptInterface
                    public void hideKeyboard() {
                        runOnUiThread(() -> hideSoftKeyboardNative());
                    }

                    @JavascriptInterface
                    public void triggerHaptic(String style) {
                        runOnUiThread(() -> performNativeHaptic(style));
                    }
                }, "LoggerNativeBridge");
            }
        } catch (Throwable ignored) {
        }
    }

    private void performNativeHaptic(String style) {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        View webView = (getBridge() != null) ? getBridge().getWebView() : null;
        View target = (webView != null) ? webView : window.getDecorView();
        if (target == null) {
            return;
        }
        target.setHapticFeedbackEnabled(true);

        int constant;
        String kind = (style == null) ? "tick" : style;
        switch (kind) {
            case "scrub":
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    constant = HapticFeedbackConstants.SEGMENT_FREQUENT_TICK;
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    constant = HapticFeedbackConstants.TEXT_HANDLE_MOVE;
                } else {
                    constant = HapticFeedbackConstants.CLOCK_TICK;
                }
                break;
            case "toggleOn":
                constant = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                    ? HapticFeedbackConstants.TOGGLE_ON
                    : HapticFeedbackConstants.CONTEXT_CLICK;
                break;
            case "toggleOff":
                constant = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                    ? HapticFeedbackConstants.TOGGLE_OFF
                    : HapticFeedbackConstants.CLOCK_TICK;
                break;
            case "confirm":
                constant = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                    ? HapticFeedbackConstants.CONFIRM
                    : HapticFeedbackConstants.CONTEXT_CLICK;
                break;
            case "reject":
                constant = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                    ? HapticFeedbackConstants.REJECT
                    : HapticFeedbackConstants.CONTEXT_CLICK;
                break;
            case "tap":
                constant = HapticFeedbackConstants.CONTEXT_CLICK;
                break;
            case "soft":
                constant = HapticFeedbackConstants.CLOCK_TICK;
                break;
            case "tick":
            default:
                constant = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                    ? HapticFeedbackConstants.SEGMENT_TICK
                    : HapticFeedbackConstants.CLOCK_TICK;
                break;
        }
        target.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING);
    }

    private void hideSoftKeyboardNative() {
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
