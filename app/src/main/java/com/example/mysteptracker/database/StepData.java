package com.example.mysteptracker.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class StepData {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String date;
    public int stepCount;
}
