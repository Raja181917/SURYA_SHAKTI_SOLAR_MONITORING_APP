package com.suryashakti.solarmonitor.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface AppSettingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void save(AppSetting setting);

    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    String get(String key);
}
