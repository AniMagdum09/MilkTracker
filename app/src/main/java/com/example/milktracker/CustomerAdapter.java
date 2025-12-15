package com.example.milktracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CustomerAdapter
        extends RecyclerView.Adapter<CustomerAdapter.ViewHolder> {

    // ===== Fields =====
    private Activity activity;
    private ArrayList<CustomerModel> list;
    private MilkDatabaseHelper db;

    // ===== Constructor =====
    public CustomerAdapter(Activity activity,
                           ArrayList<CustomerModel> list,
                           MilkDatabaseHelper db) {
        this.activity = activity;
        this.list = list;
        this.db = db;
    }

    // ===== Create ViewHolder =====
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer_card, parent, false);
        return new ViewHolder(view);
    }

    // ===== Bind Data =====
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomerModel customer = list.get(position);

        holder.tvName.setText(customer.getName());
        holder.tvRate.setText("₹ " + customer.getRate() + " / L");

        // CLICK → Open CalendarActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(activity, CalendarActivity.class);
            intent.putExtra("CUSTOMER_ID", customer.getId());
            intent.putExtra("CUSTOMER_NAME", customer.getName());
            intent.putExtra("CUSTOMER_RATE", customer.getRate());
            activity.startActivity(intent);
        });

        // LONG CLICK → Rename / Delete
        holder.itemView.setOnLongClickListener(v -> {
            showOptionsDialog(customer, position);
            return true;
        });
    }

    // ===== Options Dialog =====
    private void showOptionsDialog(CustomerModel customer, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Options for " + customer.getName());

        String[] options = {"Rename", "Delete"};
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                showRenameDialog(customer, position);
            } else {
                showDeleteConfirm(customer, position);
            }
        });

        builder.show();
    }

    // ===== Rename Dialog =====
    private void showRenameDialog(CustomerModel customer, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Rename Customer");

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText etName = new EditText(activity);
        etName.setText(customer.getName());
        layout.addView(etName);

        EditText etRate = new EditText(activity);
        etRate.setText(String.valueOf(customer.getRate()));
        etRate.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etRate);

        builder.setView(layout);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            String rateStr = etRate.getText().toString().trim();

            if (newName.isEmpty() || rateStr.isEmpty()) {
                Toast.makeText(activity, "Invalid input", Toast.LENGTH_SHORT).show();
                return;
            }

            int newRate = Integer.parseInt(rateStr);

            db.updateCustomer(customer.getId(), newName, newRate);
            list.set(position,
                    new CustomerModel(customer.getId(), newName, newRate));
            notifyItemChanged(position);

            Toast.makeText(activity, "Customer updated", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    // ===== Delete Confirmation =====
    private void showDeleteConfirm(CustomerModel customer, int position) {
        new AlertDialog.Builder(activity)
                .setTitle("Delete Customer?")
                .setMessage("This will delete " + customer.getName() + " and all records.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteCustomer(customer.getId());
                    list.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(activity, "Customer deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ===== Item Count =====
    @Override
    public int getItemCount() {
        return list.size();
    }

    // ===== ViewHolder =====
    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvRate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCustomerName);
            tvRate = itemView.findViewById(R.id.tvCustomerRate);
        }
    }
}
