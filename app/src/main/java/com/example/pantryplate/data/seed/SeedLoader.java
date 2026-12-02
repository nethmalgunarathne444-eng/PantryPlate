package com.example.pantryplate.data.seed;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.pantryplate.data.AppDatabase;
import com.example.pantryplate.data.entity.Ingredient;
import com.example.pantryplate.data.entity.Recipe;
import com.example.pantryplate.data.entity.RecipeIngredient;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads seed ingredients and recipes from assets JSON into Room on first run
 * or when SEED_VERSION increases.
 */
public final class SeedLoader {

    private static final String TAG = "SeedLoader";
    private static final String PREFS_NAME = "pantryplate_prefs";
    private static final String KEY_SEED_VERSION = "seed_version";
    private static final int CURRENT_SEED_VERSION = 1;

    private SeedLoader() {
    }

    public static void ensureSeededAsync(Context context) {
        final Context appContext = context.getApplicationContext();
        AppDatabase.databaseWriteExecutor.execute(() -> ensureSeededSync(appContext));
    }

    public static void ensureSeededSync(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int installedVersion = prefs.getInt(KEY_SEED_VERSION, 0);
        boolean emptyDb = db.ingredientDao().countSync() == 0 || db.recipeDao().countSync() == 0;

        if (!emptyDb && installedVersion >= CURRENT_SEED_VERSION) {
            return;
        }

        try {
            Gson gson = new Gson();
            IngredientsFile ingredientsFile = readAsset(context, "ingredients.json", IngredientsFile.class, gson);
            RecipesFile recipesFile = readAsset(context, "recipes.json", RecipesFile.class, gson);

            if (ingredientsFile == null || ingredientsFile.ingredients == null
                    || recipesFile == null || recipesFile.recipes == null) {
                Log.e(TAG, "Seed files missing or malformed");
                return;
            }

            db.runInTransaction(() -> {
                Map<String, Long> existingKeyToId = new HashMap<>();
                for (Ingredient existing : db.ingredientDao().getAllIngredientsSync()) {
                    existingKeyToId.put(existing.key, existing.id);
                }

                List<Ingredient> toInsert = new ArrayList<>();
                for (IngredientSeed item : ingredientsFile.ingredients) {
                    Ingredient entity = new Ingredient(
                            item.key,
                            item.name,
                            item.category,
                            item.kcalPer100g,
                            item.staple
                    );
                    Long existingId = existingKeyToId.get(item.key);
                    if (existingId != null) {
                        entity.id = existingId;
                    }
                    toInsert.add(entity);
                }

                List<Long> insertedIds = db.ingredientDao().insertAll(toInsert);
                Map<String, Long> keyToId = new HashMap<>();
                for (int i = 0; i < toInsert.size(); i++) {
                    long id = toInsert.get(i).id > 0 ? toInsert.get(i).id : insertedIds.get(i);
                    keyToId.put(toInsert.get(i).key, id);
                }

                Set<Long> favouriteIds = new HashSet<>(db.recipeDao().getFavouriteIdsSync());
                List<Recipe> recipeEntities = new ArrayList<>();
                List<RecipeIngredient> joinEntities = new ArrayList<>();

                for (RecipeSeed r : recipesFile.recipes) {
                    String joinedSteps = r.steps == null ? "" : android.text.TextUtils.join("\n", r.steps);
                    boolean fav = favouriteIds.contains(r.id);
                    recipeEntities.add(new Recipe(
                            r.id,
                            r.name,
                            r.description == null ? "" : r.description,
                            joinedSteps,
                            Math.max(1, r.servings),
                            Math.max(1, r.prepMinutes),
                            fav
                    ));
                    if (r.ingredients != null) {
                        for (RecipeIngredientSeed ri : r.ingredients) {
                            Long ingredientId = keyToId.get(ri.ingredient);
                            if (ingredientId != null) {
                                joinEntities.add(new RecipeIngredient(
                                        r.id,
                                        ingredientId,
                                        ri.grams,
                                        ri.optional
                                ));
                            } else {
                                Log.w(TAG, "Unknown ingredient key: " + ri.ingredient);
                            }
                        }
                    }
                }

                db.recipeDao().insertRecipes(recipeEntities);
                db.recipeDao().insertRecipeIngredients(joinEntities);
            });

            prefs.edit().putInt(KEY_SEED_VERSION, CURRENT_SEED_VERSION).apply();
        } catch (IOException e) {
            Log.e(TAG, "Failed to load seed JSON", e);
        }
    }

    private static <T> T readAsset(Context context, String fileName, Class<T> clazz, Gson gson)
            throws IOException {
        try (InputStream is = context.getAssets().open(fileName);
             InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            return gson.fromJson(reader, clazz);
        }
    }

    private static class IngredientsFile {
        List<IngredientSeed> ingredients;
    }

    private static class IngredientSeed {
        String key;
        String name;
        String category;
        double kcalPer100g;
        boolean staple;
    }

    private static class RecipesFile {
        List<RecipeSeed> recipes;
    }

    private static class RecipeSeed {
        long id;
        String name;
        String description;
        int servings;
        int prepMinutes;
        List<RecipeIngredientSeed> ingredients;
        List<String> steps;
    }

    private static class RecipeIngredientSeed {
        String ingredient;
        double grams;
        boolean optional;
    }
}
