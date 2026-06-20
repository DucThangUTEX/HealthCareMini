package com.example.healthcare_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.healthcare_app.models.AIInsightLog;
import com.example.healthcare_app.utils.DateUtils;

public class AIInsightDao {
    private final DatabaseHelper helper;

    public AIInsightDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long insert(int userId, String recordDate, String inputSummary, String aiResponse) {
        AIInsightLog log = new AIInsightLog(0, userId, recordDate, inputSummary, aiResponse, DateUtils.nowDateTime());
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert(DatabaseHelper.TABLE_AI_INSIGHT_LOG, null, toValues(log));
    }

    public AIInsightLog getLatestByDate(int userId, String recordDate) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_AI_INSIGHT_LOG,
                null,
                "user_id = ? AND record_date = ?",
                new String[]{String.valueOf(userId), recordDate},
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

    public AIInsightLog getAIInsightByUserIdAndDate(int userId, String recordDate) {
        return getLatestByDate(userId, recordDate);
    }

    private ContentValues toValues(AIInsightLog log) {
        ContentValues values = new ContentValues();
        values.put("user_id", log.getUserId());
        values.put("record_date", log.getRecordDate());
        values.put("input_summary", log.getInputSummary());
        values.put("ai_response", log.getAiResponse());
        values.put("created_at", log.getCreatedAt());
        return values;
    }

    private AIInsightLog map(Cursor cursor) {
        AIInsightLog log = new AIInsightLog();
        log.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        log.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        log.setRecordDate(cursor.getString(cursor.getColumnIndexOrThrow("record_date")));
        log.setInputSummary(cursor.getString(cursor.getColumnIndexOrThrow("input_summary")));
        log.setAiResponse(cursor.getString(cursor.getColumnIndexOrThrow("ai_response")));
        log.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        return log;
    }
}
