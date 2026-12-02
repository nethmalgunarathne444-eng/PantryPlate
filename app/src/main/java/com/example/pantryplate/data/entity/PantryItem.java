package com.example.pantryplate.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "pantry_items",
        foreignKeys = @ForeignKey(
                entity = Ingredient.class,
                parentColumns = "id",
                childColumns = "ingredientId",
                onDelete = ForeignKey.CASCADE
        )
)
public class PantryItem {
    @PrimaryKey
    public long ingredientId;

    public PantryItem(long ingredientId) {
        this.ingredientId = ingredientId;
    }
}
