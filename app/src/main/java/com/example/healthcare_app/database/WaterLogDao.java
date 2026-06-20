package com.example.healthcare_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.healthcare_app.models.WaterLog;
import com.example.healthcare_app.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class WaterLogDao {
    private final DatabaseHelper helper;

    public WaterLogDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long insert(int userId, String date, int amountMl) {
        WaterLog log = new WaterLog(0, userId, date, amountMl, DateUtils.nowDateTime());
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert(DatabaseHelper.TABLE_WATER_LOG, null, toValues(log));
    }

    public int getTotalByDate(int userId, String date) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT SUM(amount_ml) FROM " + DatabaseHelper.TABLE_WATER_LOG
                        + " WHERE user_id = ? AND date = ?",
                new String[]{String.valueOf(userId), date}
        )) {
            if (cursor.moveToFirst()) {
                return cursor.isNull(0) ? 0 : cursor.getInt(0);
            }
        }
        return 0;
    }

    public List<WaterLog> getWaterLogsByUserIdAndDate(int userId, String date) {
        List<WaterLog> logs = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_WATER_LOG,
                null,
                "user_id = ? AND date = ?",
                new String[]{String.valueOf(userId), date},
                null,
                null,
                "created_at ASC, id ASC"
        )) {
            while (cursor.moveToNext()) {
                logs.add(map(cursor));
            }
        }
        return logs;
    }

    private ContentValues toValues(WaterLog log) {
        ContentValues values = new ContentValues();
        values.put("user_id", log.getUserId());
        values.put("date", log.getDate());
        values.put("amount_ml", log.getAmountMl());
        values.put("created_at", log.getCreatedAt());
        return values;
    }

    private WaterLog map(Cursor cursor) {
        WaterLog log = new WaterLog();
        log.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        log.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        log.setDate(cursor.getString(cursor.getColumnIndexOrThrow("date")));
        log.setAmountMl(cursor.getInt(cursor.getColumnIndexOrThrow("amount_ml")));
        log.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        return log;
    }
}
