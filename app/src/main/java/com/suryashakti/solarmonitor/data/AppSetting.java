package com.suryashakti.solarmonitor.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import androidx.annotation.NonNull;

@Entity(tableName = "app_settings")
public class AppSetting {

    @PrimaryKey
    @NonNull
    public String key;

    @NonNull
    public String value;

    public AppSetting(@NonNull String key, @NonNull String value) {
        this.key = key;
        this.value = value;
    }
}
