package com.example.pantryplate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.pantryplate.data.entity.Recipe;
import com.example.pantryplate.data.entity.RecipeIngredient;
import com.example.pantryplate.data.entity.RecipeWithIngredients;

import java.util.List;

@Dao
public interface RecipeDao {
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    LiveData<List<RecipeWithIngredients>> getAllRecipesWithIngredients();

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :recipeId LIMIT 1")
    LiveData<RecipeWithIngredients> getRecipeById(long recipeId);

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :recipeId LIMIT 1")
    RecipeWithIngredients getRecipeByIdSync(long recipeId);

    @Query("SELECT id FROM recipes WHERE isFavourite = 1")
    List<Long> getFavouriteIdsSync();

    @Query("SELECT COUNT(*) FROM recipes")
    int countSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRecipes(List<Recipe> recipes);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRecipeIngredients(List<RecipeIngredient> recipeIngredients);

    @Query("UPDATE recipes SET isFavourite = :isFavourite WHERE id = :recipeId")
    void updateFavourite(long recipeId, boolean isFavourite);
}
