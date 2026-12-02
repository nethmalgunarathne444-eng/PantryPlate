package com.example.pantryplate.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Matches and ranks recipes against the user's selected pantry ingredients.
 * Staples and optional ingredients do not penalise the match score.
 */
public class RecipeMatcher {

    /**
     * Ranks recipes by match score descending, then missing count ascending, then name ascending.
     *
     * @param recipes    available recipes
     * @param pantryIds  ingredient IDs currently in the user's pantry
     * @param maxMissing optional upper bound on missing required ingredients (nullable)
     * @return sorted list of {@link RecipeMatch}
     */
    public List<RecipeMatch> match(List<RecipeSummary> recipes,
                                   Set<Long> pantryIds,
                                   Integer maxMissing) {
        if (recipes == null || recipes.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> safePantry = pantryIds == null ? Collections.emptySet() : pantryIds;
        List<RecipeMatch> results = new ArrayList<>();

        for (RecipeSummary recipe : recipes) {
            if (recipe == null) {
                continue;
            }
            int requiredCount = 0;
            int haveCount = 0;
            List<String> missingNames = new ArrayList<>();

            for (IngredientAmount item : recipe.getIngredients()) {
                if (item.isOptional() || item.isStaple()) {
                    continue;
                }
                requiredCount++;
                if (safePantry.contains(item.getIngredientId())) {
                    haveCount++;
                } else {
                    missingNames.add(item.getName());
                }
            }

            if (maxMissing != null && missingNames.size() > maxMissing) {
                continue;
            }

            double score = requiredCount == 0 ? 1.0 : (double) haveCount / requiredCount;
            int matchPercent = (int) Math.round(score * 100.0);
            double kcalPerServing = CalorieCalculator.recipeKcalPerServing(
                    recipe.getIngredients(), Math.max(1, recipe.getServings()));

            results.add(new RecipeMatch(
                    recipe,
                    score,
                    matchPercent,
                    haveCount,
                    requiredCount,
                    missingNames,
                    kcalPerServing
            ));
        }

        results.sort(Comparator
                .comparingDouble(RecipeMatch::getScore).reversed()
                .thenComparingInt(RecipeMatch::getMissingCount)
                .thenComparing(m -> m.getRecipe().getName(), String.CASE_INSENSITIVE_ORDER));

        return results;
    }
}
