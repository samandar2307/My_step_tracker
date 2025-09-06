package com.example.mysteptracker.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {StepData.class}, version = 1)
public abstract class StepDatabase extends RoomDatabase {
    public abstract StepDao stepDao();

    private static volatile StepDatabase INSTANCE;

    public static StepDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (StepDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            StepDatabase.class, "step_database").build();
                }
            }
        }
        return INSTANCE;
    }
}
