package com.example.milktracker;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    MilkDatabaseHelper db;
    RecyclerView recyclerView;
    CustomerAdapter adapter;
    ArrayList<CustomerModel> customerList;
    TextView tvGreeting;
    FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new MilkDatabaseHelper(this);

        // 1. Setup UI Views
        tvGreeting = findViewById(R.id.tvGreeting);
        recyclerView = findViewById(R.id.rvCustomers);
        fabAdd = findViewById(R.id.fabAddCustomer);

        // 2. Set Dynamic Greeting
        setDynamicGreeting();

        // 3. Setup Recycler View
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadCustomers();

        // 4. Add Customer Button Logic
        fabAdd.setOnClickListener(v -> showAddCustomerDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers(); // Refresh list when coming back
    }

    private void setDynamicGreeting() {
        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);

        if (timeOfDay >= 0 && timeOfDay < 12) {
            tvGreeting.setText("Good Morning!");
        } else if (timeOfDay >= 12 && timeOfDay < 16) {
            tvGreeting.setText("Good Afternoon!");
        } else if (timeOfDay >= 16 && timeOfDay < 21) {
            tvGreeting.setText("Good Evening!");
        } else {
            tvGreeting.setText("Good Night!");
        }
    }

    private void loadCustomers() {
        customerList = db.getAllCustomers();
        adapter = new CustomerAdapter(this, customerList, db);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void showAddCustomerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.layout_add_customer, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        EditText etName = view.findViewById(R.id.etName);
        EditText etRate = view.findViewById(R.id.etRate);
        View btnAdd = view.findViewById(R.id.btnAddCustomer);

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String rateStr = etRate.getText().toString();

            if (!name.isEmpty() && !rateStr.isEmpty()) {
                db.addCustomer(name, Integer.parseInt(rateStr));
                loadCustomers(); // Refresh List
                dialog.dismiss();
                Toast.makeText(this, "Customer Added", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }
}