package com.example.milktracker.data;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import java.util.List;

@Dao
public interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    LiveData<List<Customer>> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Customer customer);

    @Update
    void update(Customer customer);

    @Delete
    void delete(Customer customer);
}
