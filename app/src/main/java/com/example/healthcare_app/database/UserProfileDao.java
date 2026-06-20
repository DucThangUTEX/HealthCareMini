package com.example.healthcare_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.healthcare_app.models.UserProfile;

public class UserProfileDao {
    private final DatabaseHelper helper;

    public UserProfileDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public boolean hasProfile(int userId) {
        return getProfileByUserId(userId) != null;
    }

    public UserProfile getProfileByUserId(int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USER_PROFILE,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "id ASC",
                "1"
        )) {
            if (cursor.moveToFirst()) {
                return map(cursor);
            }
        }
        return null;
    }

    public long save(UserProfile profile) {
        if (profile == null || profile.getUserId() <= 0) {
            return -1;
        }
        UserProfile existing = getProfileByUserId(profile.getUserId());
        if (existing != null) {
            profile.setId(existing.getId());
            update(profile);
            return existing.getId();
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert(DatabaseHelper.TABLE_USER_PROFILE, null, toValues(profile));
    }

    public boolean update(UserProfile profile) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(
                DatabaseHelper.TABLE_USER_PROFILE,
                toValues(profile),
                "id = ? AND user_id = ?",
                new String[]{String.valueOf(profile.getId()), String.valueOf(profile.getUserId())}
        ) > 0;
    }

    private ContentValues toValues(UserProfile profile) {
        ContentValues values = new ContentValues();
        values.put("user_id", profile.getUserId());
        values.put("name", profile.getName());
        values.put("age", profile.getAge());
        values.put("height", profile.getHeight());
        values.put("initial_weight", profile.getInitialWeight());
        values.put("target_weight", profile.getTargetWeight());
        values.put("target_water_ml", profile.getTargetWaterMl());
        values.put("target_calorie", profile.getTargetCalorie());
        return values;
    }

    private UserProfile map(Cursor cursor) {
        UserProfile profile = new UserProfile();
        profile.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        profile.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        profile.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        profile.setAge(cursor.getInt(cursor.getColumnIndexOrThrow("age")));
        profile.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow("height")));
        profile.setInitialWeight(cursor.getDouble(cursor.getColumnIndexOrThrow("initial_weight")));
        profile.setTargetWeight(cursor.getDouble(cursor.getColumnIndexOrThrow("target_weight")));
        profile.setTargetWaterMl(cursor.getInt(cursor.getColumnIndexOrThrow("target_water_ml")));
        profile.setTargetCalorie(cursor.getInt(cursor.getColumnIndexOrThrow("target_calorie")));
        return profile;
    }
}
