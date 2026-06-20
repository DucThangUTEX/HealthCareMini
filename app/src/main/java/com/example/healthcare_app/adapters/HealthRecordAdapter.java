package com.example.healthcare_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthcare_app.R;
import com.example.healthcare_app.models.HealthRecord;
import com.example.healthcare_app.utils.BmiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HealthRecordAdapter extends RecyclerView.Adapter<HealthRecordAdapter.RecordViewHolder> {
    private final List<HealthRecord> records = new ArrayList<>();
    private final OnRecordClickListener listener;

    public HealthRecordAdapter(OnRecordClickListener listener) {
        this.listener = listener;
    }

    public void setRecords(List<HealthRecord> newRecords) {
        records.clear();
        if (newRecords != null) {
            records.addAll(newRecords);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_health_record, parent, false);
        return new RecordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        HealthRecord record = records.get(position);
        holder.textDate.setText(record.getDate());
        holder.textSummary.setText(String.format(
                Locale.getDefault(),
                "Cân nặng %.1f kg | BMI %s (%s) | Nước %dml | Calo %d | Ngủ %.1fh",
                record.getWeight(),
                BmiUtils.format(record.getBmi()),
                BmiUtils.classifyBmi(record.getBmi()),
                record.getWaterMl(),
                record.getTotalCalories(),
                record.getSleepHours()
        ));
        holder.textMeals.setText(record.getMealsText() == null || record.getMealsText().trim().isEmpty()
                ? "Bữa ăn: chưa nhập"
                : "Bữa ăn: " + record.getMealsText());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRecordClick(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    public interface OnRecordClickListener {
        void onRecordClick(HealthRecord record);
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        final TextView textDate;
        final TextView textSummary;
        final TextView textMeals;

        RecordViewHolder(@NonNull View itemView) {
            super(itemView);
            textDate = itemView.findViewById(R.id.textItemDate);
            textSummary = itemView.findViewById(R.id.textItemSummary);
            textMeals = itemView.findViewById(R.id.textItemMeals);
        }
    }
}
