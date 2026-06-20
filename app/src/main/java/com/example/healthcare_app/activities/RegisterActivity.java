package com.example.healthcare_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.UserDao;
import com.example.healthcare_app.models.User;
import com.example.healthcare_app.utils.DateUtils;
import com.example.healthcare_app.utils.PasswordUtils;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;

import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {
    private EditText editName;
    private EditText editEmail;
    private EditText editPassword;
    private EditText editConfirmPassword;
    private UserDao userDao;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userDao = new UserDao(this);
        sessionManager = new SessionManager(this);
        bindViews();

        findViewById(R.id.buttonRegister).setOnClickListener(v -> register());
        findViewById(R.id.textGoLogin).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void bindViews() {
        editName = findViewById(R.id.editRegisterName);
        editEmail = findViewById(R.id.editRegisterEmail);
        editPassword = findViewById(R.id.editRegisterPassword);
        editConfirmPassword = findViewById(R.id.editRegisterConfirmPassword);
    }

    private void register() {
        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = editPassword.getText().toString();
        String confirmPassword = editConfirmPassword.getText().toString();

        if (name.isEmpty()) {
            ToastUtils.showShort(this, "Vui l\u00f2ng nh\u1eadp t\u00ean");
            return;
        }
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
        if (password.length() < 6) {
            ToastUtils.showShort(this, "M\u1eadt kh\u1ea9u ph\u1ea3i c\u00f3 \u00edt nh\u1ea5t 6 k\u00fd t\u1ef1");
            return;
        }
        if (!password.equals(confirmPassword)) {
            ToastUtils.showShort(this, "M\u1eadt kh\u1ea9u x\u00e1c nh\u1eadn kh\u00f4ng kh\u1edbp");
            return;
        }
        if (userDao.isEmailExists(email)) {
            ToastUtils.showShort(this, "Email n\u00e0y \u0111\u00e3 \u0111\u01b0\u1ee3c \u0111\u0103ng k\u00fd");
            return;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtils.hashPassword(password));
        user.setCreatedAt(DateUtils.nowDateTime());

        long userId = userDao.registerUser(user);
        if (userId <= 0) {
            ToastUtils.showShort(this, "Email n\u00e0y \u0111\u00e3 \u0111\u01b0\u1ee3c \u0111\u0103ng k\u00fd");
            return;
        }

        user.setId((int) userId);
        sessionManager.saveLoginSession(user);
        ToastUtils.showShort(this, "\u0110\u0103ng k\u00fd th\u00e0nh c\u00f4ng");

        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("from_splash", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
