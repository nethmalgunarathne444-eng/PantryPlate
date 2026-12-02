package com.example.pantryplate.ui.diary;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.pantryplate.data.entity.DailyCalorieTotal;
import com.example.pantryplate.data.entity.FoodLogEntry;
import com.example.pantryplate.data.entity.UserProfile;
import com.example.pantryplate.data.repository.DiaryRepository;
import com.example.pantryplate.data.repository.ProfileRepository;
import com.example.pantryplate.domain.MealType;
import com.example.pantryplate.util.DateUtils;

import java.util.List;

public class DiaryViewModel extends AndroidViewModel {

    private final DiaryRepository diaryRepository;
    private final ProfileRepository profileRepository;

    private final MutableLiveData<String> selectedDate = new MutableLiveData<>(DateUtils.todayIso());
    private final LiveData<List<FoodLogEntry>> entriesForDate;
    private final LiveData<Double> totalKcalForDate;
    private final LiveData<List<DailyCalorieTotal>> lastSevenDaysTotals;
    private final LiveData<UserProfile> userProfile;

    public DiaryViewModel(@NonNull Application application) {
        super(application);
        diaryRepository = new DiaryRepository(application);
        profileRepository = new ProfileRepository(application);

        entriesForDate = Transformations.switchMap(selectedDate, diaryRepository::getEntriesForDate);
        totalKcalForDate = Transformations.switchMap(selectedDate, diaryRepository::getTotalKcalForDate);

        String today = DateUtils.todayIso();
        String sevenDaysAgo = DateUtils.shiftDays(today, -6);
        lastSevenDaysTotals = diaryRepository.getDailyTotalsBetween(sevenDaysAgo, today);
        userProfile = profileRepository.getProfile();
    }

    public LiveData<String> getSelectedDate() {
        return selectedDate;
    }

    public String getSelectedDateValue() {
        String val = selectedDate.getValue();
        return val == null ? DateUtils.todayIso() : val;
    }

    public LiveData<List<FoodLogEntry>> getEntriesForDate() {
        return entriesForDate;
    }

    public LiveData<Double> getTotalKcalForDate() {
        return totalKcalForDate;
    }

    public LiveData<List<DailyCalorieTotal>> getLastSevenDaysTotals() {
        return lastSevenDaysTotals;
    }

    public LiveData<UserProfile> getUserProfile() {
        return userProfile;
    }

    public void setDate(String isoDate) {
        if (isoDate != null && !isoDate.isEmpty()) {
            selectedDate.setValue(isoDate);
        }
    }

    public void previousDay() {
        selectedDate.setValue(DateUtils.shiftDays(getSelectedDateValue(), -1));
    }

    public void nextDay() {
        selectedDate.setValue(DateUtils.shiftDays(getSelectedDateValue(), 1));
    }

    public void logRecipeMeal(long recipeId,
                              MealType mealType,
                              double servings,
                              DiaryRepository.InsertCallback callback) {
        diaryRepository.logRecipeMeal(recipeId, DateUtils.todayIso(), mealType, servings, callback);
    }

    public void logCustomFood(String name,
                              double kcalTotal,
                              MealType mealType,
                              DiaryRepository.InsertCallback callback) {
        diaryRepository.logCustomFood(getSelectedDateValue(), mealType, name, kcalTotal, callback);
    }

    public void deleteEntry(FoodLogEntry entry) {
        if (entry != null) {
            diaryRepository.deleteEntry(entry.id);
        }
    }

    public void restoreEntry(FoodLogEntry entry) {
        if (entry != null) {
            diaryRepository.restoreEntry(entry);
        }
    }
}
