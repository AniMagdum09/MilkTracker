package com.example.milktracker;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI Components
    private TextView tvDate, tvGreeting, tvQuantity, tvTotalLiters, tvTotalBill;
    private Button btnYes, btnNo;
    private ImageButton btnPlus, btnMinus;
    private LinearLayout layoutQuantity;

    // Logic Variables
    private double currentQuantity = 1.0;
    private String todayDateString;
    private MilkDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Initialize Database
        dbHelper = new MilkDatabaseHelper(this);

        // 2. Initialize Views and Date
        initViews();
        setupHeader();
        createNotificationChannel(); // Setup Notifications

        // 3. LOAD DATA
        loadTodayData();
        updateSummary();

        // --- BUTTON LISTENERS ---
        btnNo.setOnClickListener(v -> {
            layoutQuantity.setVisibility(View.GONE);
            updateUISelection(false);
            saveDataToDB("Absent", 0.0);
        });

        btnYes.setOnClickListener(v -> {
            layoutQuantity.setVisibility(View.VISIBLE);
            updateUISelection(true);
            saveDataToDB("Received", currentQuantity);
        });

        btnPlus.setOnClickListener(v -> {
            currentQuantity += 0.5;
            tvQuantity.setText(currentQuantity + " L");
            saveDataToDB("Received", currentQuantity);
        });

        btnMinus.setOnClickListener(v -> {
            if (currentQuantity > 0.5) {
                currentQuantity -= 0.5;
                tvQuantity.setText(currentQuantity + " L");
                saveDataToDB("Received", currentQuantity);
            } else {
                Toast.makeText(this, "Minimum is 0.5L", Toast.LENGTH_SHORT).show();
            }
        });

        // OPTIONAL: Add a temporary button to open Settings or Calendar
        // You can add an icon in your XML header later
        tvGreeting.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });

        tvTotalLiters.setOnClickListener(v -> {
            startActivity(new Intent(this, CalendarActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSummary(); // Refresh bill if price changed in settings
    }

    // --- HELPER METHODS ---

    private void saveDataToDB(String status, double qty) {
        boolean isInserted = dbHelper.addDailyRecord(todayDateString, status, qty);
        if (isInserted) updateSummary();
    }

    private void loadTodayData() {
        double savedQty = dbHelper.getQuantityForDate(todayDateString);
        if (savedQty > 0) {
            currentQuantity = savedQty;
            tvQuantity.setText(currentQuantity + " L");
            layoutQuantity.setVisibility(View.VISIBLE);
            updateUISelection(true);
        } else {
            layoutQuantity.setVisibility(View.GONE);
        }
    }

    private void updateSummary() {
        double totalLiters = dbHelper.getTotalLiters();
        double currentPrice = getPricePerLiter();
        double totalBill = totalLiters * currentPrice;

        tvTotalLiters.setText(totalLiters + " L");
        tvTotalBill.setText("₹ " + String.format(Locale.getDefault(), "%.0f", totalBill));
    }

    private double getPricePerLiter() {
        SharedPreferences prefs = getSharedPreferences("MilkPrefs", MODE_PRIVATE);
        return prefs.getFloat("price_per_liter", 60.0f);
    }

    private void initViews() {
        tvDate = findViewById(R.id.tvDate);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvTotalLiters = findViewById(R.id.tvTotalLiters);
        tvTotalBill = findViewById(R.id.tvTotalBill);
        btnYes = findViewById(R.id.btnYes);
        btnNo = findViewById(R.id.btnNo);
        layoutQuantity = findViewById(R.id.layoutQuantity);
        btnPlus = findViewById(R.id.btnPlus);
        btnMinus = findViewById(R.id.btnMinus);
    }

    private void setupHeader() {
        String displayDate = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());
        tvDate.setText(displayDate);
        todayDateString = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private void updateUISelection(boolean isYesSelected) {
        if (isYesSelected) {
            btnYes.setAlpha(1.0f);
            btnNo.setAlpha(0.5f);
        } else {
            btnYes.setAlpha(0.5f);
            btnNo.setAlpha(1.0f);
        }
    }

    // --- NOTIFICATION LOGIC ---
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "DailyReminder";
            String description = "Reminds to log milk";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("milk_channel", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
            scheduleDailyNotification();
        }
    }

    private void scheduleDailyNotification() {
        Intent intent = new Intent(this, ReminderBroadcast.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 8);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        if (Calendar.getInstance().after(calendar)) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent);
    }
}