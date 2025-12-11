package com.example.milktracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.milktracker.data.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.Holder> {
    private final List<Customer> items = new ArrayList<>();
    private final OnCustomerAction callback;

    public interface OnCustomerAction {
        void onOpen(Customer customer);
        void onMore(View anchor, Customer customer);
    }

    public CustomerAdapter(OnCustomerAction cb) { this.callback = cb; }

    public void setItems(List<Customer> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_customer, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Customer c = items.get(position);
        holder.tvName.setText(c.name);
        holder.tvRate.setText("Rate: ₹" + String.format("%.2f", c.pricePerLiter) + " / L");
        holder.itemView.setOnClickListener(v -> callback.onOpen(c));
        holder.btnMore.setOnClickListener(v -> callback.onMore(v, c));
    }

    @Override public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvName, tvRate;
        ImageButton btnMore;
        Holder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRate = itemView.findViewById(R.id.tvRate);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}
