package com.example.healthcare_app.models;

public class WaterLog {
    private long id;
    private int userId;
    private String date;
    private int amountMl;
    private String createdAt;

    public WaterLog() {
    }

    public WaterLog(long id, String date, int amountMl, String createdAt) {
        this(id, 0, date, amountMl, createdAt);
    }

    public WaterLog(long id, int userId, String date, int amountMl, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.amountMl = amountMl;
        this.createdAt = createdAt;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getAmountMl() {
        return amountMl;
    }

    public void setAmountMl(int amountMl) {
        this.amountMl = amountMl;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
