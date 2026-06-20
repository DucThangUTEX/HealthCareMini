package com.example.healthcare_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.healthcare_app.models.User;
import com.example.healthcare_app.utils.DateUtils;
import com.example.healthcare_app.utils.PasswordUtils;

import java.util.Locale;

public class UserDao {
    private final DatabaseHelper helper;

    public UserDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long registerUser(User user) {
        if (user == null) {
            return -1;
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert(DatabaseHelper.TABLE_USER, null, toValues(user));
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USER,
                null,
                "email = ?",
                new String[]{normalizeEmail(email)},
                null,
                null,
                null,
                "1"
        )) {
            if (cursor.moveToFirst()) {
                return map(cursor);
            }
        }
        return null;
    }

    public User login(String email, String password) {
        User user = getUserByEmail(email);
        if (user == null || !PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    public boolean isEmailExists(String email) {
        return getUserByEmail(email) != null;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USER,
                null,
                "id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                null,
                "1"
        )) {
            if (cursor.moveToFirst()) {
                return map(cursor);
            }
        }
        return null;
    }

    private ContentValues toValues(User user) {
        ContentValues values = new ContentValues();
        values.put("name", user.getName());
        values.put("email", normalizeEmail(user.getEmail()));
        values.put("password_hash", user.getPasswordHash());
        values.put("created_at", user.getCreatedAt() == null ? DateUtils.nowDateTime() : user.getCreatedAt());
        return values;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private User map(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        user.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
        user.setPasswordHash(cursor.getString(cursor.getColumnIndexOrThrow("password_hash")));
        user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        return user;
    }
}
