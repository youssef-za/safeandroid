package com.safewomen.app;

import android.app.Application;

import androidx.room.Room;

import com.safewomen.app.data.database.SafeWomenDatabase;

public class SafeWomenApp extends Application {
    private static SafeWomenDatabase database;

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Room database
        database = Room.databaseBuilder(
            getApplicationContext(),
            SafeWomenDatabase.class,
            "safewomen.db"
        ).build();
    }

    public static SafeWomenDatabase getDatabase() {
        return database;
    }
} 