package com.atomyn.logger;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/**
 * Full-bleed 2:3 Diary Poster widget cycling hourly and supporting left/center/right touch zones.
 */
public class PosterWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_WIDGET_NEXT = "com.atomyn.logger.WIDGET_NEXT_POSTER";
    public static final String ACTION_WIDGET_PREV = "com.atomyn.logger.WIDGET_PREV_POSTER";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_WIDGET_NEXT.equals(action) || ACTION_WIDGET_PREV.equals(action)) {
                int delta = ACTION_WIDGET_NEXT.equals(action) ? 1 : -1;
                final PendingResult pendingResult = goAsync();
                PosterWidgetManager.handleStepAsync(context, delta, () -> finishPendingResult(pendingResult));
                return;
            }
        }
        super.onReceive(context, intent);
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        PosterRotateJobService.schedule(context);
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        PosterRotateJobService.cancel(context);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        super.onUpdate(context, appWidgetManager, appWidgetIds);
        PosterRotateJobService.schedule(context);
        final PendingResult pendingResult = goAsync();
        PosterWidgetManager.handleUpdateAsync(context, appWidgetIds, true, () -> finishPendingResult(pendingResult));
    }

    @Override
    public void onAppWidgetOptionsChanged(
        Context context,
        AppWidgetManager appWidgetManager,
        int appWidgetId,
        Bundle newOptions
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        final PendingResult pendingResult = goAsync();
        PosterWidgetManager.handleUpdateAsync(context, new int[]{appWidgetId}, false, () -> finishPendingResult(pendingResult));
    }

    private static void finishPendingResult(PendingResult pendingResult) {
        if (pendingResult != null) {
            try {
                pendingResult.finish();
            } catch (Throwable ignored) {
            }
        }
    }
}
