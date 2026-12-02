package com.example.pantryplate.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class CalorieCalculatorTest {

    @Test
    public void bmr_male_matchesMifflinStJeor() {
        // 10*70 + 6.25*175 - 5*25 + 5 = 700 + 1093.75 - 125 + 5 = 1673.75
        double bmr = CalorieCalculator.bmr(Sex.MALE, 70.0, 175.0, 25);
        assertEquals(1673.75, bmr, 0.01);
    }

    @Test
    public void bmr_female_matchesMifflinStJeor() {
        // 10*60 + 6.25*165 - 5*30 - 161 = 600 + 1031.25 - 150 - 161 = 1320.25
        double bmr = CalorieCalculator.bmr(Sex.FEMALE, 60.0, 165.0, 30);
        assertEquals(1320.25, bmr, 0.01);
    }

    @Test
    public void dailyTarget_appliesAllActivityFactors() {
        double bmr = 1500.0;
        assertEquals(1800.0, CalorieCalculator.dailyTarget(bmr, ActivityLevel.SEDENTARY), 0.01);
        assertEquals(2062.5, CalorieCalculator.dailyTarget(bmr, ActivityLevel.LIGHTLY_ACTIVE), 0.01);
        assertEquals(2325.0, CalorieCalculator.dailyTarget(bmr, ActivityLevel.MODERATELY_ACTIVE), 0.01);
        assertEquals(2587.5, CalorieCalculator.dailyTarget(bmr, ActivityLevel.VERY_ACTIVE), 0.01);
        assertEquals(2850.0, CalorieCalculator.dailyTarget(bmr, ActivityLevel.EXTRA_ACTIVE), 0.01);
    }

    @Test(expected = IllegalArgumentException.class)
    public void bmr_invalidWeight_throws() {
        CalorieCalculator.bmr(Sex.MALE, 0, 175, 25);
    }

    @Test
    public void recipeKcalPerServing_computesSumDividedByServings() {
        IngredientAmount eggs = new IngredientAmount(1, "Egg", 150, 143, false, false); // 214.5
        IngredientAmount tomato = new IngredientAmount(2, "Tomato", 100, 18, false, false); // 18.0
        IngredientAmount oil = new IngredientAmount(3, "Oil", 10, 884, false, true); // 88.4
        // Total = 320.9, 2 servings = 160.45
        double perServing = CalorieCalculator.recipeKcalPerServing(
                Arrays.asList(eggs, tomato, oil), 2);
        assertEquals(160.45, perServing, 0.01);
    }

    @Test
    public void recipeTotalKcal_empty_returnsZero() {
        assertEquals(0.0, CalorieCalculator.recipeTotalKcal(Collections.emptyList()), 0.001);
    }
}
