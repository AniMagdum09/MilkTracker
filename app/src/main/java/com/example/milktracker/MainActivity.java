package com.example.milktracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.milktracker.data.Customer;
import com.example.milktracker.viewmodel.MainViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements CustomerAdapter.OnCustomerAction {
    private MainViewModel vm;
    private CustomerAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vm = new MainViewModel(getApplication());

        RecyclerView rv = findViewById(R.id.rvCustomers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CustomerAdapter(this);
        rv.setAdapter(adapter);

        vm.getCustomers().observe(this, customers -> adapter.setItems(customers));

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> showAddCustomerDialog());
    }

    private void showAddCustomerDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_customer, null);
        final EditText etName = dialogView.findViewById(R.id.etName);
        final EditText etRate = dialogView.findViewById(R.id.etRate);

        new AlertDialog.Builder(this)
                .setTitle("Add customer")
                .setView(dialogView)
                .setPositiveButton("Add", (d, which) -> {
                    String name = etName.getText().toString().trim();
                    double price = parseDoubleOrZero(etRate.getText().toString());
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    vm.addCustomer(name, price);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double parseDoubleOrZero(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0.0; }
    }

    // CustomerAdapter.OnCustomerAction implementations:
    @Override
    public void onOpen(Customer customer) {
        Intent i = new Intent(this, CustomerActivity.class);
        i.putExtra("customerId", customer.id);
        i.putExtra("customerName", customer.name);
        i.putExtra("customerRate", customer.pricePerLiter);
        startActivity(i);
    }

    @Override
    public void onMore(View anchor, Customer customer) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add("Rename");
        popup.getMenu().add("Delete");
        popup.setOnMenuItemClickListener(item -> {
            if ("Rename".equals(item.getTitle())) {
                showRenameDialog(customer);
            } else if ("Delete".equals(item.getTitle())) {
                showDeleteConfirm(customer);
            }
            return true;
        });
        popup.show();
    }

    private void showRenameDialog(Customer customer) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_customer, null);
        EditText etName = v.findViewById(R.id.etName);
        EditText etRate = v.findViewById(R.id.etRate);
        etName.setText(customer.name);
        etRate.setText(String.valueOf(customer.pricePerLiter));

        new AlertDialog.Builder(this)
                .setTitle("Rename / Update Rate")
                .setView(v)
                .setPositiveButton("Save", (d, w) -> {
                    customer.name = etName.getText().toString().trim();
                    customer.pricePerLiter = parseDoubleOrZero(etRate.getText().toString());
                    vm.updateCustomer(customer);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteConfirm(Customer customer) {
        new AlertDialog.Builder(this)
                .setTitle("Delete customer")
                .setMessage("Delete " + customer.name + " and all their entries?")
                .setPositiveButton("Delete", (d, w) -> vm.deleteCustomer(customer))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
