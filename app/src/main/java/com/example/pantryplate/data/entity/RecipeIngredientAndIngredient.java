package com.example.pantryplate.data.entity;

import androidx.room.Embedded;
import androidx.room.Relation;

public class RecipeIngredientAndIngredient {
    @Embedded
    public RecipeIngredient recipeIngredient;

    @Relation(
            parentColumn = "ingredientId",
            entityColumn = "id"
    )
    public Ingredient ingredient;
}
