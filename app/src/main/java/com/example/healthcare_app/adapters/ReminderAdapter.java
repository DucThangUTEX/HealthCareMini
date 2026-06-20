package com.example.healthcare_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthcare_app.R;
import com.example.healthcare_app.models.Reminder;
import com.example.healthcare_app.utils.Constants;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {
    private final List<Reminder> reminders = new ArrayList<>();
    private final OnReminderActionListener listener;

    public ReminderAdapter(OnReminderActionListener listener) {
        this.listener = listener;
    }

    public void setReminders(List<Reminder> newReminders) {
        reminders.clear();
        if (newReminders != null) {
            reminders.addAll(newReminders);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new ReminderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        Reminder reminder = reminders.get(position);
        holder.textTitle.setText(reminder.getTitle());
        String repeatLabel = Constants.REPEAT_DAILY.equals(reminder.getRepeatType()) ? "Hằng ngày" : "Một lần";
        String activeLabel = reminder.isActive() ? "Đang bật" : "Đang tắt";
        holder.textInfo.setText(reminder.getType() + " | " + reminder.getTime() + " | " + repeatLabel + " | " + activeLabel);
        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(reminder);
            }
        });
        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(reminder);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reminders.size();
    }

    public interface OnReminderActionListener {
        void onEdit(Reminder reminder);

        void onDelete(Reminder reminder);
    }

    static class ReminderViewHolder extends RecyclerView.ViewHolder {
        final TextView textTitle;
        final TextView textInfo;
        final MaterialButton buttonEdit;
        final MaterialButton buttonDelete;

        ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textReminderItemTitle);
            textInfo = itemView.findViewById(R.id.textReminderItemInfo);
            buttonEdit = itemView.findViewById(R.id.buttonEditReminder);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteReminder);
        }
    }
}
