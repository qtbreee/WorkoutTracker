package com.example.workouttracker;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public final class NotificationHelper {

    private static final String CHANNEL_ID = "workout_reminders";
    private static final int NOTIFICATION_ID = 300;

    private NotificationHelper() {
    }

    public static void createChannel(Context context) {
        NotificationManager manager =
                context.getSystemService(NotificationManager.class);

        if (manager == null) {
            return;
        }

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Workout Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
        );

        channel.setDescription("Notifications for scheduled workouts");
        manager.createNotificationChannel(channel);
    }

    public static void postWorkoutReminder(Context context) {
        createChannel(context);

        if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent openIntent = new Intent(context, Workout_Tools.class);

        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                301,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Workout Reminder")
                .setContentText("Time to get your workout in!")
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build();

        NotificationManager manager =
                context.getSystemService(NotificationManager.class);

        if (manager != null) {
            manager.notify(NOTIFICATION_ID, notification);
        }
    }
}
