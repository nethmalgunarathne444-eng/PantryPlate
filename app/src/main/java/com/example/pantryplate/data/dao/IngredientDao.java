package com.example.pantryplate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.pantryplate.data.entity.Ingredient;

import java.util.List;

@Dao
public interface IngredientDao {
    @Query("SELECT * FROM ingredients ORDER BY category ASC, name ASC")
    LiveData<List<Ingredient>> getAllIngredients();

    @Query("SELECT * FROM ingredients ORDER BY category ASC, name ASC")
    List<Ingredient> getAllIngredientsSync();

    @Query("SELECT COUNT(*) FROM ingredients")
    int countSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Ingredient ingredient);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<Ingredient> ingredients);
}
