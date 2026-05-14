package com.suryashakti.solarmonitor.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface EnergyLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(EnergyLog log);

    @Delete
    void delete(EnergyLog log);

    @Query("SELECT * FROM energy_logs ORDER BY entry_date DESC, id DESC")
    List<EnergyLog> getAll();

    @Query("SELECT COUNT(*) FROM energy_logs")
    int getCount();

    @Query("DELETE FROM energy_logs WHERE id = :id")
    void deleteById(long id);
}
