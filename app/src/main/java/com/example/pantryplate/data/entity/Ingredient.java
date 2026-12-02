package com.example.pantryplate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "ingredients",
        indices = {@Index(value = "key", unique = true)}
)
public class Ingredient {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String key;

    @NonNull
    public String name;

    @NonNull
    public String category;

    public double kcalPer100g;

    public boolean isStaple;

    public Ingredient(@NonNull String key,
                      @NonNull String name,
                      @NonNull String category,
                      double kcalPer100g,
                      boolean isStaple) {
        this.key = key;
        this.name = name;
        this.category = category;
        this.kcalPer100g = kcalPer100g;
        this.isStaple = isStaple;
    }
}
