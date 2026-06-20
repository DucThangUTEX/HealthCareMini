package com.example.healthcare_app.models;

public class AIInsightLog {
    private long id;
    private int userId;
    private String recordDate;
    private String inputSummary;
    private String aiResponse;
    private String createdAt;

    public AIInsightLog() {
    }

    public AIInsightLog(long id, String recordDate, String inputSummary, String aiResponse, String createdAt) {
        this(id, 0, recordDate, inputSummary, aiResponse, createdAt);
    }

    public AIInsightLog(long id, int userId, String recordDate, String inputSummary, String aiResponse, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.recordDate = recordDate;
        this.inputSummary = inputSummary;
        this.aiResponse = aiResponse;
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

    public String getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(String recordDate) {
        this.recordDate = recordDate;
    }

    public String getInputSummary() {
        return inputSummary;
    }

    public void setInputSummary(String inputSummary) {
        this.inputSummary = inputSummary;
    }

    public String getAiResponse() {
        return aiResponse;
    }

    public void setAiResponse(String aiResponse) {
        this.aiResponse = aiResponse;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
