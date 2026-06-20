package com.example.healthcare_app.services;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.example.healthcare_app.models.Reminder;
import com.example.healthcare_app.receivers.ReminderReceiver;
import com.example.healthcare_app.utils.Constants;
import com.example.healthcare_app.utils.DateUtils;

public class ReminderScheduler {
    public void scheduleReminder(Context context, Reminder reminder) {
        if (reminder == null || !reminder.isActive() || reminder.getTime() == null) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = buildPendingIntent(context, reminder);
        long triggerAtMillis = DateUtils.nextTriggerMillis(reminder.getTime());
        if (Constants.REPEAT_DAILY.equals(reminder.getRepeatType())) {
            alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    public void cancelReminder(Context context, Reminder reminder) {
        if (reminder == null) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(buildPendingIntent(context, reminder));
        }
    }

    private PendingIntent buildPendingIntent(Context context, Reminder reminder) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("title", reminder.getTitle());
        intent.putExtra("type", reminder.getType());
        intent.putExtra("repeat_type", reminder.getRepeatType());
        return PendingIntent.getBroadcast(
                context,
                (int) reminder.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
