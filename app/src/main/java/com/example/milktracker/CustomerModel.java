package com.example.milktracker;

public class CustomerModel {
    int id;
    String name;
    int placeholderPrice; // To match the '0' you are passing
    int rate;

    // Updated Constructor to accept 4 arguments
    public CustomerModel(int id, String name, int placeholderPrice, int rate) {
        this.id = id;
        this.name = name;
        this.placeholderPrice = placeholderPrice;
        this.rate = rate;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getRate() { return rate; }
}