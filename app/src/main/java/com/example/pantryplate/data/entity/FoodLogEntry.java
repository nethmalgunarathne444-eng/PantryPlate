package com.example.pantryplate.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "food_log_entries",
        foreignKeys = @ForeignKey(
                entity = Recipe.class,
                parentColumns = "id",
                childColumns = "recipeId",
                onDelete = ForeignKey.SET_NULL
        ),
        indices = {
                @Index("date"),
                @Index("recipeId")
        }
)
public class FoodLogEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String date;

    @NonNull
    public String mealType;

    @Nullable
    public Long recipeId;

    @NonNull
    public String displayName;

    @Nullable
    public String customName;

    public double servings;

    public double kcalTotal;

    public long createdAtMillis;

    public FoodLogEntry(@NonNull String date,
                        @NonNull String mealType,
                        @Nullable Long recipeId,
                        @NonNull String displayName,
                        @Nullable String customName,
                        double servings,
                        double kcalTotal,
                        long createdAtMillis) {
        this.date = date;
        this.mealType = mealType;
        this.recipeId = recipeId;
        this.displayName = displayName;
        this.customName = customName;
        this.servings = servings;
        this.kcalTotal = kcalTotal;
        this.createdAtMillis = createdAtMillis;
    }
}
