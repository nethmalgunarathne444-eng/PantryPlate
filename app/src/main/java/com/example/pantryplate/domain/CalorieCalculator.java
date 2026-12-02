package com.example.pantryplate.domain;

import java.util.List;

/**
 * Calorie calculations for BMR, daily maintenance target (Mifflin-St Jeor),
 * and recipe calories per serving. Kept free of Android dependencies for JUnit testing.
 */
public final class CalorieCalculator {

    private CalorieCalculator() {
    }

    /**
     * Calculates Basal Metabolic Rate using the Mifflin-St Jeor equation.
     */
    public static double bmr(Sex sex, double weightKg, double heightCm, int age) {
        if (sex == null) {
            throw new IllegalArgumentException("Sex must not be null");
        }
        if (weightKg <= 0 || heightCm <= 0 || age <= 0) {
            throw new IllegalArgumentException("Weight, height and age must be positive");
        }
        double base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age);
        return sex == Sex.MALE ? base + 5.0 : base - 161.0;
    }

    /**
     * Calculates estimated daily maintenance calories from BMR and activity level.
     */
    public static double dailyTarget(double bmr, ActivityLevel level) {
        if (bmr <= 0) {
            throw new IllegalArgumentException("BMR must be positive");
        }
        if (level == null) {
            throw new IllegalArgumentException("Activity level must not be null");
        }
        return bmr * level.getFactor();
    }

    /**
     * Convenience overload combining BMR and activity level calculation.
     */
    public static double dailyTarget(Sex sex,
                                     double weightKg,
                                     double heightCm,
                                     int age,
                                     ActivityLevel level) {
        return dailyTarget(bmr(sex, weightKg, heightCm, age), level);
    }

    /**
     * Computes total calories of a recipe by summing (grams / 100 * kcalPer100g).
     */
    public static double recipeTotalKcal(List<IngredientAmount> ingredients) {
        if (ingredients == null || ingredients.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (IngredientAmount item : ingredients) {
            if (item != null && item.getQuantityGrams() > 0 && item.getKcalPer100g() > 0) {
                total += (item.getQuantityGrams() / 100.0) * item.getKcalPer100g();
            }
        }
        return total;
    }

    /**
     * Computes calories per serving for a recipe.
     */
    public static double recipeKcalPerServing(List<IngredientAmount> ingredients, int servings) {
        if (servings <= 0) {
            throw new IllegalArgumentException("Servings must be greater than zero");
        }
        return recipeTotalKcal(ingredients) / servings;
    }
}
