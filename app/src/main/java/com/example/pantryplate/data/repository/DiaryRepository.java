package com.example.pantryplate.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.example.pantryplate.data.AppDatabase;
import com.example.pantryplate.data.dao.FoodLogDao;
import com.example.pantryplate.data.dao.RecipeDao;
import com.example.pantryplate.data.entity.DailyCalorieTotal;
import com.example.pantryplate.data.entity.FoodLogEntry;
import com.example.pantryplate.data.entity.RecipeWithIngredients;
import com.example.pantryplate.domain.CalorieCalculator;
import com.example.pantryplate.domain.MealType;
import com.example.pantryplate.domain.RecipeSummary;

import java.util.List;

public class DiaryRepository {

    public interface InsertCallback {
        void onInserted(FoodLogEntry entry);
    }

    private final FoodLogDao foodLogDao;
    private final RecipeDao recipeDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public DiaryRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.foodLogDao = db.foodLogDao();
        this.recipeDao = db.recipeDao();
    }

    public LiveData<List<FoodLogEntry>> getEntriesForDate(String date) {
        return foodLogDao.getEntriesForDate(date);
    }

    public LiveData<Double> getTotalKcalForDate(String date) {
        return foodLogDao.getTotalKcalForDate(date);
    }

    public LiveData<List<DailyCalorieTotal>> getDailyTotalsBetween(String startDate, String endDate) {
        return foodLogDao.getDailyTotalsBetween(startDate, endDate);
    }

    public void logRecipeMeal(long recipeId,
                              String date,
                              MealType mealType,
                              double servings,
                              InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            RecipeWithIngredients recipe = recipeDao.getRecipeByIdSync(recipeId);
            if (recipe == null || recipe.recipe == null) {
                return;
            }
            RecipeSummary summary = recipe.toDomain();
            double kcalPerServing = CalorieCalculator.recipeKcalPerServing(
                    summary.getIngredients(), Math.max(1, summary.getServings()));
            double kcalTotal = kcalPerServing * servings;

            FoodLogEntry entry = new FoodLogEntry(
                    date,
                    mealType.name(),
                    recipeId,
                    summary.getName(),
                    null,
                    servings,
                    kcalTotal,
                    System.currentTimeMillis()
            );
            long id = foodLogDao.insert(entry);
            entry.id = id;
            if (callback != null) {
                mainHandler.post(() -> callback.onInserted(entry));
            }
        });
    }

    public void logCustomFood(String date,
                              MealType mealType,
                              String customName,
                              double kcalTotal,
                              InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            FoodLogEntry entry = new FoodLogEntry(
                    date,
                    mealType.name(),
                    null,
                    customName,
                    customName,
                    1.0,
                    kcalTotal,
                    System.currentTimeMillis()
            );
            long id = foodLogDao.insert(entry);
            entry.id = id;
            if (callback != null) {
                mainHandler.post(() -> callback.onInserted(entry));
            }
        });
    }

    public void restoreEntry(FoodLogEntry entry) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            FoodLogEntry copy = new FoodLogEntry(
                    entry.date,
                    entry.mealType,
                    entry.recipeId,
                    entry.displayName,
                    entry.customName,
                    entry.servings,
                    entry.kcalTotal,
                    entry.createdAtMillis
            );
            foodLogDao.insert(copy);
        });
    }

    public void deleteEntry(long entryId) {
        AppDatabase.databaseWriteExecutor.execute(() -> foodLogDao.deleteById(entryId));
    }
}
