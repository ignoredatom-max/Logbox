package com.atomyn.logger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class LogboxReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            LogboxReminderManager.rescheduleAllFromPrefs(context);
            return;
        }
        if (LogboxReminderManager.ACTION_FIRE_REMINDER.equals(action)) {
            String key = intent.getStringExtra(LogboxReminderManager.EXTRA_REMINDER_KEY);
            LogboxReminderManager.showStoredReminder(context, key);
        }
    }
}
