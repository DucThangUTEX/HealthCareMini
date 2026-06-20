package com.example.healthcare_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.AIInsightDao;
import com.example.healthcare_app.database.HealthRecordDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.database.WaterLogDao;
import com.example.healthcare_app.models.AIInsightLog;
import com.example.healthcare_app.models.HealthRecord;
import com.example.healthcare_app.models.UserProfile;
import com.example.healthcare_app.services.AIService;
import com.example.healthcare_app.utils.AIResponseFormatter;
import com.example.healthcare_app.utils.BmiUtils;
import com.example.healthcare_app.utils.DateUtils;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class AIInsightActivity extends AppCompatActivity {
    private TextView textInsightInput;
    private TextView textInsightResult;
    private ProgressBar progressInsight;
    private MaterialButton buttonRunInsight;

    private UserProfile profile;
    private HealthRecord record;
    private String recordDate;
    private AIInsightDao insightDao;
    private SessionManager sessionManager;
    private final AIService aiService = new AIService();
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_insight);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        textInsightInput = findViewById(R.id.textInsightInput);
        textInsightResult = findViewById(R.id.textInsightResult);
        progressInsight = findViewById(R.id.progressInsight);
        buttonRunInsight = findViewById(R.id.buttonRunInsight);

        recordDate = getIntent().getStringExtra("date");
        if (recordDate == null || recordDate.trim().isEmpty()) {
            recordDate = DateUtils.today();
        }

        insightDao = new AIInsightDao(this);
        loadData();
        buttonRunInsight.setOnClickListener(v -> runAiInsight());
    }

    private void loadData() {
        profile = new UserProfileDao(this).getProfileByUserId(currentUserId);
        record = new HealthRecordDao(this).getLatestByDate(currentUserId, recordDate);

        if (profile == null || record == null) {
            textInsightInput.setText("Chưa có đủ dữ liệu để phân tích. Hãy tạo hồ sơ và thêm bản ghi hôm nay.");
            buttonRunInsight.setEnabled(false);
            return;
        }

        textInsightInput.setText(buildInputSummary());
        AIInsightLog existingInsight = insightDao.getLatestByDate(currentUserId, recordDate);
        if (existingInsight != null) {
            textInsightResult.setText(AIResponseFormatter.formatInsight(existingInsight.getAiResponse()));
        }
    }

    private void runAiInsight() {
        if (profile == null || record == null) {
            ToastUtils.showShort(this, "Chưa có đủ dữ liệu để phân tích");
            return;
        }

        setLoading(true);
        AIService.HealthInsightInput input = new AIService.HealthInsightInput();
        input.heightCm = profile.getHeight();
        input.weightKg = record.getWeight();
        input.bmi = record.getBmi() > 0 ? record.getBmi() : BmiUtils.calculateBmi(record.getWeight(), profile.getHeight());
        input.waterMl = getWaterForDate();
        input.targetWaterMl = profile.getTargetWaterMl();
        input.sleepHours = record.getSleepHours();
        input.mealsText = record.getMealsText();
        input.totalCalories = record.getTotalCalories();
        input.targetCalories = profile.getTargetCalorie();
        input.note = record.getNote();

        aiService.generateHealthInsight(input, result -> {
            setLoading(false);
            if (result.success) {
                String inputSummary = buildInputSummary();
                insightDao.insert(currentUserId, recordDate, inputSummary, result.rawJson);
                textInsightResult.setText(AIResponseFormatter.formatInsight(result.rawJson));
                ToastUtils.showShort(this, "Đã lưu lời khuyên AI");
            } else {
                textInsightResult.setText(result.errorMessage);
                ToastUtils.showLong(this, result.errorMessage);
            }
        });
    }

    private String buildInputSummary() {
        int water = getWaterForDate();
        double bmi = record.getBmi() > 0 ? record.getBmi() : BmiUtils.calculateBmi(record.getWeight(), profile.getHeight());
        return String.format(
                Locale.getDefault(),
                "Ngày: %s\nChiều cao: %.1fcm\nCân nặng: %.1fkg\nBMI: %s (%s)\nNước: %d/%dml\nNgủ: %.1fh\nCalo: %d/%dkcal\nBữa ăn: %s\nGhi chú: %s",
                recordDate,
                profile.getHeight(),
                record.getWeight(),
                BmiUtils.format(bmi),
                BmiUtils.classifyBmi(bmi),
                water,
                profile.getTargetWaterMl(),
                record.getSleepHours(),
                record.getTotalCalories(),
                profile.getTargetCalorie(),
                emptyToDash(record.getMealsText()),
                emptyToDash(record.getNote())
        );
    }

    private int getWaterForDate() {
        int logWater = new WaterLogDao(this).getTotalByDate(currentUserId, recordDate);
        return Math.max(logWater, record.getWaterMl());
    }

    private String emptyToDash(String value) {
        return value == null || value.trim().isEmpty() ? "--" : value;
    }

    private void setLoading(boolean loading) {
        progressInsight.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonRunInsight.setEnabled(!loading);
        buttonRunInsight.setText(loading ? "Đang phân tích..." : "Phân tích bằng AI");
    }

    private void openLoginWithInvalidSession() {
        if (sessionManager != null) {
            sessionManager.clearSession();
        }
        ToastUtils.showShort(this, "Phi\u00ean \u0111\u0103ng nh\u1eadp kh\u00f4ng h\u1ee3p l\u1ec7, vui l\u00f2ng \u0111\u0103ng nh\u1eadp l\u1ea1i");
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
