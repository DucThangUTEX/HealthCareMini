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

import java.util.ArrayList;
import java.util.List;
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
    private boolean isAiLoading;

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
        if (isAiLoading) {
            return;
        }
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
                String errorMessage = result.errorMessage == null || result.errorMessage.trim().isEmpty()
                        ? "Gemini API chưa khả dụng, app đang dùng gợi ý local tạm thời."
                        : result.errorMessage;
                textInsightResult.setText(generateFallbackInsight());
                ToastUtils.showLong(this, errorMessage);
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

    private String generateFallbackInsight() {
        double bmi = record.getBmi() > 0 ? record.getBmi() : BmiUtils.calculateBmi(record.getWeight(), profile.getHeight());
        int water = getWaterForDate();
        int targetWater = profile.getTargetWaterMl();
        int calories = record.getTotalCalories();
        int targetCalories = profile.getTargetCalorie();
        String mealsText = record.getMealsText() == null ? "" : record.getMealsText().toLowerCase(Locale.getDefault());

        String summary;
        List<String> advice = new ArrayList<>();
        if (bmi >= 25) {
            summary = "BMI hiện đang ở mức thừa cân, nên kiểm soát năng lượng nạp vào và duy trì vận động nhẹ.";
            advice.add("Giảm đồ ngọt, món chiên nhiều dầu mỡ và ưu tiên rau xanh, đạm nạc.");
        } else if (bmi < 18.5) {
            summary = "BMI hơi thấp, nên ăn đủ bữa và tăng dinh dưỡng một cách đều đặn.";
            advice.add("Bổ sung bữa phụ lành mạnh như sữa, trứng, các loại hạt hoặc trái cây.");
        } else {
            summary = "BMI đang trong khoảng bình thường, nên tiếp tục duy trì thói quen hiện tại.";
            advice.add("Duy trì ăn uống cân bằng và vận động nhẹ đều đặn.");
        }

        String waterComment;
        if (targetWater > 0 && water < targetWater * 0.7) {
            waterComment = "Lượng nước hôm nay còn dưới 70% mục tiêu, nên uống thêm nước trong ngày.";
            advice.add("Chia nhỏ lượng nước uống theo từng khung giờ để dễ đạt mục tiêu.");
        } else if (targetWater > 0) {
            waterComment = "Lượng nước đang tương đối ổn so với mục tiêu.";
        } else {
            waterComment = "Chưa có mục tiêu nước rõ ràng để so sánh.";
        }

        String sleepComment;
        if (record.getSleepHours() < 7) {
            sleepComment = "Thời gian ngủ dưới 7 giờ, nên ưu tiên ngủ đủ 7-8 giờ.";
            advice.add("Cố gắng ngủ sớm hơn và hạn chế dùng điện thoại sát giờ ngủ.");
        } else {
            sleepComment = "Thời gian ngủ đang ở mức phù hợp.";
        }

        String calorieComment;
        if (targetCalories > 0 && calories > targetCalories) {
            calorieComment = "Calo hôm nay vượt mục tiêu, nên giảm khẩu phần hoặc hạn chế bữa khuya.";
            advice.add("Nếu còn đói buổi tối, ưu tiên món nhẹ ít đường và ít dầu mỡ.");
        } else if (targetCalories > 0 && calories < targetCalories * 0.7) {
            calorieComment = "Calo khá thấp so với mục tiêu, không nên bỏ bữa.";
            advice.add("Ăn đủ bữa chính để tránh thiếu năng lượng trong ngày.");
        } else if (targetCalories > 0) {
            calorieComment = "Calo đang tương đối phù hợp với mục tiêu.";
        } else {
            calorieComment = "Chưa có mục tiêu calo rõ ràng để so sánh.";
        }

        if (mealsText.contains("không ăn sáng") || mealsText.contains("bỏ bữa")) {
            advice.add("Không nên bỏ bữa sáng; hãy chuẩn bị một bữa đơn giản nhưng đủ năng lượng.");
        }
        while (advice.size() < 3) {
            advice.add("Theo dõi lại cân nặng, nước uống, giấc ngủ và calo mỗi ngày để điều chỉnh kịp thời.");
        }

        return "Gemini API đang bị giới hạn quota/model, dưới đây là gợi ý tạm thời từ logic local:\n\n"
                + "Tóm tắt:\n" + summary + "\n\n"
                + "Calo:\n" + calorieComment + "\n\n"
                + "Nước uống:\n" + waterComment + "\n\n"
                + "Giấc ngủ:\n" + sleepComment + "\n\n"
                + "Lời khuyên:\n"
                + "1. " + advice.get(0) + "\n"
                + "2. " + advice.get(1) + "\n"
                + "3. " + advice.get(2) + "\n\n"
                + "Lưu ý:\n"
                + "Đây là gợi ý tham khảo, không thay thế tư vấn y tế.";
    }

    private void setLoading(boolean loading) {
        isAiLoading = loading;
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
