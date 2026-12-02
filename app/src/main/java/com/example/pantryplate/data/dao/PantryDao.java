package com.example.pantryplate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.pantryplate.data.entity.PantryItem;

import java.util.List;

@Dao
public interface PantryDao {
    @Query("SELECT ingredientId FROM pantry_items")
    LiveData<List<Long>> getAllPantryIds();

    @Query("SELECT ingredientId FROM pantry_items")
    List<Long> getAllPantryIdsSync();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(PantryItem item);

    @Query("DELETE FROM pantry_items WHERE ingredientId = :ingredientId")
    void deleteById(long ingredientId);

    @Query("DELETE FROM pantry_items")
    void clearAll();
}
