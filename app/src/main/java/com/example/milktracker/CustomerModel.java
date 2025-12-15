package com.example.milktracker;

public class CustomerModel {
    private int id;
    private String name;
    private int rate;

    public CustomerModel(int id, String name, int rate) {
        this.id = id;
        this.name = name;
        this.rate = rate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getRate() { return rate; }
}