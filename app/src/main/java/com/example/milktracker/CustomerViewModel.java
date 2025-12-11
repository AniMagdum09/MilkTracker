package com.example.milktracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.milktracker.data.MilkEntry;
import com.example.milktracker.data.Repository;

import java.util.List;

public class CustomerViewModel extends AndroidViewModel {
    private final Repository repo;

    public CustomerViewModel(@NonNull Application application) {
        super(application);
        repo = new Repository(application);
    }

    public LiveData<List<MilkEntry>> getEntries(long customerId) {
        return repo.getEntriesForCustomer(customerId);
    }

    public void addEntry(long customerId, double liters) {
        MilkEntry e = new MilkEntry(customerId, liters, System.currentTimeMillis());
        repo.insertEntry(e);
    }

    public void deleteEntry(MilkEntry e) {
        repo.deleteEntry(e);
    }

    public void totalLiters(long customerId, Repository.CallbackDouble cb) {
        repo.totalLiters(customerId, cb);
    }
}
