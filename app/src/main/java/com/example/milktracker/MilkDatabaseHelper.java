package com.example.milktracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MilkDatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "MilkTracker.db";
    private static final int DATABASE_VERSION = 1;

    // Table Info
    private static final String TABLE_NAME = "milk_records";
    private static final String COL_ID = "id";
    private static final String COL_DATE = "date";
    private static final String COL_STATUS = "status";
    private static final String COL_QUANTITY = "quantity";

    // Constructor
    public MilkDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // 1. Create the Table (Runs only once when app is installed)
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DATE + " TEXT UNIQUE, " +
                COL_STATUS + " TEXT, " +
                COL_QUANTITY + " REAL)";
        db.execSQL(createTable);
    }

    // 2. Upgrade the Table (Runs if you change DATABASE_VERSION)
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // --- METHOD: Insert or Update Daily Record ---
    // We use "replace" logic: If data for today exists, update it. If not, insert new.
    public boolean addDailyRecord(String date, String status, double quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_DATE, date);
        values.put(COL_STATUS, status);
        values.put(COL_QUANTITY, quantity);

        // insertWithOnConflict ensures we don't get duplicate rows for the same date
        long result = db.insertWithOnConflict(TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE);

        // If result is -1, insertion failed
        return result != -1;
    }

    // --- METHOD: Get Record for a Specific Date ---
    // Use this to check if we already logged milk for "today" when app opens
    public double getQuantityForDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        double quantity = 0.0; // Default if not found

        // Query: SELECT quantity FROM milk_records WHERE date = '2025-12-14'
        Cursor cursor = db.query(TABLE_NAME, new String[]{COL_QUANTITY},
                COL_DATE + "=?", new String[]{date}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            quantity = cursor.getDouble(0); // Get the first column result
            cursor.close();
        }
        return quantity;
    }

    // --- METHOD: Get Total Liters (For Summary Card) ---
    public double getTotalLiters() {
        SQLiteDatabase db = this.getReadableDatabase();
        double total = 0.0;

        // Query: SELECT SUM(quantity) FROM milk_records
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_QUANTITY + ") FROM " + TABLE_NAME, null);

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // Add inside MilkDatabaseHelper.java

    // Model class to hold query results (Paste this inside or outside the helper)
    public static class DailyRecord {
        public String date;
        public String status;
        public double quantity;

        public DailyRecord(String date, String status, double quantity) {
            this.date = date;
            this.status = status;
            this.quantity = quantity;
        }
    }

    // Method to get a Map of "Day -> Record" for efficient lookup
    public java.util.HashMap<String, DailyRecord> getMonthRecords(String yyyyMM) {
        java.util.HashMap<String, DailyRecord> map = new java.util.HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query: Select * where date starts with "2025-12"
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME +
                " WHERE " + COL_DATE + " LIKE ?", new String[]{yyyyMM + "%"});

        if (cursor.moveToFirst()) {
            do {
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS));
                double qty = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_QUANTITY));

                // Map Key: "2025-12-14", Value: Record Object
                map.put(date, new DailyRecord(date, status, qty));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return map;
    }
}