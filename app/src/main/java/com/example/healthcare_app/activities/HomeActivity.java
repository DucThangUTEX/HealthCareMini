package com.example.healthcare_app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.AIInsightDao;
import com.example.healthcare_app.database.HealthRecordDao;
import com.example.healthcare_app.database.ReminderDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.database.WaterLogDao;
import com.example.healthcare_app.models.AIInsightLog;
import com.example.healthcare_app.models.HealthRecord;
import com.example.healthcare_app.models.Reminder;
import com.example.healthcare_app.models.UserProfile;
import com.example.healthcare_app.services.ReminderScheduler;
import com.example.healthcare_app.utils.AIResponseFormatter;
import com.example.healthcare_app.utils.BmiUtils;
import com.example.healthcare_app.utils.DateUtils;
import com.example.healthcare_app.utils.NotificationUtils;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private static final int REQUEST_NOTIFICATIONS = 2001;
    private static final String KEY_SELECTED_TAB = "selected_tab";

    private View tabDashboard;
    private View tabSettings;
    private TextView textWelcome;
    private TextView textWeight;
    private TextView textBmi;
    private TextView textCalories;
    private TextView textWater;
    private TextView textSleep;
    private TextView textReminder;
    private TextView textInsight;
    private ProgressBar progressWater;

    private UserProfileDao profileDao;
    private HealthRecordDao recordDao;
    private WaterLogDao waterLogDao;
    private ReminderDao reminderDao;
    private AIInsightDao insightDao;
    private SessionManager sessionManager;
    private int currentUserId;
    private int selectedTabId = R.id.navDashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        NotificationUtils.createReminderChannel(this);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        profileDao = new UserProfileDao(this);
        recordDao = new HealthRecordDao(this);
        waterLogDao = new WaterLogDao(this);
        reminderDao = new ReminderDao(this);
        insightDao = new AIInsightDao(this);

        bindViews();
        setupButtons();
        setupBottomNavigation(savedInstanceState);
        requestNotificationPermissionIfNeeded();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, selectedTabId);
    }

    private void bindViews() {
        tabDashboard = findViewById(R.id.tabDashboard);
        tabSettings = findViewById(R.id.tabSettings);
        textWelcome = findViewById(R.id.textWelcome);
        textWeight = findViewById(R.id.textWeight);
        textBmi = findViewById(R.id.textBmi);
        textCalories = findViewById(R.id.textCalories);
        textWater = findViewById(R.id.textWater);
        textSleep = findViewById(R.id.textSleep);
        textReminder = findViewById(R.id.textReminder);
        textInsight = findViewById(R.id.textInsight);
        progressWater = findViewById(R.id.progressWater);
    }

    private void setupButtons() {
        MaterialButton buttonAddRecord = findViewById(R.id.buttonAddRecord);
        MaterialButton buttonAnalyzeAi = findViewById(R.id.buttonAnalyzeAi);
        MaterialButton buttonWater = findViewById(R.id.buttonWater);
        MaterialButton buttonHistory = findViewById(R.id.buttonHistory);
        MaterialButton buttonStats = findViewById(R.id.buttonStats);
        MaterialButton buttonReminder = findViewById(R.id.buttonReminder);
        MaterialButton buttonProfile = findViewById(R.id.buttonProfile);
        MaterialButton buttonLogout = findViewById(R.id.buttonLogout);

        buttonAddRecord.setOnClickListener(v -> startActivity(new Intent(this, AddHealthRecordActivity.class)));
        buttonWater.setOnClickListener(v -> startActivity(new Intent(this, WaterTrackerActivity.class)));
        buttonHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        buttonStats.setOnClickListener(v -> startActivity(new Intent(this, StatisticsActivity.class)));
        buttonReminder.setOnClickListener(v -> startActivity(new Intent(this, ReminderActivity.class)));
        buttonProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        buttonLogout.setOnClickListener(v -> logout());
        buttonAnalyzeAi.setOnClickListener(v -> {
            HealthRecord todayRecord = recordDao.getLatestByDate(currentUserId, DateUtils.today());
            if (todayRecord == null) {
                ToastUtils.showShort(this, "H\u00e3y th\u00eam b\u1ea3n ghi h\u00f4m nay tr\u01b0\u1edbc khi ph\u00e2n t\u00edch AI");
                return;
            }
            Intent intent = new Intent(this, AIInsightActivity.class);
            intent.putExtra("date", DateUtils.today());
            startActivity(intent);
        });
    }

    private void setupBottomNavigation(Bundle savedInstanceState) {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        selectedTabId = savedInstanceState == null
                ? R.id.navDashboard
                : savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.navDashboard);

        bottomNavigation.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        bottomNavigation.setSelectedItemId(selectedTabId);
        showTab(selectedTabId);
    }

    private void showTab(int itemId) {
        boolean showSettings = itemId == R.id.navSettings;
        tabDashboard.setVisibility(showSettings ? View.GONE : View.VISIBLE);
        tabSettings.setVisibility(showSettings ? View.VISIBLE : View.GONE);
        selectedTabId = showSettings ? R.id.navSettings : R.id.navDashboard;
    }

    private void refreshDashboard() {
        if (sessionManager == null || !sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }

        UserProfile profile = profileDao.getProfileByUserId(currentUserId);
        if (profile == null) {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("from_splash", true);
            startActivity(intent);
            finish();
            return;
        }

        String today = DateUtils.today();
        HealthRecord todayRecord = recordDao.getLatestByDate(currentUserId, today);
        HealthRecord latestRecord = todayRecord != null ? todayRecord : recordDao.getLatestRecord(currentUserId);

        textWelcome.setText("Xin ch\u00e0o, " + profile.getName());
        double displayWeight = latestRecord == null ? profile.getInitialWeight() : latestRecord.getWeight();
        double displayBmi = latestRecord == null
                ? BmiUtils.calculateBmi(profile.getInitialWeight(), profile.getHeight())
                : latestRecord.getBmi();
        int waterFromLog = waterLogDao.getTotalByDate(currentUserId, today);
        int waterFromRecord = todayRecord == null ? 0 : todayRecord.getWaterMl();
        int waterTotal = Math.max(waterFromLog, waterFromRecord);
        int waterPercent = profile.getTargetWaterMl() <= 0 ? 0 : Math.min(100, waterTotal * 100 / profile.getTargetWaterMl());

        textWeight.setText(String.format(Locale.getDefault(), "C\u00e2n n\u1eb7ng m\u1edbi nh\u1ea5t: %.1f kg", displayWeight));
        textBmi.setText("BMI: " + BmiUtils.format(displayBmi) + " - " + BmiUtils.classifyBmi(displayBmi)
                + " (ph\u00e2n lo\u1ea1i tham kh\u1ea3o)");
        textCalories.setText(todayRecord == null
                ? "Calo h\u00f4m nay: ch\u01b0a c\u00f3 b\u1ea3n ghi"
                : "Calo h\u00f4m nay: " + todayRecord.getTotalCalories() + " / " + profile.getTargetCalorie() + " kcal");
        textWater.setText("N\u01b0\u1edbc h\u00f4m nay: " + waterTotal + " / " + profile.getTargetWaterMl() + " ml (" + waterPercent + "%)");
        progressWater.setProgress(waterPercent);
        textSleep.setText(todayRecord == null
                ? "Gi\u1ea5c ng\u1ee7: ch\u01b0a c\u00f3 b\u1ea3n ghi"
                : String.format(Locale.getDefault(), "Gi\u1ea5c ng\u1ee7: %.1f gi\u1edd", todayRecord.getSleepHours()));

        Reminder nextReminder = reminderDao.getNextActive(currentUserId);
        textReminder.setText(nextReminder == null
                ? "Nh\u1eafc nh\u1edf g\u1ea7n nh\u1ea5t: ch\u01b0a c\u00f3"
                : "Nh\u1eafc nh\u1edf g\u1ea7n nh\u1ea5t: " + nextReminder.getTitle() + " l\u00fac " + nextReminder.getTime());

        AIInsightLog insight = insightDao.getLatestByDate(currentUserId, today);
        textInsight.setText(insight == null
                ? "Ch\u01b0a c\u00f3 l\u1eddi khuy\u00ean AI cho h\u00f4m nay."
                : AIResponseFormatter.insightSummary(insight.getAiResponse()));
    }

    private void logout() {
        List<Reminder> reminders = reminderDao.getAll(currentUserId);
        ReminderScheduler scheduler = new ReminderScheduler();
        for (Reminder reminder : reminders) {
            scheduler.cancelReminder(this, reminder);
        }
        sessionManager.logout();
        ToastUtils.showShort(this, "\u0110\u00e3 \u0111\u0103ng xu\u1ea5t");
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
    }
}
