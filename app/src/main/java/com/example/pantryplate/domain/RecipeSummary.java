package com.example.pantryplate.domain;

import java.util.Collections;
import java.util.List;

/**
 * Pure domain representation of a recipe and its ingredient list.
 */
public class RecipeSummary {
    private final long id;
    private final String name;
    private final String description;
    private final String steps;
    private final int servings;
    private final int prepMinutes;
    private final boolean favourite;
    private final List<IngredientAmount> ingredients;

    public RecipeSummary(long id,
                         String name,
                         String description,
                         String steps,
                         int servings,
                         int prepMinutes,
                         boolean favourite,
                         List<IngredientAmount> ingredients) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.steps = steps;
        this.servings = servings;
        this.prepMinutes = prepMinutes;
        this.favourite = favourite;
        this.ingredients = ingredients == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(ingredients);
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSteps() {
        return steps;
    }

    public int getServings() {
        return servings;
    }

    public int getPrepMinutes() {
        return prepMinutes;
    }

    public boolean isFavourite() {
        return favourite;
    }

    public List<IngredientAmount> getIngredients() {
        return ingredients;
    }
}
