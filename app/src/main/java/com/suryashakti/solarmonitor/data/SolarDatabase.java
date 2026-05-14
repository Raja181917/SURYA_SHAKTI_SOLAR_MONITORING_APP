package com.suryashakti.solarmonitor.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {EnergyLog.class, AppSetting.class},
        version = 1,
        exportSchema = false
)
public abstract class SolarDatabase extends RoomDatabase {

    public abstract EnergyLogDao logDao();
    public abstract AppSettingDao settingDao();

    private static volatile SolarDatabase INSTANCE;

    public static SolarDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (SolarDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    SolarDatabase.class,
                                    "surya_shakti.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /** Seeds default settings and sample logs — call once on first run from a background thread */
    public void seedIfFirstRun() {
        AppSettingDao dao = settingDao();
        if (dao.get("rate") == null) {
            dao.save(new AppSetting("rate", "8.0"));
            dao.save(new AppSetting("capacity", "5.0"));

            EnergyLogDao logDao = logDao();
            logDao.insert(new EnergyLog("2026-05-09", 18.6, 2.1, 8.3, "Clear sky"));
            logDao.insert(new EnergyLog("2026-05-08", 17.2, 2.9, 6.6, "Partly cloudy"));
            logDao.insert(new EnergyLog("2026-05-07", 19.4, 1.8, 9.1, "Very good sun"));
        }
    }
}
