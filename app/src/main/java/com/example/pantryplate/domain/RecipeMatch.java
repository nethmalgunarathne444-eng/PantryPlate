package com.example.pantryplate.domain;

import java.util.Collections;
import java.util.List;

/**
 * Result of matching a single recipe against the user's selected pantry ingredients.
 */
public class RecipeMatch {
    private final RecipeSummary recipe;
    private final double score;
    private final int matchPercent;
    private final int haveCount;
    private final int requiredCount;
    private final List<String> missingIngredients;
    private final double kcalPerServing;

    public RecipeMatch(RecipeSummary recipe,
                       double score,
                       int matchPercent,
                       int haveCount,
                       int requiredCount,
                       List<String> missingIngredients,
                       double kcalPerServing) {
        this.recipe = recipe;
        this.score = score;
        this.matchPercent = matchPercent;
        this.haveCount = haveCount;
        this.requiredCount = requiredCount;
        this.missingIngredients = missingIngredients == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(missingIngredients);
        this.kcalPerServing = kcalPerServing;
    }

    public RecipeSummary getRecipe() {
        return recipe;
    }

    public double getScore() {
        return score;
    }

    public int getMatchPercent() {
        return matchPercent;
    }

    public int getHaveCount() {
        return haveCount;
    }

    public int getRequiredCount() {
        return requiredCount;
    }

    public List<String> getMissingIngredients() {
        return missingIngredients;
    }

    public int getMissingCount() {
        return missingIngredients.size();
    }

    public double getKcalPerServing() {
        return kcalPerServing;
    }
}
