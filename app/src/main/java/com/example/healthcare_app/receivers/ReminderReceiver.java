package com.example.healthcare_app.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.healthcare_app.database.ReminderDao;
import com.example.healthcare_app.utils.Constants;
import com.example.healthcare_app.utils.NotificationUtils;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) {
            return;
        }

        String title = intent == null ? "" : intent.getStringExtra("title");
        String type = intent == null ? "" : intent.getStringExtra("type");
        NotificationUtils.showReminderNotification(context, title, type);
        markOneTimeReminderInactive(context, intent);
    }

    private void markOneTimeReminderInactive(Context context, Intent intent) {
        if (intent == null || !Constants.REPEAT_ONE_TIME.equals(intent.getStringExtra("repeat_type"))) {
            return;
        }
        long reminderId = intent.getLongExtra("reminder_id", -1);
        int userId = intent.getIntExtra("user_id", -1);
        if (reminderId <= 0 || userId <= 0) {
            return;
        }
        new ReminderDao(context).setActive(userId, reminderId, false);
    }
}
