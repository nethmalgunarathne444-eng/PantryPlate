package com.example.pantryplate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.pantryplate.data.entity.DailyCalorieTotal;
import com.example.pantryplate.data.entity.FoodLogEntry;

import java.util.List;

@Dao
public interface FoodLogDao {
    @Query("SELECT * FROM food_log_entries WHERE date = :date ORDER BY createdAtMillis ASC")
    LiveData<List<FoodLogEntry>> getEntriesForDate(String date);

    @Query("SELECT COALESCE(SUM(kcalTotal), 0.0) FROM food_log_entries WHERE date = :date")
    LiveData<Double> getTotalKcalForDate(String date);

    @Query("SELECT date, COALESCE(SUM(kcalTotal), 0.0) AS totalKcal FROM food_log_entries " +
           "WHERE date >= :startDate AND date <= :endDate GROUP BY date ORDER BY date ASC")
    LiveData<List<DailyCalorieTotal>> getDailyTotalsBetween(String startDate, String endDate);

    @Insert
    long insert(FoodLogEntry entry);

    @Query("DELETE FROM food_log_entries WHERE id = :entryId")
    void deleteById(long entryId);
}
