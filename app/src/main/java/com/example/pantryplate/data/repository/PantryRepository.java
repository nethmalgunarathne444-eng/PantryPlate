package com.example.pantryplate.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.pantryplate.data.AppDatabase;
import com.example.pantryplate.data.dao.IngredientDao;
import com.example.pantryplate.data.dao.PantryDao;
import com.example.pantryplate.data.entity.Ingredient;
import com.example.pantryplate.data.entity.PantryItem;

import java.util.List;

public class PantryRepository {

    private final IngredientDao ingredientDao;
    private final PantryDao pantryDao;

    public PantryRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.ingredientDao = db.ingredientDao();
        this.pantryDao = db.pantryDao();
    }

    public LiveData<List<Ingredient>> getAllIngredients() {
        return ingredientDao.getAllIngredients();
    }

    public LiveData<List<Long>> getPantryIngredientIds() {
        return pantryDao.getAllPantryIds();
    }

    public void setIngredientSelected(long ingredientId, boolean selected) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (selected) {
                pantryDao.insert(new PantryItem(ingredientId));
            } else {
                pantryDao.deleteById(ingredientId);
            }
        });
    }

    public void clearPantry() {
        AppDatabase.databaseWriteExecutor.execute(pantryDao::clearAll);
    }
}
