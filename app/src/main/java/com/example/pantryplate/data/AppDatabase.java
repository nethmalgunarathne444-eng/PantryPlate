package com.example.pantryplate.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.pantryplate.data.dao.FoodLogDao;
import com.example.pantryplate.data.dao.IngredientDao;
import com.example.pantryplate.data.dao.PantryDao;
import com.example.pantryplate.data.dao.ProfileDao;
import com.example.pantryplate.data.dao.RecipeDao;
import com.example.pantryplate.data.entity.FoodLogEntry;
import com.example.pantryplate.data.entity.Ingredient;
import com.example.pantryplate.data.entity.PantryItem;
import com.example.pantryplate.data.entity.Recipe;
import com.example.pantryplate.data.entity.RecipeIngredient;
import com.example.pantryplate.data.entity.UserProfile;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                Ingredient.class,
                Recipe.class,
                RecipeIngredient.class,
                PantryItem.class,
                FoodLogEntry.class,
                UserProfile.class
        },
        version = 1,
        exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract IngredientDao ingredientDao();
    public abstract PantryDao pantryDao();
    public abstract RecipeDao recipeDao();
    public abstract FoodLogDao foodLogDao();
    public abstract ProfileDao profileDao();

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "pantryplate.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
