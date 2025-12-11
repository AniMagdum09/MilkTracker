package com.example.milktracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.milktracker.data.MilkEntry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EntryAdapter extends RecyclerView.Adapter<EntryAdapter.Holder> {
    private final List<MilkEntry> list = new ArrayList<>();
    private final OnEntryAction callback;

    public interface OnEntryAction { void onDelete(MilkEntry entry); }

    public EntryAdapter(OnEntryAction cb) { this.callback = cb; }

    public void setItems(List<MilkEntry> items) {
        list.clear();
        if (items != null) list.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.entry_item, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        MilkEntry e = list.get(position);
        holder.tvLiters.setText(String.format("%.2f L", e.liters));
        holder.tvTime.setText(new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(new Date(e.timestamp)));
        holder.btnDelete.setOnClickListener(v -> callback.onDelete(e));
    }

    @Override public int getItemCount() { return list.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvLiters, tvTime;
        ImageButton btnDelete;
        Holder(@NonNull View itemView) {
            super(itemView);
            tvLiters = itemView.findViewById(R.id.tvLiters);
            tvTime = itemView.findViewById(R.id.tvTime);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
