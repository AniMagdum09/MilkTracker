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

    private final ArrayList<String> daysOfMonth; // List of day strings ("1", "2", "", etc.)
    private final HashMap<String, MilkDatabaseHelper.DailyRecord> records; // DB Data
    private final String currentYearMonth; // "2025-12"

    public CalendarAdapter(ArrayList<String> days, HashMap<String, MilkDatabaseHelper.DailyRecord> records, String yyyyMM) {
        this.daysOfMonth = days;
        this.records = records;
        this.currentYearMonth = yyyyMM;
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
            // Hide everything for empty padding days
            holder.imgDot.setVisibility(View.INVISIBLE);
            holder.tvQty.setVisibility(View.GONE);
            return;
        }

        // Construct full date Key: "2025-12-05" (Handle single digit days padding)
        String dayPadded = dayText.length() == 1 ? "0" + dayText : dayText;
        String fullDate = currentYearMonth + "-" + dayPadded;

        // Check if we have data for this day
        if (records.containsKey(fullDate)) {
            MilkDatabaseHelper.DailyRecord record = records.get(fullDate);
            holder.imgDot.setVisibility(View.VISIBLE);

            // LOGIC: Set Color based on data
            if ("Absent".equals(record.status)) {
                holder.imgDot.setColorFilter(Color.RED);
            } else {
                // Received
                holder.tvQty.setText(record.quantity + "");
                holder.tvQty.setVisibility(View.VISIBLE);

                // Green for standard (e.g. 1.0L), Yellow/Blue for changes if you want
                holder.imgDot.setColorFilter(Color.parseColor("#2ECC71")); // Green
            }
        } else {
            // No data yet (Future dates or forgotten dates)
            holder.imgDot.setVisibility(View.INVISIBLE);
        }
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