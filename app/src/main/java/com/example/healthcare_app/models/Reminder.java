package com.example.healthcare_app.models;

public class Reminder {
    private long id;
    private int userId;
    private String title;
    private String type;
    private String time;
    private String repeatType;
    private boolean active;

    public Reminder() {
    }

    public Reminder(long id, String title, String type, String time, String repeatType, boolean active) {
        this(id, 0, title, type, time, repeatType, active);
    }

    public Reminder(long id, int userId, String title, String type, String time, String repeatType, boolean active) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.type = type;
        this.time = time;
        this.repeatType = repeatType;
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getRepeatType() {
        return repeatType;
    }

    public void setRepeatType(String repeatType) {
        this.repeatType = repeatType;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
