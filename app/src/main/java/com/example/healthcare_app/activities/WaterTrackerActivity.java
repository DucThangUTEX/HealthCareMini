package com.example.healthcare_app.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.HealthRecordDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.database.WaterLogDao;
import com.example.healthcare_app.models.HealthRecord;
import com.example.healthcare_app.models.UserProfile;
import com.example.healthcare_app.utils.DateUtils;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;

public class WaterTrackerActivity extends AppCompatActivity {
    private TextView textWaterTarget;
    private TextView textWaterTotal;
    private TextView textWaterProgress;
    private ProgressBar progressWater;
    private UserProfile profile;
    private WaterLogDao waterLogDao;
    private HealthRecordDao recordDao;
    private SessionManager sessionManager;
    private int currentTotal;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_water_tracker);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        profile = new UserProfileDao(this).getProfileByUserId(currentUserId);
        if (profile == null) {
            ToastUtils.showShort(this, "Vui lòng tạo hồ sơ trước");
            finish();
            return;
        }
        waterLogDao = new WaterLogDao(this);
        recordDao = new HealthRecordDao(this);

        textWaterTarget = findViewById(R.id.textWaterTarget);
        textWaterTotal = findViewById(R.id.textWaterTotal);
        textWaterProgress = findViewById(R.id.textWaterProgress);
        progressWater = findViewById(R.id.progressWaterTracker);

        findViewById(R.id.buttonAdd100).setOnClickListener(v -> addWater(100));
        findViewById(R.id.buttonAdd250).setOnClickListener(v -> addWater(250));
        findViewById(R.id.buttonAdd500).setOnClickListener(v -> addWater(500));
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recordDao != null && profile != null) {
            refresh();
        }
    }

    private void addWater(int amountMl) {
        String today = DateUtils.today();
        HealthRecord todayRecord = recordDao.getLatestByDate(currentUserId, today);
        if (todayRecord == null) {
            showMissingTodayRecordDialog();
            return;
        }

        int newTotal = todayRecord.getWaterMl() + amountMl;
        if (!recordDao.updateWaterForDate(currentUserId, today, newTotal)) {
            ToastUtils.showShort(this, getString(R.string.water_update_failed));
            return;
        }

        long logId = waterLogDao.insert(currentUserId, today, amountMl);
        if (logId <= 0) {
            ToastUtils.showShort(this, getString(R.string.water_log_save_failed));
            refresh();
            return;
        }

        ToastUtils.showShort(this, "Đã thêm " + amountMl + "ml");
        refresh();
    }

    private void refresh() {
        String today = DateUtils.today();
        HealthRecord todayRecord = recordDao.getLatestByDate(currentUserId, today);
        int target = profile.getTargetWaterMl();
        if (todayRecord == null) {
            showNoTodayRecordState(target);
            return;
        }

        currentTotal = todayRecord.getWaterMl();
        int percent = target <= 0 ? 0 : Math.min(100, currentTotal * 100 / target);

        textWaterTarget.setText("Mục tiêu: " + target + "ml/ngày");
        textWaterTotal.setText("Đã uống: " + currentTotal + "ml");
        textWaterProgress.setText("Hoàn thành: " + percent + "%");
        progressWater.setProgress(percent);
    }

    private void showNoTodayRecordState(int target) {
        currentTotal = 0;
        textWaterTarget.setText("Mục tiêu: " + target + "ml/ngày");
        textWaterTotal.setText(R.string.water_no_record_total);
        textWaterProgress.setText(R.string.water_no_record_progress);
        progressWater.setProgress(0);
    }

    private void showMissingTodayRecordDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.water_missing_record_title)
                .setMessage(R.string.water_missing_record_message)
                .setPositiveButton(R.string.water_create_record, (dialog, which) ->
                        startActivity(new Intent(this, AddHealthRecordActivity.class)))
                .setNegativeButton(R.string.common_cancel, null)
                .show();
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
