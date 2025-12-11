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

        // Get Intent Data
        customerId = getIntent().getIntExtra("ID", -1);
        customerName = getIntent().getStringExtra("NAME");

        // Link UI
        txtName = findViewById(R.id.detailName);
        txtRate = findViewById(R.id.detailRate);
        txtBill = findViewById(R.id.txtTotalBill); // Make sure ID matches XML
        inputMilk = findViewById(R.id.inputMilkQuantity);
        btnSave = findViewById(R.id.btnSaveEntry);

        // Setup basic info
        txtName.setText(customerName);
        int currentRate = db.getRate(customerId);
        txtRate.setText("Current Rate: ₹" + currentRate + " / Liter");

        // 1. LOAD INITIAL BILL
        updateBillUI();

        // 2. SAVE BUTTON LOGIC
        btnSave.setOnClickListener(v -> {
            String qtyStr = inputMilk.getText().toString();

            if (!qtyStr.isEmpty()) {
                double qty = Double.parseDouble(qtyStr);
                double price = qty * currentRate;

                db.addMilkEntry(customerId, qty, price);

                Toast.makeText(this, "Added " + qty + " Liters", Toast.LENGTH_SHORT).show();
                inputMilk.setText("");

                // 3. Refresh Bill immediately after saving
                updateBillUI();
            }
        });
    }

    // Helper method to keep code clean
    private void updateBillUI() {
        double total = db.getTotalBill(customerId);
        txtBill.setText("Total Bill: ₹" + total);
    }
}