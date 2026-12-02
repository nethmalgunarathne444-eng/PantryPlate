package com.example.pantryplate.data.entity;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.pantryplate.domain.IngredientAmount;
import com.example.pantryplate.domain.RecipeSummary;

import java.util.ArrayList;
import java.util.List;

public class RecipeWithIngredients {
    @Embedded
    public Recipe recipe;

    @Relation(
            entity = RecipeIngredient.class,
            parentColumn = "id",
            entityColumn = "recipeId"
    )
    public List<RecipeIngredientAndIngredient> items;

    public RecipeSummary toDomain() {
        List<IngredientAmount> amounts = new ArrayList<>();
        if (items != null) {
            for (RecipeIngredientAndIngredient item : items) {
                if (item.recipeIngredient != null && item.ingredient != null) {
                    amounts.add(new IngredientAmount(
                            item.ingredient.id,
                            item.ingredient.name,
                            item.recipeIngredient.quantityGrams,
                            item.ingredient.kcalPer100g,
                            item.recipeIngredient.isOptional,
                            item.ingredient.isStaple
                    ));
                }
            }
        }
        return new RecipeSummary(
                recipe.id,
                recipe.name,
                recipe.description,
                recipe.steps,
                recipe.servings,
                recipe.prepMinutes,
                recipe.isFavourite,
                amounts
        );
    }
}
