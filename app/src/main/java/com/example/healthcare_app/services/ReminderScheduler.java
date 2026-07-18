package com.example.healthcare_app.services;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.example.healthcare_app.database.ReminderDao;
import com.example.healthcare_app.models.Reminder;
import com.example.healthcare_app.receivers.ReminderReceiver;
import com.example.healthcare_app.utils.Constants;
import com.example.healthcare_app.utils.DateUtils;

import java.util.List;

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
        Long triggerAtMillis = getTriggerAtMillis(reminder.getTime());
        if (triggerAtMillis == null) {
            return;
        }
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

    public void rescheduleAll(Context context, int userId) {
        if (context == null || userId <= 0) {
            return;
        }
        List<Reminder> reminders = new ReminderDao(context).getAllActive(userId);
        for (Reminder reminder : reminders) {
            scheduleReminder(context, reminder);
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

    private Long getTriggerAtMillis(String time) {
        try {
            return DateUtils.nextTriggerMillis(time);
        } catch (Exception e) {
            return null;
        }
    }

    private PendingIntent buildPendingIntent(Context context, Reminder reminder) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("reminder_id", reminder.getId());
        intent.putExtra("user_id", reminder.getUserId());
        intent.putExtra("repeat_type", reminder.getRepeatType());
        intent.putExtra("title", reminder.getTitle());
        intent.putExtra("type", reminder.getType());
        return PendingIntent.getBroadcast(
                context,
                (int) reminder.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
