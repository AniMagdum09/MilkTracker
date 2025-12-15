package com.example.milktracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvMonthTitle, tvTotalLiters, tvTotalAmount;
    private View btnPrev, btnNext;
    private MilkDatabaseHelper dbHelper;
    private int customerId;
    private int customerRate;
    private Calendar currentCal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
//        customerId = getIntent().getIntExtra("CUSTOMER_ID", -1);
//        customerRate = getIntent().getIntExtra("CUSTOMER_RATE", 60);
//        String name = getIntent().getStringExtra("CUSTOMER_NAME");

        if (customerId == -1) {
            Toast.makeText(this, "Invalid customer", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        dbHelper = new MilkDatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewCalendar);
        tvMonthTitle = findViewById(R.id.tvMonthTitle);
        tvTotalLiters = findViewById(R.id.tvTotalLiters);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        btnPrev = findViewById(R.id.btnPrevMonth);
        btnNext = findViewById(R.id.btnNextMonth);

        customerId = getIntent().getIntExtra("CUSTOMER_ID", -1);
        String name = getIntent().getStringExtra("CUSTOMER_NAME");
        customerRate = getIntent().getIntExtra("CUSTOMER_RATE", 60);

//        if (name != null) getSupportActionBar().setTitle(name);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 7));

        currentCal = Calendar.getInstance();
        currentCal.set(Calendar.DAY_OF_MONTH, 1);
        setupCalendar();

        btnPrev.setOnClickListener(v -> {
            currentCal.add(Calendar.MONTH, -1);
            setupCalendar();
        });

        btnNext.setOnClickListener(v -> {
            currentCal.add(Calendar.MONTH, 1);
            setupCalendar();
        });
    }

    private void setupCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvMonthTitle.setText(sdf.format(currentCal.getTime()));

        ArrayList<String> daysOfMonth = new ArrayList<>();
        Calendar tempCal = (Calendar) currentCal.clone();
        tempCal.set(Calendar.DAY_OF_MONTH, 1);

        int dayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK);
        int blankSpaces = dayOfWeek - 1;

        for (int i = 0; i < blankSpaces; i++) daysOfMonth.add("");

        int maxDays = currentCal.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int i = 1; i <= maxDays; i++) daysOfMonth.add(String.valueOf(i));

        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        String queryDate = dbFormat.format(currentCal.getTime());

        HashMap<String, MilkDatabaseHelper.DailyRecord> records = dbHelper.getMonthRecords(customerId, queryDate);
        calculateBill(records);

        CalendarAdapter adapter = new CalendarAdapter(daysOfMonth, records, queryDate, (date, currentRecord) -> {
            showEntryDialog(date, currentRecord);
        });
        recyclerView.setAdapter(adapter);
    }

    private void calculateBill(HashMap<String, MilkDatabaseHelper.DailyRecord> records) {
        float totalLiters = 0;
        for (MilkDatabaseHelper.DailyRecord rec : records.values()) {
            if (!"Absent".equals(rec.status)) {
                totalLiters += rec.quantity;
            }
        }
        float totalCost = totalLiters * customerRate;
        tvTotalLiters.setText(String.format("%.1f L", totalLiters));
        tvTotalAmount.setText(String.format(Locale.getDefault(), "₹ %.2f", totalCost));

    }

    private void showEntryDialog(String date, MilkDatabaseHelper.DailyRecord record) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_daily_entry, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        TextView tvDate = view.findViewById(R.id.tvDialogDate);
        EditText etQty = view.findViewById(R.id.etDialogQty);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnAbsent = view.findViewById(R.id.btnMarkAbsent);
        Button btnDelete = view.findViewById(R.id.btnDeleteRecord);

        tvDate.setText(date);

        if (record != null) {
            etQty.setText(String.valueOf(record.quantity));
        }

        btnSave.setOnClickListener(v -> {
            String qtyStr = etQty.getText().toString();
            if (!qtyStr.isEmpty()) {
                dbHelper.saveDailyRecord(customerId, date, Float.parseFloat(qtyStr), "Delivered");
                setupCalendar();
                dialog.dismiss();
            }
        });

        btnAbsent.setOnClickListener(v -> {
            dbHelper.saveDailyRecord(customerId, date, 0, "Absent");
            setupCalendar();
            dialog.dismiss();
        });

        btnDelete.setOnClickListener(v -> {
            dbHelper.deleteDailyRecord(customerId, date);
            setupCalendar();
            dialog.dismiss();
            Toast.makeText(this, "Cleared", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }
}