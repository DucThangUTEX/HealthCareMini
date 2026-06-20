package com.example.healthcare_app.models;

public class UserProfile {
    private long id;
    private int userId;
    private String name;
    private int age;
    private double height;
    private double initialWeight;
    private double targetWeight;
    private int targetWaterMl;
    private int targetCalorie;

    public UserProfile() {
    }

    public UserProfile(long id, String name, int age, double height, double initialWeight,
                       double targetWeight, int targetWaterMl, int targetCalorie) {
        this(id, 0, name, age, height, initialWeight, targetWeight, targetWaterMl, targetCalorie);
    }

    public UserProfile(long id, int userId, String name, int age, double height, double initialWeight,
                       double targetWeight, int targetWaterMl, int targetCalorie) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.height = height;
        this.initialWeight = initialWeight;
        this.targetWeight = targetWeight;
        this.targetWaterMl = targetWaterMl;
        this.targetCalorie = targetCalorie;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getInitialWeight() {
        return initialWeight;
    }

    public void setInitialWeight(double initialWeight) {
        this.initialWeight = initialWeight;
    }

    public double getTargetWeight() {
        return targetWeight;
    }

    public void setTargetWeight(double targetWeight) {
        this.targetWeight = targetWeight;
    }

    public int getTargetWaterMl() {
        return targetWaterMl;
    }

    public void setTargetWaterMl(int targetWaterMl) {
        this.targetWaterMl = targetWaterMl;
    }

    public int getTargetCalorie() {
        return targetCalorie;
    }

    public void setTargetCalorie(int targetCalorie) {
        this.targetCalorie = targetCalorie;
    }
}
