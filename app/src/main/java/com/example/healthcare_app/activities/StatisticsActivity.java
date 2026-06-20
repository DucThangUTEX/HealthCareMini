package com.example.healthcare_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare_app.R;
import com.example.healthcare_app.database.HealthRecordDao;
import com.example.healthcare_app.database.UserProfileDao;
import com.example.healthcare_app.models.HealthRecord;
import com.example.healthcare_app.models.UserProfile;
import com.example.healthcare_app.utils.SessionManager;
import com.example.healthcare_app.utils.ToastUtils;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {
    private TextView textEmpty;
    private LineChart chartWeight;
    private BarChart chartCalories;
    private BarChart chartWater;
    private SessionManager sessionManager;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLoginWithInvalidSession();
            return;
        }
        currentUserId = sessionManager.getCurrentUserId();

        textEmpty = findViewById(R.id.textStatisticsEmpty);
        chartWeight = findViewById(R.id.chartWeight);
        chartCalories = findViewById(R.id.chartCalories);
        chartWater = findViewById(R.id.chartWater);
        loadCharts();
    }

    private void loadCharts() {
        List<HealthRecord> records = new HealthRecordDao(this).getAllAsc(currentUserId);
        if (records.isEmpty()) {
            textEmpty.setVisibility(View.VISIBLE);
            chartWeight.setVisibility(View.GONE);
            chartCalories.setVisibility(View.GONE);
            chartWater.setVisibility(View.GONE);
            return;
        }

        textEmpty.setVisibility(View.GONE);
        chartWeight.setVisibility(View.VISIBLE);
        chartCalories.setVisibility(View.VISIBLE);
        chartWater.setVisibility(View.VISIBLE);

        UserProfile profile = new UserProfileDao(this).getProfileByUserId(currentUserId);
        int targetCalories = profile == null ? 0 : profile.getTargetCalorie();
        int targetWater = profile == null ? 0 : profile.getTargetWaterMl();

        List<String> labels = buildLabels(records);
        renderWeightChart(records, labels);
        renderCaloriesChart(records, labels, targetCalories);
        renderWaterChart(records, labels, targetWater);
    }

    private List<String> buildLabels(List<HealthRecord> records) {
        List<String> labels = new ArrayList<>();
        for (HealthRecord record : records) {
            String date = record.getDate();
            labels.add(date != null && date.length() >= 10 ? date.substring(5) : date);
        }
        return labels;
    }

    private void renderWeightChart(List<HealthRecord> records, List<String> labels) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            entries.add(new Entry(i, (float) records.get(i).getWeight()));
        }
        LineDataSet dataSet = new LineDataSet(entries, "Cân nặng (kg)");
        dataSet.setColor(getColor(R.color.health_primary));
        dataSet.setCircleColor(getColor(R.color.health_primary_dark));
        dataSet.setLineWidth(2f);
        dataSet.setValueTextSize(10f);
        chartWeight.setData(new LineData(dataSet));
        configureLineChart(chartWeight, labels);
    }

    private void renderCaloriesChart(List<HealthRecord> records, List<String> labels, int targetCalories) {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            entries.add(new BarEntry(i, records.get(i).getTotalCalories()));
        }
        BarDataSet dataSet = new BarDataSet(entries, "Calo nạp vào");
        dataSet.setColor(getColor(R.color.health_primary));
        dataSet.setValueTextSize(10f);
        chartCalories.setData(new BarData(dataSet));
        configureBarChart(chartCalories, labels);
        chartCalories.getAxisLeft().removeAllLimitLines();
        if (targetCalories > 0) {
            LimitLine limitLine = new LimitLine(targetCalories, "Mục tiêu " + targetCalories + " kcal");
            limitLine.setTextSize(10f);
            chartCalories.getAxisLeft().addLimitLine(limitLine);
        }
        chartCalories.invalidate();
    }

    private void renderWaterChart(List<HealthRecord> records, List<String> labels, int targetWater) {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            entries.add(new BarEntry(i, records.get(i).getWaterMl()));
        }
        BarDataSet dataSet = new BarDataSet(entries, "Nước uống (ml)");
        dataSet.setColor(getColor(R.color.health_primary_dark));
        dataSet.setValueTextSize(10f);
        chartWater.setData(new BarData(dataSet));
        configureBarChart(chartWater, labels);
        chartWater.getAxisLeft().removeAllLimitLines();
        if (targetWater > 0) {
            LimitLine limitLine = new LimitLine(targetWater, "Mục tiêu " + targetWater + " ml");
            limitLine.setTextSize(10f);
            chartWater.getAxisLeft().addLimitLine(limitLine);
        }
        chartWater.invalidate();
    }

    private void configureLineChart(LineChart chart, List<String> labels) {
        chart.getDescription().setEnabled(false);
        chart.getAxisRight().setEnabled(false);
        configureXAxis(chart.getXAxis(), labels);
        chart.invalidate();
    }

    private void configureBarChart(BarChart chart, List<String> labels) {
        chart.getDescription().setEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(true);
        configureXAxis(chart.getXAxis(), labels);
        chart.invalidate();
    }

    private void configureXAxis(XAxis xAxis, List<String> labels) {
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setDrawGridLines(false);
        xAxis.setLabelRotationAngle(-35f);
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
