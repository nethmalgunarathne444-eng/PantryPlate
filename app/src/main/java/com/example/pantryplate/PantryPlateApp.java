package com.example.pantryplate;

import android.app.Application;

import com.example.pantryplate.data.seed.SeedLoader;

public class PantryPlateApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SeedLoader.ensureSeededAsync(this);
    }
}
