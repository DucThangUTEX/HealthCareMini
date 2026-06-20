package com.example.healthcare_app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.healthcare_app.models.User;

public class SessionManager {
    private static final String PREF_NAME = "healthcare_mini_preferences";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_CURRENT_USER_ID = "current_user_id";
    private static final String KEY_CURRENT_USER_EMAIL = "current_user_email";
    private static final String KEY_CURRENT_USER_NAME = "current_user_name";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveLoginSession(User user) {
        if (user == null || user.getId() <= 0) {
            clearSession();
            return;
        }
        preferences.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putInt(KEY_CURRENT_USER_ID, user.getId())
                .putString(KEY_CURRENT_USER_EMAIL, user.getEmail())
                .putString(KEY_CURRENT_USER_NAME, user.getName())
                .apply();
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false) && getCurrentUserId() > 0;
    }

    public boolean hasLoginFlag() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getCurrentUserId() {
        return preferences.getInt(KEY_CURRENT_USER_ID, -1);
    }

    public String getCurrentUserEmail() {
        return preferences.getString(KEY_CURRENT_USER_EMAIL, "");
    }

    public String getCurrentUserName() {
        return preferences.getString(KEY_CURRENT_USER_NAME, "");
    }

    public void logout() {
        clearSession();
    }

    public void clearSession() {
        preferences.edit()
                .remove(KEY_IS_LOGGED_IN)
                .remove(KEY_CURRENT_USER_ID)
                .remove(KEY_CURRENT_USER_EMAIL)
                .remove(KEY_CURRENT_USER_NAME)
                .apply();
    }
}
