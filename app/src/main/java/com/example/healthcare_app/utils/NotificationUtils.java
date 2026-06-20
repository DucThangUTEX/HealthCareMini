package com.example.healthcare_app.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.healthcare_app.R;
import com.example.healthcare_app.activities.HomeActivity;

public final class NotificationUtils {
    private NotificationUtils() {
    }

    public static void createReminderChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_ID,
                Constants.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("Thông báo nhắc uống nước, uống thuốc, tập luyện và cập nhật sức khỏe.");
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    public static void showReminderNotification(Context context, String title, String type) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        createReminderChannel(context);
        Intent intent = new Intent(context, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title == null || title.trim().isEmpty() ? "Nhắc nhở sức khỏe" : title)
                .setContentText(getContentByType(type))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(contentIntent)
                .setAutoCancel(true);

        int notificationId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }

    private static String getContentByType(String type) {
        if (Constants.REMINDER_TYPE_MEDICINE.equals(type)) {
            return "Đã đến giờ uống thuốc";
        }
        if (Constants.REMINDER_TYPE_EXERCISE.equals(type)) {
            return "Đã đến giờ tập thể dục";
        }
        if (Constants.REMINDER_TYPE_RECORD.equals(type)) {
            return "Đã đến giờ cập nhật bản ghi sức khỏe";
        }
        return "Đã đến giờ uống nước";
    }
}
