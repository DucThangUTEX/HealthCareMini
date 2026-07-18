package com.example.healthcare_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.UserDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.services.ReminderScheduler;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.NotificationUtils;
import com.example.healthcare_app.utils.ToastUtils;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        NotificationUtils.createReminderChannel(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sessionManager = new SessionManager(this);
            if (!sessionManager.isLoggedIn()) {
                if (sessionManager.hasLoginFlag()) {
                    sessionManager.clearSession();
                    ToastUtils.showShort(this, "Phi\u00ean \u0111\u0103ng nh\u1eadp kh\u00f4ng h\u1ee3p l\u1ec7, vui l\u00f2ng \u0111\u0103ng nh\u1eadp l\u1ea1i");
                }
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            int userId = sessionManager.getCurrentUserId();
            if (new UserDao(this).getUserById(userId) == null) {
                sessionManager.clearSession();
                ToastUtils.showShort(this, "Phi\u00ean \u0111\u0103ng nh\u1eadp kh\u00f4ng h\u1ee3p l\u1ec7, vui l\u00f2ng \u0111\u0103ng nh\u1eadp l\u1ea1i");
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            new ReminderScheduler().rescheduleAll(this, userId);

            UserProfileDao profileDao = new UserProfileDao(this);
            Intent intent;
            if (!profileDao.hasProfile(userId)) {
                intent = new Intent(this, ProfileActivity.class);
                intent.putExtra("from_splash", true);
            } else {
                intent = new Intent(this, HomeActivity.class);
            }
            startActivity(intent);
            finish();
        }, 900);
    }
}
