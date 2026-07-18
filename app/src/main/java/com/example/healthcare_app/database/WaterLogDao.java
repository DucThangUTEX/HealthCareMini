package com.example.healthcare_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.healthcare_app.models.WaterLog;
import com.example.healthcare_app.utils.DateUtils;

public class WaterLogDao {
    private final DatabaseHelper helper;

    public WaterLogDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long insert(int userId, String date, int amountMl) {
        WaterLog log = new WaterLog(0, userId, date, amountMl, DateUtils.nowDateTime());
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            return db.insert(DatabaseHelper.TABLE_WATER_LOG, null, toValues(log));
        } catch (SQLException e) {
            return -1;
        }
    }

    private ContentValues toValues(WaterLog log) {
        ContentValues values = new ContentValues();
        values.put("user_id", log.getUserId());
        values.put("date", log.getDate());
        values.put("amount_ml", log.getAmountMl());
        values.put("created_at", log.getCreatedAt());
        return values;
    }
}
