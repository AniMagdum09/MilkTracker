package com.example.milktracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class CustomerDetailActivity extends AppCompatActivity {

    int customerId;
    String customerName;
    DatabaseHelper db;

    TextView txtName, txtRate, txtBill;
    EditText inputMilk;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_detail);

        db = new DatabaseHelper(this);

        // Get data passed from the Main Activity
        customerId = getIntent().getIntExtra("ID", -1);
        customerName = getIntent().getStringExtra("NAME");

        // Link UI
        txtName = findViewById(R.id.detailName);
        txtRate = findViewById(R.id.detailRate);
        txtBill = findViewById(R.id.txtTotalBill);
        inputMilk = findViewById(R.id.inputMilkQuantity);
        btnSave = findViewById(R.id.btnSaveEntry);

        // Setup Screen
        txtName.setText(customerName);
        int currentRate = db.getRate(customerId);
        txtRate.setText("Current Rate: ₹" + currentRate + " / Liter");

        // Save Button Logic
        btnSave.setOnClickListener(v -> {
            String qtyStr = inputMilk.getText().toString();

            if(!qtyStr.isEmpty()){
                double qty = Double.parseDouble(qtyStr);
                double price = qty * currentRate;

                // Save to Internal Database
                db.addMilkEntry(customerId, qty, price);

                Toast.makeText(this, "Saved " + qty + " Liters!", Toast.LENGTH_SHORT).show();
                inputMilk.setText(""); // Clear input
            }
        });
    }
}