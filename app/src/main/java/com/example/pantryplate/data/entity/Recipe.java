package com.example.pantryplate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recipes")
public class Recipe {
    @PrimaryKey
    public long id;

    @NonNull
    public String name;

    @NonNull
    public String description;

    @NonNull
    public String steps;

    public int servings;

    public int prepMinutes;

    public boolean isFavourite;

    public Recipe(long id,
                  @NonNull String name,
                  @NonNull String description,
                  @NonNull String steps,
                  int servings,
                  int prepMinutes,
                  boolean isFavourite) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.steps = steps;
        this.servings = servings;
        this.prepMinutes = prepMinutes;
        this.isFavourite = isFavourite;
    }
}
