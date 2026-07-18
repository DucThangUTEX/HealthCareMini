package com.example.healthcare_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.healthcare_app.models.HealthRecord;

import java.util.ArrayList;
import java.util.List;

public class HealthRecordDao {
    private final DatabaseHelper helper;

    public HealthRecordDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long insert(HealthRecord record) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            return db.insert(DatabaseHelper.TABLE_HEALTH_RECORD, null, toValues(record));
        } catch (SQLException e) {
            return -1;
        }
    }

    public boolean update(HealthRecord record) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            return db.update(
                    DatabaseHelper.TABLE_HEALTH_RECORD,
                    toValues(record),
                    "id = ? AND user_id = ?",
                    new String[]{String.valueOf(record.getId()), String.valueOf(record.getUserId())}
            ) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean delete(int userId, long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(
                DatabaseHelper.TABLE_HEALTH_RECORD,
                "id = ? AND user_id = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)}
        ) > 0;
    }

    public HealthRecord getById(int userId, long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HEALTH_RECORD,
                null,
                "id = ? AND user_id = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)},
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

    public HealthRecord getLatestRecord(int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HEALTH_RECORD,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "date DESC, id DESC",
                "1"
        )) {
            if (cursor.moveToFirst()) {
                return map(cursor);
            }
        }
        return null;
    }

    public HealthRecord getLatestByDate(int userId, String date) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HEALTH_RECORD,
                null,
                "user_id = ? AND date = ?",
                new String[]{String.valueOf(userId), date},
                null,
                null,
                "id DESC",
                "1"
        )) {
            if (cursor.moveToFirst()) {
                return map(cursor);
            }
        }
        return null;
    }

    public HealthRecord getRecordByDateExcludingId(int userId, String date, long excludedRecordId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HEALTH_RECORD,
                null,
                "user_id = ? AND date = ? AND id != ?",
                new String[]{String.valueOf(userId), date, String.valueOf(excludedRecordId)},
                null,
                null,
                "id DESC",
                "1"
        )) {
            if (cursor.moveToFirst()) {
                return map(cursor);
            }
        }
        return null;
    }

    public List<HealthRecord> getAllDesc(int userId) {
        return queryAll(userId, "date DESC, id DESC");
    }

    public List<HealthRecord> getAllAsc(int userId) {
        return queryAll(userId, "date ASC, id ASC");
    }

    public boolean updateWaterForDate(int userId, String date, int waterMl) {
        HealthRecord record = getLatestByDate(userId, date);
        if (record == null) {
            return false;
        }
        record.setWaterMl(waterMl);
        return update(record);
    }

    private List<HealthRecord> queryAll(int userId, String orderBy) {
        List<HealthRecord> records = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HEALTH_RECORD,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                orderBy
        )) {
            while (cursor.moveToNext()) {
                records.add(map(cursor));
            }
        }
        return records;
    }

    private ContentValues toValues(HealthRecord record) {
        ContentValues values = new ContentValues();
        values.put("user_id", record.getUserId());
        values.put("date", record.getDate());
        values.put("weight", record.getWeight());
        values.put("bmi", record.getBmi());
        values.put("water_ml", record.getWaterMl());
        values.put("sleep_hours", record.getSleepHours());
        values.put("meals_text", record.getMealsText());
        values.put("total_calories", record.getTotalCalories());
        values.put("note", record.getNote());
        return values;
    }

    private HealthRecord map(Cursor cursor) {
        HealthRecord record = new HealthRecord();
        record.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        record.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        record.setDate(cursor.getString(cursor.getColumnIndexOrThrow("date")));
        record.setWeight(cursor.getDouble(cursor.getColumnIndexOrThrow("weight")));
        record.setBmi(cursor.getDouble(cursor.getColumnIndexOrThrow("bmi")));
        record.setWaterMl(cursor.getInt(cursor.getColumnIndexOrThrow("water_ml")));
        record.setSleepHours(cursor.getDouble(cursor.getColumnIndexOrThrow("sleep_hours")));
        record.setMealsText(cursor.getString(cursor.getColumnIndexOrThrow("meals_text")));
        record.setTotalCalories(cursor.getInt(cursor.getColumnIndexOrThrow("total_calories")));
        record.setNote(cursor.getString(cursor.getColumnIndexOrThrow("note")));
        return record;
    }
}
