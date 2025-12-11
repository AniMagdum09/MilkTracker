package com.example.milktracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "customers")
public class Customer {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public double pricePerLiter;

    public Customer(String name, double pricePerLiter) {
        this.name = name;
        this.pricePerLiter = pricePerLiter;
    }
}
