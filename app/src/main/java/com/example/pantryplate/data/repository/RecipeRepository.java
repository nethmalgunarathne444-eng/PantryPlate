package com.example.pantryplate.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.pantryplate.data.AppDatabase;
import com.example.pantryplate.data.dao.PantryDao;
import com.example.pantryplate.data.dao.RecipeDao;
import com.example.pantryplate.data.entity.RecipeWithIngredients;

import java.util.List;

public class RecipeRepository {

    private final RecipeDao recipeDao;
    private final PantryDao pantryDao;

    public RecipeRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.recipeDao = db.recipeDao();
        this.pantryDao = db.pantryDao();
    }

    public LiveData<List<RecipeWithIngredients>> getAllRecipesWithIngredients() {
        return recipeDao.getAllRecipesWithIngredients();
    }

    public LiveData<RecipeWithIngredients> getRecipeById(long recipeId) {
        return recipeDao.getRecipeById(recipeId);
    }

    public LiveData<List<Long>> getPantryIngredientIds() {
        return pantryDao.getAllPantryIds();
    }

    public void setFavourite(long recipeId, boolean isFavourite) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                recipeDao.updateFavourite(recipeId, isFavourite));
    }
}
