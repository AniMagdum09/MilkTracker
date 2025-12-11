package com.example.milktracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.milktracker.data.Customer;
import com.example.milktracker.data.Repository;

import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private final Repository repo;
    private final LiveData<List<Customer>> customers;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repo = new Repository(application);
        customers = repo.getAllCustomers();
    }

    public LiveData<List<Customer>> getCustomers() { return customers; }

    public void addCustomer(String name, double price) {
        repo.insertCustomer(new Customer(name, price), id -> { });
    }

    public void updateCustomer(Customer c) { repo.updateCustomer(c); }
    public void deleteCustomer(Customer c) { repo.deleteCustomer(c); }
    public Repository getRepository() { return repo; }
}
