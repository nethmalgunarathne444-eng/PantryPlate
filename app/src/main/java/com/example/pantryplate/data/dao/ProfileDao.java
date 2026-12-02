package com.example.pantryplate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.pantryplate.data.entity.UserProfile;

@Dao
public interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    LiveData<UserProfile> getProfile();

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    UserProfile getProfileSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(UserProfile profile);
}
