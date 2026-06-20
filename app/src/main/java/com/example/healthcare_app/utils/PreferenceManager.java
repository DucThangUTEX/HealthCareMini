package com.example.healthcare_app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "healthcare_mini_preferences";
    private static final String KEY_FIRST_OPEN_DONE = "first_open_done";

    private final SharedPreferences preferences;

    public PreferenceManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isFirstOpenDone() {
        return preferences.getBoolean(KEY_FIRST_OPEN_DONE, false);
    }

    public void setFirstOpenDone(boolean done) {
        preferences.edit().putBoolean(KEY_FIRST_OPEN_DONE, done).apply();
    }
}
