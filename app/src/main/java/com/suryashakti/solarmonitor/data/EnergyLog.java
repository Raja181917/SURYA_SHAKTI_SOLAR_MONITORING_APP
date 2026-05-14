package com.suryashakti.solarmonitor.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "energy_logs")
public class EnergyLog {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "entry_date")
    public String date;

    public double generated;
    public double imported;
    public double exported;
    public String notes;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    /** Used by Room when reading from DB */
    public EnergyLog() {
    }

    /** Used when inserting new records from the UI (id=0 → auto-generated) */
    public EnergyLog(String date, double generated, double imported, double exported, String notes) {
        this.id = 0;
        this.date = date;
        this.generated = generated;
        this.imported = imported;
        this.exported = exported;
        this.notes = (notes == null || notes.trim().isEmpty()) ? "No notes" : notes.trim();
        this.createdAt = System.currentTimeMillis();
    }
}
