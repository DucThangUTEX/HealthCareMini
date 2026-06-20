package com.example.healthcare_app.utils;

import java.util.Locale;

public final class BmiUtils {
    private BmiUtils() {
    }

    public static double calculateBmi(double weightKg, double heightCm) {
        if (weightKg <= 0 || heightCm <= 0) {
            return 0;
        }
        double heightMeters = heightCm / 100.0;
        return weightKg / (heightMeters * heightMeters);
    }

    public static String classifyBmi(double bmi) {
        if (bmi <= 0) {
            return "Chưa có dữ liệu";
        }
        if (bmi < 18.5) {
            return "Gầy";
        }
        if (bmi < 25) {
            return "Bình thường";
        }
        if (bmi < 30) {
            return "Thừa cân";
        }
        return "Béo phì";
    }

    public static String format(double bmi) {
        if (bmi <= 0) {
            return "--";
        }
        return String.format(Locale.getDefault(), "%.1f", bmi);
    }
}
