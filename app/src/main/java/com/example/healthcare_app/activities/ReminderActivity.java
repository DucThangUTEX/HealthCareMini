package com.example.healthcare_app.activities;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthcare_app.R;
import com.example.healthcare_app.adapters.ReminderAdapter;
import com.example.healthcare_app.database.ReminderDao;
import com.example.healthcare_app.models.Reminder;
import com.example.healthcare_app.services.ReminderScheduler;
import com.example.healthcare_app.utils.Constants;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Calendar;
import java.util.Locale;

public class ReminderActivity extends AppCompatActivity {
    private static final int REQUEST_NOTIFICATIONS = 3001;
    private static final String[] TYPE_OPTIONS = {
            Constants.REMINDER_TYPE_WATER,
            Constants.REMINDER_TYPE_MEDICINE,
            Constants.REMINDER_TYPE_EXERCISE,
            Constants.REMINDER_TYPE_RECORD
    };
    private static final String[] REPEAT_LABELS = {"Một lần", "Hằng ngày"};

    private EditText editReminderTitle;
    private Spinner spinnerReminderType;
    private Spinner spinnerRepeatType;
    private TextView textReminderTime;
    private SwitchMaterial switchReminderActive;
    private MaterialButton buttonSaveReminder;
    private ReminderAdapter adapter;
    private ReminderDao reminderDao;
    private SessionManager sessionManager;
    private final ReminderScheduler scheduler = new ReminderScheduler();
    private Reminder editingReminder;
    private String selectedTime = "";
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        reminderDao = new ReminderDao(this);
        bindViews();
        setupSpinners();
        setupRecycler();
        setupActions();
        requestNotificationPermissionIfNeeded();
        refreshList();
    }

    private void bindViews() {
        editReminderTitle = findViewById(R.id.editReminderTitle);
        spinnerReminderType = findViewById(R.id.spinnerReminderType);
        spinnerRepeatType = findViewById(R.id.spinnerRepeatType);
        textReminderTime = findViewById(R.id.textReminderTime);
        switchReminderActive = findViewById(R.id.switchReminderActive);
        buttonSaveReminder = findViewById(R.id.buttonSaveReminder);
    }

    private void setupSpinners() {
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, TYPE_OPTIONS);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReminderType.setAdapter(typeAdapter);

        ArrayAdapter<String> repeatAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, REPEAT_LABELS);
        repeatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRepeatType.setAdapter(repeatAdapter);
    }

    private void setupRecycler() {
        RecyclerView recyclerView = findViewById(R.id.recyclerReminders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReminderAdapter(new ReminderAdapter.OnReminderActionListener() {
            @Override
            public void onEdit(Reminder reminder) {
                fillForm(reminder);
            }

            @Override
            public void onDelete(Reminder reminder) {
                scheduler.cancelReminder(ReminderActivity.this, reminder);
                reminderDao.delete(currentUserId, reminder.getId());
                ToastUtils.showShort(ReminderActivity.this, "Đã xóa nhắc nhở");
                if (editingReminder != null && editingReminder.getId() == reminder.getId()) {
                    clearForm();
                }
                refreshList();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void setupActions() {
        findViewById(R.id.buttonPickTime).setOnClickListener(v -> openTimePicker());
        buttonSaveReminder.setOnClickListener(v -> saveReminder());
        findViewById(R.id.buttonClearReminder).setOnClickListener(v -> clearForm());
    }

    private void openTimePicker() {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    textReminderTime.setText("Giờ nhắc: " + selectedTime);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private void saveReminder() {
        String type = spinnerReminderType.getSelectedItem().toString();
        String title = editReminderTitle.getText().toString().trim();
        if (title.isEmpty()) {
            title = "Nhắc nhở: " + type;
        }
        if (selectedTime.isEmpty()) {
            ToastUtils.showShort(this, "Vui lòng chọn giờ nhắc");
            return;
        }

        if (editingReminder != null) {
            scheduler.cancelReminder(this, editingReminder);
        }

        Reminder reminder = editingReminder == null ? new Reminder() : editingReminder;
        reminder.setTitle(title);
        reminder.setType(type);
        reminder.setTime(selectedTime);
        reminder.setRepeatType(spinnerRepeatType.getSelectedItemPosition() == 1
                ? Constants.REPEAT_DAILY
                : Constants.REPEAT_ONE_TIME);
        reminder.setActive(switchReminderActive.isChecked());
        reminder.setUserId(currentUserId);

        if (editingReminder == null) {
            long id = reminderDao.insert(reminder);
            reminder.setId(id);
        } else {
            reminderDao.update(reminder);
        }

        if (reminder.isActive()) {
            scheduler.scheduleReminder(this, reminder);
        } else {
            scheduler.cancelReminder(this, reminder);
        }

        ToastUtils.showShort(this, "Đã lưu nhắc nhở");
        clearForm();
        refreshList();
    }

    private void fillForm(Reminder reminder) {
        editingReminder = reminder;
        editReminderTitle.setText(reminder.getTitle());
        spinnerReminderType.setSelection(indexOf(TYPE_OPTIONS, reminder.getType()));
        spinnerRepeatType.setSelection(Constants.REPEAT_DAILY.equals(reminder.getRepeatType()) ? 1 : 0);
        switchReminderActive.setChecked(reminder.isActive());
        selectedTime = reminder.getTime();
        textReminderTime.setText("Giờ nhắc: " + selectedTime);
        buttonSaveReminder.setText("Cập nhật nhắc nhở");
    }

    private void clearForm() {
        editingReminder = null;
        editReminderTitle.setText("");
        spinnerReminderType.setSelection(0);
        spinnerRepeatType.setSelection(0);
        switchReminderActive.setChecked(true);
        selectedTime = "";
        textReminderTime.setText("Giờ nhắc: --:--");
        buttonSaveReminder.setText("Lưu nhắc nhở");
    }

    private void refreshList() {
        adapter.setReminders(reminderDao.getAll(currentUserId));
    }

    private int indexOf(String[] values, String selected) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(selected)) {
                return i;
            }
        }
        return 0;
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
            ToastUtils.showLong(this, "Bạn cần cấp quyền thông báo để nhận nhắc nhở");
        }
    }
}
