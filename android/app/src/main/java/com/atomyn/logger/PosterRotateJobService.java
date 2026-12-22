package com.atomyn.logger;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import java.util.concurrent.TimeUnit;

/**
 * Battery-friendly periodic hourly job that advances the Logbox Poster Widget.
 */
public class PosterRotateJobService extends JobService {
    private static final int JOB_ID = 4102;

    public static void schedule(Context context) {
        if (context == null) {
            return;
        }
        Context appCtx = context.getApplicationContext();
        int[] widgetIds = PosterWidgetManager.getWidgetIds(appCtx);
        if (widgetIds.length == 0) {
            cancel(appCtx);
            return;
        }
        JobScheduler scheduler = (JobScheduler) appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler == null) {
            return;
        }
        if (scheduler.getPendingJob(JOB_ID) != null) {
            return;
        }
        JobInfo job = new JobInfo.Builder(JOB_ID, new ComponentName(appCtx, PosterRotateJobService.class))
            .setPeriodic(TimeUnit.HOURS.toMillis(1))
            .setPersisted(true)
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_NONE)
            .build();
        try {
            scheduler.schedule(job);
        } catch (Throwable ignored) {
        }
    }

    public static void cancel(Context context) {
        if (context == null) {
            return;
        }
        JobScheduler scheduler = (JobScheduler) context.getApplicationContext().getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler != null) {
            try {
                scheduler.cancel(JOB_ID);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        PosterWidgetManager.handleUpdateAsync(getApplicationContext(), null, true, () -> jobFinished(params, false));
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }
}
