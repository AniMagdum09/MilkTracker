package com.example.milktracker;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MilkAdapter extends RecyclerView.Adapter<MilkAdapter.ViewHolder> {

    Context context;
    ArrayList<CustomerModel> list;

    // Constructor updated to accept Context AND List
    public MilkAdapter(Context context, ArrayList<CustomerModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Now we can use 'context' safely
        View view = LayoutInflater.from(context).inflate(R.layout.card_customer_design, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomerModel customer = list.get(position);

        holder.txtName.setText(customer.getName());
        holder.txtRate.setText("Rate: ₹" + customer.getRate());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CustomerDetailActivity.class);
            intent.putExtra("ID", customer.getId());
            intent.putExtra("NAME", customer.getName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtRate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // These IDs must match card_customer_design.xml
            txtName = itemView.findViewById(R.id.txtName);
            txtRate = itemView.findViewById(R.id.txtRate);
        }
    }
}