package com.example.workouttracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class WorkoutReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationHelper.postWorkoutReminder(context);
        ReminderScheduler.clearStoredTime(context);
    }
}
