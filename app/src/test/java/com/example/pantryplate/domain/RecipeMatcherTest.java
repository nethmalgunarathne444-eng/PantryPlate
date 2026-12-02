package com.example.pantryplate.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RecipeMatcherTest {

    private final RecipeMatcher matcher = new RecipeMatcher();

    private IngredientAmount req(long id, String name) {
        return new IngredientAmount(id, name, 100, 100, false, false);
    }

    private IngredientAmount opt(long id, String name) {
        return new IngredientAmount(id, name, 5, 50, true, false);
    }

    private IngredientAmount staple(long id, String name) {
        return new IngredientAmount(id, name, 10, 0, false, true);
    }

    @Test
    public void match_fullPartialAndNone_ranksDescending() {
        RecipeSummary r1 = new RecipeSummary(1, "Omelette", "", "", 1, 10, false,
                Arrays.asList(req(1, "Egg"), req(2, "Tomato"), staple(10, "Salt"), opt(11, "Pepper")));
        RecipeSummary r2 = new RecipeSummary(2, "Fried Rice", "", "", 2, 20, false,
                Arrays.asList(req(1, "Egg"), req(3, "Rice"), req(4, "Carrot")));
        RecipeSummary r3 = new RecipeSummary(3, "Soup", "", "", 2, 30, false,
                Arrays.asList(req(4, "Carrot"), req(5, "Potato")));

        Set<Long> pantry = new HashSet<>(Arrays.asList(1L, 2L)); // Egg + Tomato
        List<RecipeMatch> results = matcher.match(Arrays.asList(r3, r2, r1), pantry, null);

        assertEquals(3, results.size());
        assertEquals("Omelette", results.get(0).getRecipe().getName());
        assertEquals(100, results.get(0).getMatchPercent());
        assertEquals(0, results.get(0).getMissingCount());

        assertEquals("Fried Rice", results.get(1).getRecipe().getName());
        assertEquals(33, results.get(1).getMatchPercent());
        assertEquals(Arrays.asList("Rice", "Carrot"), results.get(1).getMissingIngredients());

        assertEquals("Soup", results.get(2).getRecipe().getName());
        assertEquals(0, results.get(2).getMatchPercent());
        assertEquals(2, results.get(2).getMissingCount());
    }

    @Test
    public void match_ignoresStaplesAndOptionalIngredients() {
        RecipeSummary r = new RecipeSummary(1, "Simple Toast", "", "", 1, 5, false,
                Arrays.asList(req(1, "Bread"), staple(2, "Salt"), opt(3, "Garlic")));

        List<RecipeMatch> results = matcher.match(
                Collections.singletonList(r),
                Collections.singleton(1L),
                null);

        assertEquals(1, results.size());
        assertEquals(100, results.get(0).getMatchPercent());
        assertEquals(1, results.get(0).getRequiredCount());
        assertTrue(results.get(0).getMissingIngredients().isEmpty());
    }

    @Test
    public void match_tieBreakPrefersFewerMissingThenAlphabetical() {
        // Both have 50% score: A has 1 missing (1/2), B has 2 missing (2/4)
        RecipeSummary fewerMissing = new RecipeSummary(1, "Zucchini Dish", "", "", 1, 10, false,
                Arrays.asList(req(1, "Egg"), req(2, "Zucchini")));
        RecipeSummary moreMissing = new RecipeSummary(2, "Apple Dish", "", "", 1, 10, false,
                Arrays.asList(req(1, "Egg"), req(3, "Rice"), req(4, "Apple"), req(5, "Milk")));

        Set<Long> pantry = new HashSet<>(Arrays.asList(1L, 3L));
        List<RecipeMatch> results = matcher.match(Arrays.asList(moreMissing, fewerMissing), pantry, null);

        assertEquals("Zucchini Dish", results.get(0).getRecipe().getName());
        assertEquals("Apple Dish", results.get(1).getRecipe().getName());
    }

    @Test
    public void match_maxMissingFilterExcludesHighMissingRecipes() {
        RecipeSummary r0 = new RecipeSummary(1, "Ready", "", "", 1, 5, false,
                Collections.singletonList(req(1, "Egg")));
        RecipeSummary r1 = new RecipeSummary(2, "One Missing", "", "", 1, 5, false,
                Arrays.asList(req(1, "Egg"), req(2, "Onion")));
        RecipeSummary r2 = new RecipeSummary(3, "Two Missing", "", "", 1, 5, false,
                Arrays.asList(req(1, "Egg"), req(2, "Onion"), req(3, "Tomato")));

        List<RecipeMatch> results = matcher.match(
                Arrays.asList(r0, r1, r2),
                Collections.singleton(1L),
                1);

        assertEquals(2, results.size());
        assertEquals("Ready", results.get(0).getRecipe().getName());
        assertEquals("One Missing", results.get(1).getRecipe().getName());
    }
}
