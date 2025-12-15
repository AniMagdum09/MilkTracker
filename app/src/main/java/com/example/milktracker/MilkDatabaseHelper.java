package com.example.milktracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.HashMap;

public class MilkDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MilkBusiness.db";
    private static final int DATABASE_VERSION = 1;

    // Tables
    private static final String TABLE_CUSTOMERS = "customers";
    private static final String TABLE_RECORDS = "records";

    public MilkDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CUSTOMERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, rate INTEGER)");
        db.execSQL("CREATE TABLE " + TABLE_RECORDS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER, date TEXT, quantity REAL, status TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CUSTOMERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    // --- CUSTOMER METHODS ---
    public void addCustomer(String name, int rate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("rate", rate);
        db.insert(TABLE_CUSTOMERS, null, values);
    }

    public void updateCustomer(int id, String name, int rate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("rate", rate);
        db.update(TABLE_CUSTOMERS, values, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteCustomer(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CUSTOMERS, "id=?", new String[]{String.valueOf(id)});
        db.delete(TABLE_RECORDS, "customer_id=?", new String[]{String.valueOf(id)});
    }

    public ArrayList<CustomerModel> getAllCustomers() {
        ArrayList<CustomerModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CUSTOMERS, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new CustomerModel(cursor.getInt(0), cursor.getString(1), cursor.getInt(2)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // --- CALENDAR & RECORD METHODS ---

    // 1. SAVE OR UPDATE RECORD
    public void saveDailyRecord(int customerId, String date, float quantity, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("customer_id", customerId);
        values.put("date", date);
        values.put("quantity", quantity);
        values.put("status", status);

        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_RECORDS + " WHERE customer_id=? AND date=?", new String[]{String.valueOf(customerId), date});

        if (cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            db.update(TABLE_RECORDS, values, "id=?", new String[]{String.valueOf(id)});
        } else {
            db.insert(TABLE_RECORDS, null, values);
        }
        cursor.close();
    }

    // 2. DELETE RECORD
    public void deleteDailyRecord(int customerId, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_RECORDS, "customer_id=? AND date=?", new String[]{String.valueOf(customerId), date});
    }

    // 3. GET MONTHLY RECORDS
    public HashMap<String, DailyRecord> getMonthRecords(int customerId, String yearMonth) {
        HashMap<String, DailyRecord> records = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_RECORDS + " WHERE customer_id=? AND date LIKE ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(customerId), yearMonth + "%"});

        if (cursor.moveToFirst()) {
            do {
                String date = cursor.getString(2);
                float qty = cursor.getFloat(3);
                String status = cursor.getString(4);
                records.put(date, new DailyRecord(date, qty, status));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return records;
    }

    // 4. INNER CLASS FOR DATA (Fixed missing symbol error)
    public static class DailyRecord {
        public String date;
        public float quantity;
        public String status;

        public DailyRecord(String date, float quantity, String status) {
            this.date = date;
            this.quantity = quantity;
            this.status = status;
        }
    }
}