package com.example.milktracker; // Don't forget this!

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddCustomerBottomSheet extends BottomSheetDialogFragment {

    DatabaseHelper db;

    // Interface to tell MainActivity "Hey, I added someone! Refresh the list!"
    public interface OnCustomerAddedListener {
        void onCustomerAdded();
    }

    public OnCustomerAddedListener listener;

    public void setListener(OnCustomerAddedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_add_customer, container, false);

        db = new DatabaseHelper(getContext());

        // Find Views (Matches layout_add_customer.xml)
        EditText etName = view.findViewById(R.id.etName);
        EditText etRate = view.findViewById(R.id.etRate);
        Button btnAdd = view.findViewById(R.id.btnAddCustomer);

        // Handle Click
        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String rateStr = etRate.getText().toString().trim();

            if (name.isEmpty() || rateStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all details", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Save to Database
            db.addCustomer(name, Integer.parseInt(rateStr));

            // 2. Notify MainActivity to refresh
            if (listener != null) {
                listener.onCustomerAdded();
            }

            Toast.makeText(getContext(), "Customer Added!", Toast.LENGTH_SHORT).show();
            dismiss(); // Close the sheet
        });

        return view;
    }

    @Override
    public int getTheme() {
        return com.google.android.material.R.style.Theme_Design_BottomSheetDialog;
    }
}