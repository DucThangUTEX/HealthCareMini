package com.example.healthcare_app.utils;

import android.app.AlertDialog;
import android.content.Context;

import com.example.healthcare_app.R;

public final class AIConsentHelper {
    private AIConsentHelper() {
    }

    public static void runWithConsent(Context context, Runnable action) {
        if (context == null || action == null) {
            return;
        }

        PreferenceManager preferenceManager = new PreferenceManager(context);
        if (preferenceManager.hasAcceptedAiDataSharing()) {
            action.run();
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle(R.string.ai_consent_title)
                .setMessage(R.string.ai_consent_message)
                .setPositiveButton(R.string.ai_consent_accept, (dialog, which) -> {
                    preferenceManager.setAiDataSharingAccepted(true);
                    action.run();
                })
                .setNegativeButton(R.string.common_cancel, null)
                .show();
    }
}
