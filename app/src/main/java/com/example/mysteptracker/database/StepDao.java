package com.example.mysteptracker.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface StepDao {
    @Insert
    void insert(StepData stepData);

    @Query("SELECT * FROM StepData")
    List<StepData> getAllSteps();
}
