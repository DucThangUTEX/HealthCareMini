package com.example.healthcare_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthcare_app.R;
import com.example.healthcare_app.adapters.HealthRecordAdapter;
import com.example.healthcare_app.database.HealthRecordDao;
import com.example.healthcare_app.models.HealthRecord;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private HealthRecordDao recordDao;
    private HealthRecordAdapter adapter;
    private TextView textEmpty;
    private SessionManager sessionManager;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        recordDao = new HealthRecordDao(this);
        textEmpty = findViewById(R.id.textHistoryEmpty);
        RecyclerView recyclerView = findViewById(R.id.recyclerHealthRecords);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HealthRecordAdapter(record -> {
            Intent intent = new Intent(this, AddHealthRecordActivity.class);
            intent.putExtra("record_id", record.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager == null || !sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        List<HealthRecord> records = recordDao.getAllDesc(currentUserId);
        adapter.setRecords(records);
        textEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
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
