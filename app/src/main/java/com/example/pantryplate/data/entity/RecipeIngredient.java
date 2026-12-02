package com.example.pantryplate.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(
        tableName = "recipe_ingredients",
        primaryKeys = {"recipeId", "ingredientId"},
        foreignKeys = {
                @ForeignKey(
                        entity = Recipe.class,
                        parentColumns = "id",
                        childColumns = "recipeId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Ingredient.class,
                        parentColumns = "id",
                        childColumns = "ingredientId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("recipeId"),
                @Index("ingredientId")
        }
)
public class RecipeIngredient {
    public long recipeId;
    public long ingredientId;
    public double quantityGrams;
    public boolean isOptional;

    public RecipeIngredient(long recipeId,
                            long ingredientId,
                            double quantityGrams,
                            boolean isOptional) {
        this.recipeId = recipeId;
        this.ingredientId = ingredientId;
        this.quantityGrams = quantityGrams;
        this.isOptional = isOptional;
    }
}
