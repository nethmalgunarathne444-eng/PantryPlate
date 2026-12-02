package com.example.pantryplate.domain;

/**
 * Pure domain representation of an ingredient requirement inside a recipe.
 */
public class IngredientAmount {
    private final long ingredientId;
    private final String name;
    private final double quantityGrams;
    private final double kcalPer100g;
    private final boolean optional;
    private final boolean staple;

    public IngredientAmount(long ingredientId,
                            String name,
                            double quantityGrams,
                            double kcalPer100g,
                            boolean optional,
                            boolean staple) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.quantityGrams = quantityGrams;
        this.kcalPer100g = kcalPer100g;
        this.optional = optional;
        this.staple = staple;
    }

    public long getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public double getQuantityGrams() {
        return quantityGrams;
    }

    public double getKcalPer100g() {
        return kcalPer100g;
    }

    public boolean isOptional() {
        return optional;
    }

    public boolean isStaple() {
        return staple;
    }
}
