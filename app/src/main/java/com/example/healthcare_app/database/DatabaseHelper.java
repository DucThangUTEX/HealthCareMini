package com.example.healthcare_app.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.healthcare_app.utils.Constants;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String TABLE_USER = "User";
    public static final String TABLE_USER_PROFILE = "UserProfile";
    public static final String TABLE_HEALTH_RECORD = "HealthRecord";
    public static final String TABLE_WATER_LOG = "WaterLog";
    public static final String TABLE_REMINDER = "Reminder";
    public static final String TABLE_AI_INSIGHT_LOG = "AIInsightLog";
    private static final String INDEX_HEALTH_RECORD_USER_DATE = "idx_health_record_user_date";

    public DatabaseHelper(Context context) {
        super(context, Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createUserTable(db);

        db.execSQL("CREATE TABLE " + TABLE_USER_PROFILE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER,"
                + "name TEXT,"
                + "age INTEGER,"
                + "height REAL,"
                + "initial_weight REAL,"
                + "target_weight REAL,"
                + "target_water_ml INTEGER,"
                + "target_calorie INTEGER"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_HEALTH_RECORD + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER,"
                + "date TEXT,"
                + "weight REAL,"
                + "bmi REAL,"
                + "water_ml INTEGER,"
                + "sleep_hours REAL,"
                + "meals_text TEXT,"
                + "total_calories INTEGER,"
                + "note TEXT"
                + ")");
        createHealthRecordUserDateIndex(db);

        db.execSQL("CREATE TABLE " + TABLE_WATER_LOG + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER,"
                + "date TEXT,"
                + "amount_ml INTEGER,"
                + "created_at TEXT"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_REMINDER + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER,"
                + "title TEXT,"
                + "type TEXT,"
                + "time TEXT,"
                + "repeat_type TEXT,"
                + "is_active INTEGER"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_AI_INSIGHT_LOG + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER,"
                + "record_date TEXT,"
                + "input_summary TEXT,"
                + "ai_response TEXT,"
                + "created_at TEXT"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createUserTable(db);
            addColumnIfMissing(db, TABLE_USER_PROFILE, "user_id", "INTEGER DEFAULT 0");
            addColumnIfMissing(db, TABLE_HEALTH_RECORD, "user_id", "INTEGER DEFAULT 0");
            addColumnIfMissing(db, TABLE_WATER_LOG, "user_id", "INTEGER DEFAULT 0");
            addColumnIfMissing(db, TABLE_REMINDER, "user_id", "INTEGER DEFAULT 0");
            addColumnIfMissing(db, TABLE_AI_INSIGHT_LOG, "user_id", "INTEGER DEFAULT 0");
        }
        if (oldVersion < 3) {
            removeDuplicateHealthRecords(db);
            createHealthRecordUserDateIndex(db);
        }
    }

    private void createUserTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USER + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT,"
                + "email TEXT UNIQUE,"
                + "password_hash TEXT,"
                + "created_at TEXT"
                + ")");
    }

    private void addColumnIfMissing(SQLiteDatabase db, String tableName, String columnName, String columnDefinition) {
        if (!columnExists(db, tableName, columnName)) {
            db.execSQL("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition);
        }
    }

    private void removeDuplicateHealthRecords(SQLiteDatabase db) {
        db.execSQL("DELETE FROM " + TABLE_HEALTH_RECORD
                + " WHERE id NOT IN ("
                + "SELECT latest_id FROM ("
                + "SELECT MAX(id) AS latest_id FROM " + TABLE_HEALTH_RECORD
                + " GROUP BY user_id, date"
                + "))");
    }

    private void createHealthRecordUserDateIndex(SQLiteDatabase db) {
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS " + INDEX_HEALTH_RECORD_USER_DATE
                + " ON " + TABLE_HEALTH_RECORD + " (user_id, date)");
    }

    private boolean columnExists(SQLiteDatabase db, String tableName, String columnName) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null)) {
            while (cursor.moveToNext()) {
                String existingColumn = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                if (columnName.equals(existingColumn)) {
                    return true;
                }
            }
        }
        return false;
    }
}
