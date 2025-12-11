package com.example.milktracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    MilkAdapter adapter;
    ArrayList<CustomerModel> customerList;
    DatabaseHelper db;
    FloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        fab = findViewById(R.id.fabAddCustomer);

        // Load Data from Database
        loadCustomers();

        // FAB Click -> Show Dialog to Create New Customer
        fab.setOnClickListener(v -> showAddCustomerDialog());
    }

    private void loadCustomers() {
        customerList = new ArrayList<>();
        Cursor cursor = db.getAllCustomers();

        if (cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                // Fetch ID, Name, Rate from DB
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                int rate = cursor.getInt(2);
                // Note: You need to update your CustomerModel to include 'id'
                customerList.add(new CustomerModel(id, name, 0, rate));
            }
        }

        adapter = new MilkAdapter(this, customerList);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void showAddCustomerDialog() {
        // Pop up a window to ask for Name and Rate
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_customer, null);
        builder.setView(view);

        EditText nameInput = view.findViewById(R.id.editName);
        EditText rateInput = view.findViewById(R.id.editRate);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = nameInput.getText().toString();
            int rate = Integer.parseInt(rateInput.getText().toString());

            db.addCustomer(name, rate); // Save to internal storage
            loadCustomers(); // Refresh list
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }
}