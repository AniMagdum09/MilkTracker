package com.example.milktracker;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.time.YearMonth; // Requires API 26+ (Android 8.0)
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

public class CalendarActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvMonthTitle;
    private MilkDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        dbHelper = new MilkDatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewCalendar);
        tvMonthTitle = findViewById(R.id.tvMonthTitle);

        // Setup Grid: 7 Columns (Sun-Sat)
        recyclerView.setLayoutManager(new GridLayoutManager(this, 7));

        // Generate Calendar for Current Month
        // NOTE: For older Android versions, use `Calendar` class instead of `YearMonth`
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            YearMonth currentMonth = YearMonth.now();
            setupCalendar(currentMonth);
        }
    }

    private void setupCalendar(java.time.YearMonth yearMonth) {
        // 1. Set Title
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        tvMonthTitle.setText(yearMonth.format(formatter));

        // 2. Calculate Days
        ArrayList<String> daysOfMonth = new ArrayList<>();

        // Get first day of the week (1 = Mon, 7 = Sun) -> Convert to Sun=1 index
        int dayOfWeek = yearMonth.atDay(1).getDayOfWeek().getValue();
        // Adjust for Sunday start (Java Time starts Mon, Android Calendar usually Sun)
        // If Mon(1), we need 1 blank space (Sun). If Sun(7), we need 0.
        int blankSpaces = (dayOfWeek == 7) ? 0 : dayOfWeek;

        // Add Blank Spaces
        for (int i = 0; i < blankSpaces; i++) {
            daysOfMonth.add("");
        }

        // Add Actual Days
        int daysInMonthCount = yearMonth.lengthOfMonth();
        for (int i = 1; i <= daysInMonthCount; i++) {
            daysOfMonth.add(String.valueOf(i));
        }

        // 3. Fetch Data from DB
        // Format "2025-12"
        String queryDate = yearMonth.toString();
        HashMap<String, MilkDatabaseHelper.DailyRecord> records = dbHelper.getMonthRecords(queryDate);

        // 4. Set Adapter
        CalendarAdapter adapter = new CalendarAdapter(daysOfMonth, records, queryDate);
        recyclerView.setAdapter(adapter);
    }
}