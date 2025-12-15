package com.example.milktracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashMap;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {

    private final ArrayList<String> daysOfMonth;
    private final HashMap<String, MilkDatabaseHelper.DailyRecord> records;
    private final String currentYearMonth;
    private final OnDayClickListener listener; // Click Listener

    // Interface to send click back to Activity
    public interface OnDayClickListener {
        void onDayClick(String day, MilkDatabaseHelper.DailyRecord currentRecord);
    }

    public CalendarAdapter(ArrayList<String> days, HashMap<String, MilkDatabaseHelper.DailyRecord> records, String yyyyMM, OnDayClickListener listener) {
        this.daysOfMonth = days;
        this.records = records;
        this.currentYearMonth = yyyyMM;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calendar_day, parent, false);
        return new CalendarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        String dayText = daysOfMonth.get(position);
        holder.tvDayNumber.setText(dayText);

        if (dayText.isEmpty()) {
            holder.itemView.setVisibility(View.INVISIBLE); // Hide empty slots
            return;
        } else {
            holder.itemView.setVisibility(View.VISIBLE);
        }

        // Generate Key: "2025-12-05"
        String dayPadded = dayText.length() == 1 ? "0" + dayText : dayText;
        String fullDate = currentYearMonth + "-" + dayPadded;

        // Check Data
        MilkDatabaseHelper.DailyRecord record = records.get(fullDate);

        if (record != null) {
            holder.imgDot.setVisibility(View.VISIBLE);
            if ("Absent".equals(record.status)) {
                holder.imgDot.setColorFilter(Color.RED);
                holder.tvQty.setText("Ab");
                holder.tvQty.setTextColor(Color.RED);
            } else {
                holder.imgDot.setColorFilter(Color.parseColor("#2ECC71")); // Green
                holder.tvQty.setText(record.quantity + "");
                holder.tvQty.setTextColor(Color.DKGRAY);
            }
            holder.tvQty.setVisibility(View.VISIBLE);
        } else {
            holder.imgDot.setVisibility(View.INVISIBLE);
            holder.tvQty.setVisibility(View.GONE);
        }

        // Handle Click
        holder.itemView.setOnClickListener(v -> {
            listener.onDayClick(fullDate, record);
        });
    }

    @Override
    public int getItemCount() {
        return daysOfMonth.size();
    }

    static class CalendarViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayNumber, tvQty;
        ImageView imgDot;

        public CalendarViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            tvQty = itemView.findViewById(R.id.tvDayQty);
            imgDot = itemView.findViewById(R.id.imgStatusDot);
        }
    }
}