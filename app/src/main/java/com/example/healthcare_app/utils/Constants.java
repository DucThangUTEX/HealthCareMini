package com.example.healthcare_app.utils;

public final class Constants {
    private Constants() {
    }

    public static final String DATABASE_NAME = "healthcare_mini.db";
    public static final int DATABASE_VERSION = 2;

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String GEMINI_MODEL = "gemini-2.0-flash";
    public static final String GEMINI_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/" + GEMINI_MODEL + ":generateContent";

    public static final int DEFAULT_FALLBACK_CALORIES = 400;
    public static final String NOTIFICATION_CHANNEL_ID = "healthcare_reminders";
    public static final String NOTIFICATION_CHANNEL_NAME = "Nhắc nhở sức khỏe";

    public static final String REMINDER_TYPE_WATER = "Uống nước";
    public static final String REMINDER_TYPE_MEDICINE = "Uống thuốc";
    public static final String REMINDER_TYPE_EXERCISE = "Tập thể dục nhẹ";
    public static final String REMINDER_TYPE_RECORD = "Cập nhật bản ghi sức khỏe";

    public static final String REPEAT_ONE_TIME = "one_time";
    public static final String REPEAT_DAILY = "daily";
}
