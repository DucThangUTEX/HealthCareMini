package com.example.healthcare_app.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {
    private DateUtils() {
    }

    public static String today() {
        return new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).format(new Date());
    }

    public static String nowDateTime() {
        return new SimpleDateFormat(Constants.DATE_TIME_FORMAT, Locale.getDefault()).format(new Date());
    }

    public static boolean isValidDate(String dateText) {
        if (dateText == null || dateText.trim().isEmpty()) {
            return false;
        }
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault());
        formatter.setLenient(false);
        try {
            formatter.parse(dateText.trim());
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static long nextTriggerMillis(String timeText) {
        Calendar trigger = Calendar.getInstance();
        String[] parts = timeText.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        trigger.set(Calendar.HOUR_OF_DAY, hour);
        trigger.set(Calendar.MINUTE, minute);
        trigger.set(Calendar.SECOND, 0);
        trigger.set(Calendar.MILLISECOND, 0);
        if (trigger.getTimeInMillis() <= System.currentTimeMillis()) {
            trigger.add(Calendar.DAY_OF_MONTH, 1);
        }
        return trigger.getTimeInMillis();
    }
}
