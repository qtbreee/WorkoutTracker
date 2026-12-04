package com.example.workouttracker;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

public final class ReminderScheduler {

    private static final int REQUEST_CODE = 300;
    private static final String PREFS = "workout_reminder";
    private static final String KEY_TIME = "scheduled_time";

    private ReminderScheduler() {
    }

    public static long schedule(Context context, int hour, int minute) {
        Calendar when = Calendar.getInstance();
        when.set(Calendar.HOUR_OF_DAY, hour);
        when.set(Calendar.MINUTE, minute);
        when.set(Calendar.SECOND, 0);
        when.set(Calendar.MILLISECOND, 0);

        if (when.getTimeInMillis() <= System.currentTimeMillis()) {
            when.add(Calendar.DATE, 1);
        }

        Intent intent = new Intent(context, WorkoutReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                context.getSystemService(AlarmManager.class);

        if (alarmManager != null) {
            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    when.getTimeInMillis(),
                    pendingIntent
            );
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_TIME, when.getTimeInMillis())
                .apply();

        return when.getTimeInMillis();
    }

    public static void cancel(Context context) {
        Intent intent = new Intent(context, WorkoutReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        if (pendingIntent != null) {
            AlarmManager alarmManager =
                    context.getSystemService(AlarmManager.class);

            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }

            pendingIntent.cancel();
        }

        clearStoredTime(context);
    }

    public static long getScheduledTime(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getLong(KEY_TIME, 0);
    }

    public static void clearStoredTime(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_TIME)
                .apply();
    }
}
