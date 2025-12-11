package com.example.milktracker.data;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import java.util.List;

@Dao
public interface MilkEntryDao {
    @Query("SELECT * FROM milk_entries WHERE customerId = :customerId ORDER BY timestamp DESC")
    LiveData<List<MilkEntry>> entriesForCustomer(long customerId);

    @Insert
    long insert(MilkEntry entry);

    @Update
    void update(MilkEntry entry);

    @Delete
    void delete(MilkEntry entry);

    @Query("SELECT IFNULL(SUM(liters), 0) FROM milk_entries WHERE customerId = :customerId")
    double totalLiters(long customerId);
}
