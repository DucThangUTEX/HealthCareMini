package com.example.healthcare_app.activities;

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

    private void addWater(int amountMl) {
        String today = DateUtils.today();
        waterLogDao.insert(currentUserId, today, amountMl);
        int newTotal = currentTotal + amountMl;
        recordDao.updateWaterForDate(currentUserId, today, newTotal);
        ToastUtils.showShort(this, "Đã thêm " + amountMl + "ml");
        refresh();
    }

    private void refresh() {
        String today = DateUtils.today();
        int logTotal = waterLogDao.getTotalByDate(currentUserId, today);
        HealthRecord todayRecord = recordDao.getLatestByDate(currentUserId, today);
        int recordWater = todayRecord == null ? 0 : todayRecord.getWaterMl();
        currentTotal = Math.max(logTotal, recordWater);
        int target = profile.getTargetWaterMl();
        int percent = target <= 0 ? 0 : Math.min(100, currentTotal * 100 / target);

        textWaterTarget.setText("Mục tiêu: " + target + "ml/ngày");
        textWaterTotal.setText("Đã uống: " + currentTotal + "ml");
        textWaterProgress.setText("Hoàn thành: " + percent + "%");
        progressWater.setProgress(percent);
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
