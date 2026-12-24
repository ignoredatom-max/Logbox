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
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Manages local Watchlist & Planned Watch Date notifications in Logbox APK.
 * Uses AlarmManager.setAndAllowWhileIdle so no special exact-alarm permission is required,
 * and opens MainActivity directly to the item's Deep Info Card when tapped.
 */
public final class LogboxReminderManager {
    public static final String CHANNEL_ID = "logbox_updates";
    public static final String ACTION_FIRE_REMINDER = "com.atomyn.logger.ACTION_FIRE_REMINDER";
    public static final String EXTRA_REMINDER_KEY = "reminder_key";
    private static final String PREFS_NAME = "logbox_reminders_prefs";
    private static final String KEY_SCHEDULED_JSON = "scheduled_json";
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

    public static void syncScheduledReminders(Context context, String remindersJson) {
        if (context == null) {
            return;
        }
        ensureChannel(context);
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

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
        editor.putString(KEY_SCHEDULED_JSON, safeJson);

        long now = System.currentTimeMillis();
        try {
            JSONArray arr = new JSONArray(safeJson);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String key = obj.optString("key", "");
                long fireAtMs = obj.optLong("fireAtMs", 0L);
                if (key.isEmpty() || fireAtMs <= now) continue;
                editor.putString(KEY_ALARM_PREFIX + key, obj.toString());
                scheduleAlarm(context, am, key, fireAtMs);
            }
        } catch (Throwable ignored) {}

        editor.apply();
    }

    public static void rescheduleAllFromPrefs(Context context) {
        if (context == null) {
            return;
        }
        ensureChannel(context);
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        String raw = prefs.getString(KEY_SCHEDULED_JSON, "[]");
        long now = System.currentTimeMillis();
        long maxMissedWindow = 12L * 60L * 60L * 1000L;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String key = obj.optString("key", "");
                long fireAtMs = obj.optLong("fireAtMs", 0L);
                if (key.isEmpty()) continue;
                if (fireAtMs > now) {
                    prefs.edit().putString(KEY_ALARM_PREFIX + key, obj.toString()).apply();
                    scheduleAlarm(context, am, key, fireAtMs);
                } else if ((now - fireAtMs) <= maxMissedWindow) {
                    showStoredReminder(context, key);
                }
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
            String title = obj.optString("title", "Logbox");
            String body = obj.optString("body", "Watchlist reminder");
            String mediaJson = obj.optString("mediaJson", "");
            showImmediateNotification(context, key, title, body, mediaJson);
        } catch (Throwable ignored) {}
    }

    public static void showImmediateNotification(Context context, String key, String title, String body, String mediaJson) {
        if (context == null || title == null || title.trim().isEmpty()) {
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

        int reqCode = (key != null ? key.hashCode() : (int) System.currentTimeMillis());
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent contentPi = PendingIntent.getActivity(context, reqCode, launchIntent, flags);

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

        nm.notify(reqCode, builder.build());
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
