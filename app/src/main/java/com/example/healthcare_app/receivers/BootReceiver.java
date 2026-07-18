package com.example.healthcare_app.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.healthcare_app.services.ReminderScheduler;
import com.example.healthcare_app.utils.SessionManager;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        SessionManager sessionManager = new SessionManager(context);
        if (!sessionManager.isLoggedIn()) {
            return;
        }

        new ReminderScheduler().rescheduleAll(context, sessionManager.getCurrentUserId());
    }
}
