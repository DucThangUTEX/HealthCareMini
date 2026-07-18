package com.example.healthcare_app.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.AIInsightDao;
import com.example.healthcare_app.database.HealthRecordDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.models.AIInsightLog;
import com.example.healthcare_app.models.HealthRecord;
import com.example.healthcare_app.models.UserProfile;
import com.example.healthcare_app.services.AIService;
import com.example.healthcare_app.utils.AIConsentHelper;
import com.example.healthcare_app.utils.AIResponseFormatter;
import com.example.healthcare_app.utils.BmiUtils;
import com.example.healthcare_app.utils.DateUtils;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;
import com.google.android.material.button.MaterialButton;

import java.util.Calendar;
import java.util.Locale;

public class AddHealthRecordActivity extends AppCompatActivity {
    private EditText editDate;
    private EditText editWeight;
    private EditText editWater;
    private EditText editSleep;
    private EditText editMeals;
    private EditText editCalories;
    private EditText editNote;
    private TextView textScreenTitle;
    private TextView textBmiPreview;
    private TextView textWaterPercent;
    private TextView textCaloriesWarning;
    private TextView textExistingInsight;
    private ProgressBar progressAiCalories;
    private MaterialButton buttonEstimateCalories;
    private MaterialButton buttonDeleteRecord;

    private UserProfile profile;
    private HealthRecordDao recordDao;
    private AIInsightDao insightDao;
    private SessionManager sessionManager;
    private final AIService aiService = new AIService();
    private long editingRecordId = -1;
    private int currentUserId;
    private boolean isAiLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_health_record);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        UserProfileDao profileDao = new UserProfileDao(this);
        profile = profileDao.getProfileByUserId(currentUserId);
        if (profile == null) {
            ToastUtils.showShort(this, "Vui lòng tạo hồ sơ trước");
            finish();
            return;
        }

        recordDao = new HealthRecordDao(this);
        insightDao = new AIInsightDao(this);
        bindViews();
        setupListeners();

        editingRecordId = getIntent().getLongExtra("record_id", -1);
        if (editingRecordId > 0) {
            loadRecord(editingRecordId);
        } else {
            editDate.setText(DateUtils.today());
            editWater.setText("0");
            editCalories.setText("0");
        }
        updateBmiPreview();
        updateWaterPercent();
    }

    private void bindViews() {
        textScreenTitle = findViewById(R.id.textScreenTitle);
        editDate = findViewById(R.id.editDate);
        editWeight = findViewById(R.id.editWeight);
        editWater = findViewById(R.id.editWater);
        editSleep = findViewById(R.id.editSleep);
        editMeals = findViewById(R.id.editMeals);
        editCalories = findViewById(R.id.editCalories);
        editNote = findViewById(R.id.editNote);
        textBmiPreview = findViewById(R.id.textBmiPreview);
        textWaterPercent = findViewById(R.id.textWaterPercent);
        textCaloriesWarning = findViewById(R.id.textCaloriesWarning);
        textExistingInsight = findViewById(R.id.textExistingInsight);
        progressAiCalories = findViewById(R.id.progressAiCalories);
        buttonEstimateCalories = findViewById(R.id.buttonEstimateCalories);
        buttonDeleteRecord = findViewById(R.id.buttonDeleteRecord);
    }

    private void setupListeners() {
        addWatcher(editWeight, this::updateBmiPreview);
        addWatcher(editWater, this::updateWaterPercent);

        editDate.setOnClickListener(v -> showDatePicker());
        buttonEstimateCalories.setOnClickListener(v -> AIConsentHelper.runWithConsent(this, this::estimateCalories));
        findViewById(R.id.buttonSaveRecord).setOnClickListener(v -> saveRecord());
        buttonDeleteRecord.setOnClickListener(v -> confirmDelete());
    }

    private void loadRecord(long recordId) {
        HealthRecord record = recordDao.getById(currentUserId, recordId);
        if (record == null) {
            ToastUtils.showShort(this, "Không tìm thấy bản ghi");
            finish();
            return;
        }
        textScreenTitle.setText("Sửa bản ghi sức khỏe");
        editDate.setText(record.getDate());
        editWeight.setText(formatDouble(record.getWeight()));
        editWater.setText(String.valueOf(record.getWaterMl()));
        editSleep.setText(formatDouble(record.getSleepHours()));
        editMeals.setText(record.getMealsText());
        editCalories.setText(String.valueOf(record.getTotalCalories()));
        editNote.setText(record.getNote());
        buttonDeleteRecord.setVisibility(View.VISIBLE);
        loadExistingInsight(record.getDate());
    }

    private void loadExistingInsight(String date) {
        AIInsightLog insight = insightDao.getLatestByDate(currentUserId, date);
        if (insight == null) {
            textExistingInsight.setVisibility(View.GONE);
            return;
        }
        textExistingInsight.setVisibility(View.VISIBLE);
        textExistingInsight.setText("Lời khuyên AI đã lưu:\n" + AIResponseFormatter.insightSummary(insight.getAiResponse()));
    }

    private void estimateCalories() {
        if (isAiLoading) {
            return;
        }
        String mealsText = editMeals.getText().toString().trim();
        if (mealsText.isEmpty()) {
            ToastUtils.showShort(this, "Vui lòng nhập mô tả bữa ăn");
            return;
        }

        setAiLoading(true);
        aiService.estimateCaloriesFromMealText(mealsText, result -> {
            setAiLoading(false);
            if (result.success) {
                if (!isValidAiCalories(result.totalCalories)) {
                    showInvalidAiCalories();
                    return;
                }
                editCalories.setText(String.valueOf(result.totalCalories));
                textCaloriesWarning.setText(result.note);
                ToastUtils.showShort(this, "Đã ước tính calo bằng AI");
            } else {
                showCalorieEstimateError(result.errorMessage);
            }
        });
    }

    private boolean isValidAiCalories(int totalCalories) {
        return totalCalories >= 1 && totalCalories <= 10000;
    }

    private void showInvalidAiCalories() {
        String message = getString(R.string.ai_calorie_invalid_result);
        textCaloriesWarning.setText(message);
        ToastUtils.showLong(this, message);
    }

    private void showCalorieEstimateError(String errorMessage) {
        String message = getString(R.string.ai_calorie_estimate_failed);
        if (isQuotaError(errorMessage)) {
            textCaloriesWarning.setText(getString(R.string.ai_quota_message_format, message));
        } else {
            textCaloriesWarning.setText(message);
        }
        ToastUtils.showLong(this, message);
    }

    private void showDatePicker() {
        Calendar calendar = getDatePickerCalendar();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) ->
                        editDate.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private Calendar getDatePickerCalendar() {
        Calendar calendar = Calendar.getInstance();
        String dateText = editDate.getText().toString().trim();
        if (!DateUtils.isValidDate(dateText)) {
            return calendar;
        }
        String[] parts = dateText.split("-");
        calendar.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        return calendar;
    }

    private void saveRecord() {
        String date = editDate.getText().toString().trim();
        Double weight = readDouble(editWeight);
        Integer water = readInt(editWater);
        Double sleep = readDouble(editSleep);
        Integer calories = readInt(editCalories);

        if (!validateRecordInput(date, weight, water, sleep, calories)) {
            return;
        }

        HealthRecord existingRecord = recordDao.getRecordByDateExcludingId(currentUserId, date, editingRecordId);
        if (existingRecord != null) {
            showDuplicateRecordDialog(existingRecord);
            return;
        }

        HealthRecord record = getRecordForSaving();
        if (record == null) {
            return;
        }
        fillRecord(record, date, weight, water, sleep, calories);
        saveValidatedRecord(record);
    }

    private boolean validateRecordInput(String date, Double weight, Integer water, Double sleep, Integer calories) {
        if (!DateUtils.isValidDate(date)) {
            ToastUtils.showShort(this, "Vui lòng nhập ngày đúng định dạng yyyy-MM-dd");
            return false;
        }
        if (weight == null || weight <= 0) {
            ToastUtils.showShort(this, "Vui lòng nhập cân nặng hợp lệ");
            return false;
        }
        if (water == null || water < 0) {
            ToastUtils.showShort(this, "Vui lòng nhập lượng nước hợp lệ");
            return false;
        }
        if (sleep == null || sleep < 0) {
            ToastUtils.showShort(this, "Vui lòng nhập số giờ ngủ hợp lệ");
            return false;
        }
        if (calories == null || calories < 0) {
            ToastUtils.showShort(this, "Vui lòng nhập lượng calo hợp lệ");
            return false;
        }
        return true;
    }

    private HealthRecord getRecordForSaving() {
        if (editingRecordId <= 0) {
            return new HealthRecord();
        }

        HealthRecord record = recordDao.getById(currentUserId, editingRecordId);
        if (record == null) {
            ToastUtils.showShort(this, getString(R.string.health_record_edit_missing));
        }
        return record;
    }

    private void fillRecord(HealthRecord record, String date, double weight, int water, double sleep, int calories) {
        record.setUserId(currentUserId);
        record.setDate(date);
        record.setWeight(weight);
        record.setBmi(BmiUtils.calculateBmi(weight, profile.getHeight()));
        record.setWaterMl(water);
        record.setSleepHours(sleep);
        record.setMealsText(editMeals.getText().toString().trim());
        record.setTotalCalories(calories);
        record.setNote(editNote.getText().toString().trim());
    }

    private void saveValidatedRecord(HealthRecord record) {
        if (editingRecordId > 0) {
            if (!recordDao.update(record)) {
                ToastUtils.showShort(this, getString(R.string.health_record_update_failed));
                return;
            }
            ToastUtils.showShort(this, "Đã cập nhật bản ghi");
        } else {
            long newRecordId = recordDao.insert(record);
            if (newRecordId <= 0) {
                ToastUtils.showShort(this, getString(R.string.health_record_save_failed));
                return;
            }
            ToastUtils.showShort(this, "Đã lưu bản ghi");
        }
        finish();
    }

    private void showDuplicateRecordDialog(HealthRecord existingRecord) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.health_record_duplicate_message)
                .setPositiveButton(R.string.health_record_open_existing, (dialog, which) -> openExistingRecord(existingRecord))
                .setNegativeButton(R.string.common_cancel, null)
                .show();
    }

    private void openExistingRecord(HealthRecord existingRecord) {
        editingRecordId = existingRecord.getId();
        loadRecord(editingRecordId);
        updateBmiPreview();
        updateWaterPercent();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Xóa bản ghi")
                .setMessage("Bạn có chắc muốn xóa bản ghi này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    recordDao.delete(currentUserId, editingRecordId);
                    ToastUtils.showShort(this, "Đã xóa bản ghi");
                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void updateBmiPreview() {
        Double weight = readDouble(editWeight);
        if (weight == null || weight <= 0 || profile == null) {
            textBmiPreview.setText("BMI sẽ được tính tự động.");
            return;
        }
        double bmi = BmiUtils.calculateBmi(weight, profile.getHeight());
        textBmiPreview.setText("BMI: " + BmiUtils.format(bmi) + " - " + BmiUtils.classifyBmi(bmi)
                + " (phân loại tham khảo)");
    }

    private void updateWaterPercent() {
        Integer water = readInt(editWater);
        if (water == null || profile == null || profile.getTargetWaterMl() <= 0) {
            textWaterPercent.setText("Hoàn thành nước: --");
            return;
        }
        int percent = Math.max(0, Math.min(100, water * 100 / profile.getTargetWaterMl()));
        textWaterPercent.setText("Hoàn thành nước: " + percent + "% mục tiêu " + profile.getTargetWaterMl() + "ml");
    }

    private void setAiLoading(boolean loading) {
        isAiLoading = loading;
        progressAiCalories.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonEstimateCalories.setEnabled(!loading);
        buttonEstimateCalories.setText(loading ? "Đang ước tính..." : "Ước tính calo bằng AI");
    }

    private boolean isQuotaError(String message) {
        String normalized = message == null ? "" : message.toLowerCase(Locale.getDefault());
        return normalized.contains("429")
                || normalized.contains("quota")
                || normalized.contains("rate limit")
                || normalized.contains("giới hạn");
    }

    private void addWatcher(EditText editText, Runnable afterChanged) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                afterChanged.run();
            }
        });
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

    private Integer readInt(EditText editText) {
        try {
            String value = editText.getText().toString().trim();
            return value.isEmpty() ? null : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double readDouble(EditText editText) {
        try {
            String value = editText.getText().toString().trim().replace(",", ".");
            return value.isEmpty() ? null : Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatDouble(double value) {
        return String.format(Locale.getDefault(), "%.1f", value);
    }
}
