package com.example.pantryplate.ui.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.pantryplate.data.entity.UserProfile;
import com.example.pantryplate.data.repository.ProfileRepository;
import com.example.pantryplate.domain.ActivityLevel;
import com.example.pantryplate.domain.Sex;

public class ProfileViewModel extends AndroidViewModel {

    private final ProfileRepository repository;
    private final LiveData<UserProfile> profile;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = new ProfileRepository(application);
        profile = repository.getProfile();
    }

    public LiveData<UserProfile> getProfile() {
        return profile;
    }

    public void saveProfile(Sex sex, int age, double heightCm, double weightKg, ActivityLevel level) {
        UserProfile entity = new UserProfile(
                sex.name(),
                age,
                heightCm,
                weightKg,
                level.name()
        );
        repository.saveProfile(entity);
    }
}
