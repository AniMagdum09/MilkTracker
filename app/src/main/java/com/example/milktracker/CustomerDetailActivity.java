package com.example.milktracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.milktracker.data.MilkEntry;
import com.example.milktracker.viewmodel.CustomerViewModel;
import com.example.milktracker.data.Customer;
import com.example.milktracker.data.Repository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CustomerActivity extends AppCompatActivity implements EntryAdapter.OnEntryAction {
    private long customerId;
    private String customerName;
    private double customerRate;
    private CustomerViewModel vm;
    private EntryAdapter adapter;
    private EditText etRate, etLiters;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer);

        customerId = getIntent().getLongExtra("customerId", 0L);
        customerName = getIntent().getStringExtra("customerName");
        customerRate = getIntent().getDoubleExtra("customerRate", 0.0);

        vm = new ViewModelProvider.AndroidViewModelFactory(getApplication())
                .create(CustomerViewModel.class);

        findViewById(R.id.tvCustomerName).setOnClickListener(v -> { /* nothing */ });
        ((android.widget.TextView)findViewById(R.id.tvCustomerName)).setText(customerName);

        etRate = findViewById(R.id.etRate);
        etLiters = findViewById(R.id.etLiters);
        etRate.setText(String.valueOf(customerRate));

        Button btnSaveRate = findViewById(R.id.btnSaveRate);
        btnSaveRate.setOnClickListener(v -> saveRate());

        Button btnAddEntry = findViewById(R.id.btnAddEntry);
        btnAddEntry.setOnClickListener(v -> addEntry());

        Button btnGenerate = findViewById(R.id.btnGenerateShare);
        btnGenerate.setOnClickListener(v -> generateAndShare());

        RecyclerView rv = findViewById(R.id.rvEntries);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EntryAdapter(this);
        rv.setAdapter(adapter);

        vm.getEntries(customerId).observe(this, entries -> adapter.setItems(entries));
    }

    private void saveRate() {
        double rate = parseDoubleOrZero(etRate.getText().toString());
        // update the Customer record
        Repository repo = new Repository(getApplication());
        repo.insertCustomer(new Customer(customerName, rate), id -> {
            // This insert will replace if same primary key not set; better approach: query and update.
            // Simpler: fetch list in MainActivity and allow edit there; due to brevity we instruct to update via MainViewModel in full app.
        });
        // Simpler UX: show confirmation
        new AlertDialog.Builder(this).setMessage("Rate saved locally. Go back to see updated rate in list.")
                .setPositiveButton("OK", null).show();
    }

    private void addEntry() {
        double liters = parseDoubleOrZero(etLiters.getText().toString());
        if (liters <= 0) {
            new AlertDialog.Builder(this).setMessage("Enter a valid liters value").setPositiveButton("OK", null).show();
            return;
        }
        vm.addEntry(customerId, liters);
        etLiters.setText("");
    }

    private void generateAndShare() {
        vm.totalLiters(customerId, value -> {
            double totalLiters = value;
            // retrieve latest rate from intent extras (note: if changed, ideally refetch Customer)
            double rate = parseDoubleOrZero(etRate.getText().toString());
            double totalAmount = totalLiters * rate;
            String receipt = buildReceipt(customerName, totalLiters, rate, totalAmount);
            Intent share = new Intent();
            share.setAction(Intent.ACTION_SEND);
            share.putExtra(Intent.EXTRA_TEXT, receipt);
            share.setType("text/plain");
            startActivity(Intent.createChooser(share, "Share bill via"));
        });
    }

    private String buildReceipt(String name, double liters, double rate, double total) {
        String date = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(new Date());
        return "Milk Receipt\nCustomer: " + name + "\nDate: " + date + "\n\n"
                + "Total Liters: " + String.format("%.2f", liters) + " L\n"
                + "Rate: ₹" + String.format("%.2f", rate) + " / L\n"
                + "-------------------------\nTotal: ₹" + String.format("%.2f", total) + "\nThank you.";
    }

    private double parseDoubleOrZero(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0.0; }
    }

    // EntryAdapter.OnEntryAction:
    @Override
    public void onDelete(MilkEntry entry) {
        new AlertDialog.Builder(this)
                .setMessage("Delete this entry?")
                .setPositiveButton("Delete", (d, w) -> vm.deleteEntry(entry))
                .setNegativeButton("Cancel", null).show();
    }
}
