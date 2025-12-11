package com.example.milktracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "MilkTracker.db";
    private static final int DB_VERSION = 1;

    // Table Names
    private static final String TABLE_CUSTOMERS = "customers";
    private static final String TABLE_TRANSACTIONS = "transactions";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Customer Table (ID, Name, Rate)
        String createCustomerTable = "CREATE TABLE " + TABLE_CUSTOMERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, rate INTEGER)";
        db.execSQL(createCustomerTable);

        // Create Transaction Table (ID, CustomerID, Date, Liters, TotalPrice)
        String createTransTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER, date TEXT, liters REAL, price REAL)";
        db.execSQL(createTransTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CUSTOMERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    // --- METHODS FOR APP USAGE ---

    // 1. Add New Customer
    public void addCustomer(String name, int rate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("rate", rate);
        db.insert(TABLE_CUSTOMERS, null, values);
    }

    // Update this method to save Readable Date
    public void addMilkEntry(int customerId, double liters, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Get simple date format (YYYY-MM-DD)
        String currentDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());

        values.put("customer_id", customerId);
        values.put("date", currentDate);
        values.put("liters", liters);
        values.put("price", price);

        db.insert("transactions", null, values);
    }

    // NEW METHOD: Calculate Total Bill for a Customer
    public double getTotalBill(int customerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        double total = 0;

        // Sums up the 'price' column for this specific customer
        Cursor cursor = db.rawQuery("SELECT SUM(price) FROM transactions WHERE customer_id = ?", new String[]{String.valueOf(customerId)});

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // 3. Get All Customers (For Home Screen)
    public Cursor getAllCustomers() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_CUSTOMERS, null);
    }

    // 4. Get Rate for Specific Customer
    public int getRate(int customerId) {
        Cursor cursor = this.getReadableDatabase().rawQuery("SELECT rate FROM " + TABLE_CUSTOMERS + " WHERE id=" + customerId, null);
        if (cursor != null && cursor.moveToFirst()) {
            return cursor.getInt(0);
        }
        return 0;
    }
}