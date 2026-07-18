package com.example.healthcare_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.UserDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.models.User;
import com.example.healthcare_app.services.ReminderScheduler;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private EditText editEmail;
    private EditText editPassword;
    private UserDao userDao;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userDao = new UserDao(this);
        sessionManager = new SessionManager(this);
        editEmail = findViewById(R.id.editLoginEmail);
        editPassword = findViewById(R.id.editLoginPassword);

        findViewById(R.id.buttonLogin).setOnClickListener(v -> login());
        findViewById(R.id.textGoRegister).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class))
        );
    }

    private void login() {
        String email = editEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = editPassword.getText().toString();

        if (email.isEmpty()) {
            ToastUtils.showShort(this, "Vui l\u00f2ng nh\u1eadp email");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            ToastUtils.showShort(this, "Email kh\u00f4ng h\u1ee3p l\u1ec7");
            return;
        }
        if (password.isEmpty()) {
            ToastUtils.showShort(this, "Vui l\u00f2ng nh\u1eadp m\u1eadt kh\u1ea9u");
            return;
        }

        User user = userDao.login(email, password);
        if (user == null) {
            ToastUtils.showShort(this, "Email ho\u1eb7c m\u1eadt kh\u1ea9u kh\u00f4ng \u0111\u00fang");
            return;
        }

        sessionManager.saveLoginSession(user);
        new ReminderScheduler().rescheduleAll(this, user.getId());
        ToastUtils.showShort(this, "\u0110\u0103ng nh\u1eadp th\u00e0nh c\u00f4ng");
        openNextScreen(user.getId());
    }

    private void openNextScreen(int userId) {
        Intent intent;
        if (new UserProfileDao(this).hasProfile(userId)) {
            intent = new Intent(this, HomeActivity.class);
        } else {
            intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("from_splash", true);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
