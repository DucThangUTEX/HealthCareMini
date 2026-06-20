package com.example.healthcare_app.utils;

import android.content.Context;
import android.widget.Toast;

public final class ToastUtils {
    private ToastUtils() {
    }

    public static void showShort(Context context, String message) {
        if (context == null) {
            return;
        }
        Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    public static void showLong(Context context, String message) {
        if (context == null) {
            return;
        }
        Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_LONG).show();
    }
}
