package com.example.milktracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private EditText etPrice;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        etPrice = findViewById(R.id.etPrice);
        btnSave = findViewById(R.id.btnSaveSettings);

        // 1. Load saved price (if exists) so user sees current setting
        SharedPreferences prefs = getSharedPreferences("MilkPrefs", MODE_PRIVATE);
        float savedPrice = prefs.getFloat("price_per_liter", 60.0f); // Default 60
        etPrice.setText(String.valueOf(savedPrice));

        // 2. Save new price
        btnSave.setOnClickListener(v -> {
            String priceStr = etPrice.getText().toString();
            if (!priceStr.isEmpty()) {
                float newPrice = Float.parseFloat(priceStr);

                SharedPreferences.Editor editor = prefs.edit();
                editor.putFloat("price_per_liter", newPrice);
                editor.apply(); // Saves in background

                Toast.makeText(this, "Price Updated!", Toast.LENGTH_SHORT).show();
                finish(); // Close settings screen
            }
        });
    }
}