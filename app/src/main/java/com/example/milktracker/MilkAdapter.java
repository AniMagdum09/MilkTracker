package com.example.milktracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.PopupMenu; // Import added
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MilkAdapter extends RecyclerView.Adapter<MilkAdapter.ViewHolder> {

    Context context;
    ArrayList<CustomerModel> list;

    public MilkAdapter(Context context, ArrayList<CustomerModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // FIXED: Use the NEW Classy Layout
        View view = LayoutInflater.from(context).inflate(R.layout.item_customer_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomerModel customer = list.get(position); // Fixed variable name

        // Set Data
        holder.tvCustomerName.setText(customer.getName());
        holder.tvCustomerRate.setText("Rate: ₹" + customer.getRate() + " / liter");

        // LOGIC: Three Dot Menu Click
        holder.imgMoreOptions.setOnClickListener(v -> {
            // Create the PopupMenu
            PopupMenu popup = new PopupMenu(context, holder.imgMoreOptions);
            popup.inflate(R.menu.menu_customer_options);

            // Handle Clicks on Rename or Delete
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_rename) {
                    Toast.makeText(context, "Rename clicked for " + customer.getName(), Toast.LENGTH_SHORT).show();
                    // TODO: Connect Rename Logic later
                    return true;
                } else if (item.getItemId() == R.id.action_delete) {
                    Toast.makeText(context, "Delete clicked", Toast.LENGTH_SHORT).show();
                    // TODO: Connect Delete Logic later
                    return true;
                }
                return false;
            });

            // Show the menu
            popup.show();
        });

        // Optional: Click card to open details
        holder.itemView.setOnClickListener(v -> {
            // Logic to open CustomerDetailActivity
            // ((MainActivity)context).openCustomerDetails(customer.getId());
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        // FIXED: Updated IDs to match 'item_customer_card.xml'
        TextView tvCustomerName, tvCustomerRate;
        ImageView imgMoreOptions, imgProfile;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvCustomerRate = itemView.findViewById(R.id.tvCustomerRate);
            imgMoreOptions = itemView.findViewById(R.id.imgMoreOptions);
            imgProfile = itemView.findViewById(R.id.imgProfile);
        }
    }
}