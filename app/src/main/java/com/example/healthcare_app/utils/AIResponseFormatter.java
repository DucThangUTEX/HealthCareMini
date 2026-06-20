package com.example.healthcare_app.utils;

import org.json.JSONArray;
import org.json.JSONObject;

public final class AIResponseFormatter {
    private AIResponseFormatter() {
    }

    public static String formatInsight(String rawJson) {
        try {
            JSONObject json = new JSONObject(rawJson);
            StringBuilder builder = new StringBuilder();
            appendIfPresent(builder, "Tổng quan", json.optString("summary", ""));
            appendIfPresent(builder, "Calo", json.optString("calorie_comment", ""));
            appendIfPresent(builder, "Nước", json.optString("water_comment", ""));
            appendIfPresent(builder, "Giấc ngủ", json.optString("sleep_comment", ""));
            JSONArray advice = json.optJSONArray("advice");
            if (advice != null && advice.length() > 0) {
                builder.append("\nLời khuyên:\n");
                for (int i = 0; i < advice.length(); i++) {
                    builder.append("- ").append(advice.optString(i)).append("\n");
                }
            }
            appendIfPresent(builder, "Lưu ý", json.optString("safety_note", ""));
            return builder.toString().trim();
        } catch (Exception e) {
            return rawJson == null || rawJson.trim().isEmpty() ? "Chưa có dữ liệu AI." : rawJson;
        }
    }

    public static String insightSummary(String rawJson) {
        try {
            JSONObject json = new JSONObject(rawJson);
            String summary = json.optString("summary", "");
            return summary.trim().isEmpty() ? formatInsight(rawJson) : summary;
        } catch (Exception e) {
            return rawJson == null || rawJson.trim().isEmpty() ? "Chưa có lời khuyên AI." : rawJson;
        }
    }

    private static void appendIfPresent(StringBuilder builder, String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        if (builder.length() > 0) {
            builder.append("\n\n");
        }
        builder.append(label).append(": ").append(value);
    }
}
