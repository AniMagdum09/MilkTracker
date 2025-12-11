package com.example.milktracker.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "milk_entries",
        foreignKeys = @ForeignKey(entity = Customer.class,
                parentColumns = "id",
                childColumns = "customerId",
                onDelete = ForeignKey.CASCADE))
public class MilkEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long customerId;
    public double liters;
    public long timestamp;

    public MilkEntry(long customerId, double liters, long timestamp) {
        this.customerId = customerId;
        this.liters = liters;
        this.timestamp = timestamp;
    }
}
