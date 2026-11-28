package com.atomyn.logger;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import java.util.List;

public class MainActivity extends BridgeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ensureFirebaseInitialized();
        super.onCreate(savedInstanceState);
        configureSystemWindow();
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
        WindowCompat.setDecorFitsSystemWindows(window, true);
        window.getDecorView().setBackgroundColor(darkBg);
        window.setStatusBarColor(darkBg);
        window.setNavigationBarColor(darkBg);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }
    }
}
