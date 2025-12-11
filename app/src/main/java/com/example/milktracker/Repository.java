package com.example.milktracker.data;

import android.content.Context;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Repository {
    private final CustomerDao customerDao;
    private final MilkEntryDao entryDao;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public Repository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        customerDao = db.customerDao();
        entryDao = db.milkEntryDao();
    }

    public LiveData<List<Customer>> getAllCustomers() {
        return customerDao.getAll();
    }

    public void insertCustomer(final Customer c, final CallbackLong cb) {
        executor.execute(() -> {
            long id = customerDao.insert(c);
            if (cb != null) cb.onResult(id);
        });
    }

    public void updateCustomer(final Customer c) {
        executor.execute(() -> customerDao.update(c));
    }

    public void deleteCustomer(final Customer c) {
        executor.execute(() -> customerDao.delete(c));
    }

    public LiveData<List<MilkEntry>> getEntriesForCustomer(long customerId) {
        return entryDao.entriesForCustomer(customerId);
    }

    public void insertEntry(final MilkEntry e) {
        executor.execute(() -> entryDao.insert(e));
    }

    public void deleteEntry(final MilkEntry e) {
        executor.execute(() -> entryDao.delete(e));
    }

    public void totalLiters(final long customerId, final CallbackDouble cb) {
        executor.execute(() -> {
            double v = entryDao.totalLiters(customerId);
            if (cb != null) cb.onResult(v);
        });
    }

    public interface CallbackLong { void onResult(long id); }
    public interface CallbackDouble { void onResult(double value); }
}
