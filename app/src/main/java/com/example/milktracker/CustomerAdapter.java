package com.example.milktracker;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.ViewHolder> {

    Context context;
    ArrayList<CustomerModel> list;
    MilkDatabaseHelper db;

    public CustomerAdapter(Context context, ArrayList<CustomerModel> list, MilkDatabaseHelper db) {
        this.context = context;
        this.list = list;
        this.db = db;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_customer_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomerModel customer = list.get(position);

        holder.tvName.setText(customer.getName());
        holder.tvRate.setText("₹" + customer.getRate() + " / L");

        // 1. CLICK: Open Detail Interface (We will build this in Phase 2)
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CalendarActivity.class); // Using CalendarActivity as the Detail View
            intent.putExtra("CUSTOMER_ID", customer.getId());
            intent.putExtra("CUSTOMER_NAME", customer.getName());
            intent.putExtra("CUSTOMER_RATE", customer.getRate());
            context.startActivity(intent);
        });

        // 2. LONG PRESS: Show Rename/Delete Options
        holder.itemView.setOnLongClickListener(v -> {
            showOptionsDialog(customer, position);
            return true; // "true" means we consumed the click (don't trigger normal click)
        });
    }

    private void showOptionsDialog(CustomerModel customer, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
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

    private void showRenameDialog(CustomerModel customer, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Rename Customer");

        // Layout for inputs
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText inputName = new EditText(context);
        inputName.setText(customer.getName());
        layout.addView(inputName);

        final EditText inputRate = new EditText(context);
        inputRate.setText(String.valueOf(customer.getRate()));
        inputRate.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(inputRate);

        builder.setView(layout);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newName = inputName.getText().toString();
            int newRate = Integer.parseInt(inputRate.getText().toString());

            db.updateCustomer(customer.getId(), newName, newRate);
            list.set(position, new CustomerModel(customer.getId(), newName, newRate));
            notifyItemChanged(position);
            Toast.makeText(context, "Updated!", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteConfirm(CustomerModel customer, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Customer?")
                .setMessage("This will delete " + customer.getName() + " and ALL their records.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteCustomer(customer.getId());
                    list.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRate;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCustomerName);
            tvRate = itemView.findViewById(R.id.tvCustomerRate);
        }
    }
}