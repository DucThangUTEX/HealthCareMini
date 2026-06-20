package com.example.healthcare_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.healthcare_app.models.Reminder;

import java.util.ArrayList;
import java.util.List;

public class ReminderDao {
    private final DatabaseHelper helper;

    public ReminderDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long insert(Reminder reminder) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert(DatabaseHelper.TABLE_REMINDER, null, toValues(reminder));
    }

    public boolean update(Reminder reminder) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(
                DatabaseHelper.TABLE_REMINDER,
                toValues(reminder),
                "id = ? AND user_id = ?",
                new String[]{String.valueOf(reminder.getId()), String.valueOf(reminder.getUserId())}
        ) > 0;
    }

    public boolean delete(int userId, long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(
                DatabaseHelper.TABLE_REMINDER,
                "id = ? AND user_id = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)}
        ) > 0;
    }

    public List<Reminder> getAll(int userId) {
        List<Reminder> reminders = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_REMINDER,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "time ASC, id DESC"
        )) {
            while (cursor.moveToNext()) {
                reminders.add(map(cursor));
            }
        }
        return reminders;
    }

    public List<Reminder> getRemindersByUserId(int userId) {
        return getAll(userId);
    }

    public Reminder getNextActive(int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_REMINDER,
                null,
                "user_id = ? AND is_active = 1",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "time ASC",
                "1"
        )) {
            if (cursor.moveToFirst()) {
                return map(cursor);
            }
        }
        return null;
    }

    private ContentValues toValues(Reminder reminder) {
        ContentValues values = new ContentValues();
        values.put("user_id", reminder.getUserId());
        values.put("title", reminder.getTitle());
        values.put("type", reminder.getType());
        values.put("time", reminder.getTime());
        values.put("repeat_type", reminder.getRepeatType());
        values.put("is_active", reminder.isActive() ? 1 : 0);
        return values;
    }

    private Reminder map(Cursor cursor) {
        Reminder reminder = new Reminder();
        reminder.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        reminder.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        reminder.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
        reminder.setType(cursor.getString(cursor.getColumnIndexOrThrow("type")));
        reminder.setTime(cursor.getString(cursor.getColumnIndexOrThrow("time")));
        reminder.setRepeatType(cursor.getString(cursor.getColumnIndexOrThrow("repeat_type")));
        reminder.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
        return reminder;
    }
}
