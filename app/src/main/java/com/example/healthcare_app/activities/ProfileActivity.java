package com.example.healthcare_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.ReminderDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.models.Reminder;
import com.example.healthcare_app.models.UserProfile;
import com.example.healthcare_app.services.ReminderScheduler;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {
    private TextInputLayout tilName;
    private TextInputLayout tilAge;
    private TextInputLayout tilHeight;
    private TextInputLayout tilCurrentWeight;
    private TextInputLayout tilTargetWeight;
    private TextInputLayout tilTargetCalorie;
    private TextInputLayout tilTargetWater;

    private TextInputEditText edtName;
    private TextInputEditText edtAge;
    private TextInputEditText edtHeight;
    private TextInputEditText edtCurrentWeight;
    private TextInputEditText edtTargetWeight;
    private TextInputEditText edtTargetCalorie;
    private TextInputEditText edtTargetWater;

    private MaterialButton btnSaveProfile;
    private MaterialButton btnLogout;

    private UserProfileDao profileDao;
    private UserProfile currentProfile;
    private SessionManager sessionManager;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        profileDao = new UserProfileDao(this);
        bindViews();
        loadProfile();

        btnSaveProfile.setOnClickListener(v -> saveProfile());
        btnLogout.setOnClickListener(v -> logout());
    }

    private void bindViews() {
        tilName = findViewById(R.id.tilName);
        tilAge = findViewById(R.id.tilAge);
        tilHeight = findViewById(R.id.tilHeight);
        tilCurrentWeight = findViewById(R.id.tilCurrentWeight);
        tilTargetWeight = findViewById(R.id.tilTargetWeight);
        tilTargetCalorie = findViewById(R.id.tilTargetCalorie);
        tilTargetWater = findViewById(R.id.tilTargetWater);

        edtName = findViewById(R.id.edtName);
        edtAge = findViewById(R.id.edtAge);
        edtHeight = findViewById(R.id.edtHeight);
        edtCurrentWeight = findViewById(R.id.edtCurrentWeight);
        edtTargetWeight = findViewById(R.id.edtTargetWeight);
        edtTargetCalorie = findViewById(R.id.edtTargetCalorie);
        edtTargetWater = findViewById(R.id.edtTargetWater);

        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadProfile() {
        currentProfile = profileDao.getProfileByUserId(currentUserId);
        if (currentProfile == null) {
            edtTargetWater.setText("2000");
            return;
        }
        edtName.setText(currentProfile.getName());
        edtAge.setText(String.valueOf(currentProfile.getAge()));
        edtHeight.setText(formatDouble(currentProfile.getHeight()));
        edtCurrentWeight.setText(formatDouble(currentProfile.getInitialWeight()));
        edtTargetWeight.setText(formatDouble(currentProfile.getTargetWeight()));
        edtTargetCalorie.setText(String.valueOf(currentProfile.getTargetCalorie()));
        edtTargetWater.setText(String.valueOf(currentProfile.getTargetWaterMl()));
    }

    private void saveProfile() {
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }

        clearValidationErrors();

        String name = readText(edtName);
        Integer age = readInt(edtAge);
        Double height = readDouble(edtHeight);
        Double currentWeight = readDouble(edtCurrentWeight);
        Double targetWeight = readDouble(edtTargetWeight);
        Integer targetCalorie = readInt(edtTargetCalorie);
        Integer targetWater = readInt(edtTargetWater);

        if (name.isEmpty()) {
            showValidationError(tilName, edtName, "Vui l\u00f2ng nh\u1eadp h\u1ecd t\u00ean");
            return;
        }
        if (age == null || age <= 0) {
            showValidationError(tilAge, edtAge, "Vui l\u00f2ng nh\u1eadp tu\u1ed5i h\u1ee3p l\u1ec7");
            return;
        }
        if (height == null || height <= 0) {
            showValidationError(tilHeight, edtHeight, "Vui l\u00f2ng nh\u1eadp chi\u1ec1u cao h\u1ee3p l\u1ec7");
            return;
        }
        if (currentWeight == null || currentWeight <= 0) {
            showValidationError(tilCurrentWeight, edtCurrentWeight, "Vui l\u00f2ng nh\u1eadp c\u00e2n n\u1eb7ng h\u1ee3p l\u1ec7");
            return;
        }
        if (targetWeight == null || targetWeight <= 0) {
            showValidationError(tilTargetWeight, edtTargetWeight, "Vui l\u00f2ng nh\u1eadp m\u1ee5c ti\u00eau c\u00e2n n\u1eb7ng h\u1ee3p l\u1ec7");
            return;
        }
        if (targetCalorie == null || targetCalorie <= 0) {
            showValidationError(tilTargetCalorie, edtTargetCalorie, "Vui l\u00f2ng nh\u1eadp m\u1ee5c ti\u00eau calo h\u1ee3p l\u1ec7");
            return;
        }
        if (targetWater == null || targetWater <= 0) {
            showValidationError(tilTargetWater, edtTargetWater, "Vui l\u00f2ng nh\u1eadp m\u1ee5c ti\u00eau n\u01b0\u1edbc h\u1ee3p l\u1ec7");
            return;
        }

        UserProfile profile = currentProfile == null ? new UserProfile() : currentProfile;
        profile.setUserId(currentUserId);
        profile.setName(name);
        profile.setAge(age);
        profile.setHeight(height);
        profile.setInitialWeight(currentWeight);
        profile.setTargetWeight(targetWeight);
        profile.setTargetCalorie(targetCalorie);
        profile.setTargetWaterMl(targetWater);

        profileDao.save(profile);
        ToastUtils.showShort(this, "L\u01b0u h\u1ed3 s\u01a1 th\u00e0nh c\u00f4ng");

        if (getIntent().getBooleanExtra("from_splash", false)) {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
        finish();
    }

    private void logout() {
        cancelCurrentUserReminders();
        sessionManager.logout();
        ToastUtils.showShort(this, "\u0110\u00e3 \u0111\u0103ng xu\u1ea5t");
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void cancelCurrentUserReminders() {
        List<Reminder> reminders = new ReminderDao(this).getAll(currentUserId);
        ReminderScheduler scheduler = new ReminderScheduler();
        for (Reminder reminder : reminders) {
            scheduler.cancelReminder(this, reminder);
        }
    }

    private void clearValidationErrors() {
        tilName.setError(null);
        tilAge.setError(null);
        tilHeight.setError(null);
        tilCurrentWeight.setError(null);
        tilTargetWeight.setError(null);
        tilTargetCalorie.setError(null);
        tilTargetWater.setError(null);
    }

    private void showValidationError(TextInputLayout layout, EditText editText, String message) {
        layout.setError(message);
        editText.requestFocus();
        ToastUtils.showShort(this, message);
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

    private String readText(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private Integer readInt(EditText editText) {
        try {
            String value = readText(editText);
            return value.isEmpty() ? null : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double readDouble(EditText editText) {
        try {
            String value = readText(editText).replace(",", ".");
            return value.isEmpty() ? null : Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatDouble(double value) {
        if (value == Math.rint(value)) {
            return String.format(Locale.getDefault(), "%.0f", value);
        }
        return String.format(Locale.getDefault(), "%.1f", value);
    }
}
