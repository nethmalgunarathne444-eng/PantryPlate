package com.example.pantryplate.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.pantryplate.data.AppDatabase;
import com.example.pantryplate.data.dao.ProfileDao;
import com.example.pantryplate.data.entity.UserProfile;

public class ProfileRepository {

    private final ProfileDao profileDao;

    public ProfileRepository(Context context) {
        this.profileDao = AppDatabase.getInstance(context).profileDao();
    }

    public LiveData<UserProfile> getProfile() {
        return profileDao.getProfile();
    }

    public void saveProfile(UserProfile profile) {
        AppDatabase.databaseWriteExecutor.execute(() -> profileDao.upsert(profile));
    }
}
