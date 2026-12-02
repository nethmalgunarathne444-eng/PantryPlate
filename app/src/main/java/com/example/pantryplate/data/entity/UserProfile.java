package com.example.pantryplate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_profile")
public class UserProfile {
    public static final int SINGLETON_ID = 1;

    @PrimaryKey
    public int id = SINGLETON_ID;

    @NonNull
    public String sex;

    public int age;

    public double heightCm;

    public double weightKg;

    @NonNull
    public String activityLevel;

    public UserProfile(@NonNull String sex,
                       int age,
                       double heightCm,
                       double weightKg,
                       @NonNull String activityLevel) {
        this.id = SINGLETON_ID;
        this.sex = sex;
        this.age = age;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.activityLevel = activityLevel;
    }
}
