package com.safewomen.app.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.safewomen.app.data.database.dao.EmergencyContactDao;
import com.safewomen.app.data.database.dao.SOSAlertDao;
import com.safewomen.app.data.database.dao.UserDao;
import com.safewomen.app.data.database.entity.EmergencyContact;
import com.safewomen.app.data.database.entity.SOSAlert;
import com.safewomen.app.data.database.entity.User;
import com.safewomen.app.data.database.entity.UserEmergencyContact;

@Database(
    entities = {
        User.class,
        EmergencyContact.class,
        UserEmergencyContact.class,
        SOSAlert.class
    },
    version = 1,
    exportSchema = false
)
public abstract class SafeWomenDatabase extends RoomDatabase {
    private static final String DATABASE_NAME = "safewomen_db";
    private static volatile SafeWomenDatabase instance;

    public abstract UserDao userDao();
    public abstract EmergencyContactDao emergencyContactDao();
    public abstract SOSAlertDao sosAlertDao();

    public static synchronized SafeWomenDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                context.getApplicationContext(),
                SafeWomenDatabase.class,
                DATABASE_NAME
            )
            .fallbackToDestructiveMigration()
            .build();
        }
        return instance;
    }
} 