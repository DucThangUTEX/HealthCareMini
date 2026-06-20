package com.example.healthcare_app.models;

public class HealthRecord {
    private long id;
    private int userId;
    private String date;
    private double weight;
    private double bmi;
    private int waterMl;
    private double sleepHours;
    private String mealsText;
    private int totalCalories;
    private String note;

    public HealthRecord() {
    }

    public HealthRecord(long id, String date, double weight, double bmi, int waterMl,
                        double sleepHours, String mealsText, int totalCalories, String note) {
        this(id, 0, date, weight, bmi, waterMl, sleepHours, mealsText, totalCalories, note);
    }

    public HealthRecord(long id, int userId, String date, double weight, double bmi, int waterMl,
                        double sleepHours, String mealsText, int totalCalories, String note) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.weight = weight;
        this.bmi = bmi;
        this.waterMl = waterMl;
        this.sleepHours = sleepHours;
        this.mealsText = mealsText;
        this.totalCalories = totalCalories;
        this.note = note;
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

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getBmi() {
        return bmi;
    }

    public void setBmi(double bmi) {
        this.bmi = bmi;
    }

    public int getWaterMl() {
        return waterMl;
    }

    public void setWaterMl(int waterMl) {
        this.waterMl = waterMl;
    }

    public double getSleepHours() {
        return sleepHours;
    }

    public void setSleepHours(double sleepHours) {
        this.sleepHours = sleepHours;
    }

    public String getMealsText() {
        return mealsText;
    }

    public void setMealsText(String mealsText) {
        this.mealsText = mealsText;
    }

    public int getTotalCalories() {
        return totalCalories;
    }

    public void setTotalCalories(int totalCalories) {
        this.totalCalories = totalCalories;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
