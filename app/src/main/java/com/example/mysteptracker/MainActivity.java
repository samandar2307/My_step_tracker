package com.example.mysteptracker;

import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mysteptracker.database.StepData;
import com.example.mysteptracker.database.StepDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor stepCounter;
    private int initialSteps = 0;
    private boolean isFirstEvent = true;
    private int currentSteps = 0;

    private static final int PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 1;

    private TextView stepsTextView, statsTextView;
    private StepDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        stepsTextView = findViewById(R.id.stepsTextView);
        statsTextView = findViewById(R.id.statsTextView);

        // Ruxsatni tekshirish va so‘rash
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACTIVITY_RECOGNITION},
                    PERMISSION_REQUEST_ACTIVITY_RECOGNITION);
        }

        // Baza ma'lumotlari
        database = StepDatabase.getDatabase(this);

        // Sensorni sozlash
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        }

        // Statistika yuklash
        loadStatistics();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Ruxsat berildi
            } else {
                // Ruxsat rad etildi
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (stepCounter != null) {
            sensorManager.registerListener(this, stepCounter, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (isFirstEvent) {
            // Faqat birinchi sensor hodisasi kelganda, initialStepsni o‘rnating
            initialSteps = (int) event.values[0];
            isFirstEvent = false;  // Boshqa voqealarni tekshirmang
        }

        // Hozirgi qadamlarni hisoblash
        currentSteps = (int) event.values[0] - initialSteps;

        // Ekranda ko‘rsatish
        stepsTextView.setText("Шаги: " + currentSteps);

        // Qadamlarni saqlash
        saveSteps(currentSteps);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void saveSteps(int steps) {
        new Thread(() -> {
            String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            StepData stepData = new StepData();
            stepData.date = currentDate;
            stepData.stepCount = steps;
            database.stepDao().insert(stepData);
        }).start();
    }

    private void loadStatistics() {
        new Thread(() -> {
            StringBuilder stats = new StringBuilder();
            for (StepData data : database.stepDao().getAllSteps()) {
                stats.append(data.date).append(": ").append(data.stepCount).append("  шагов\n");
            }

            runOnUiThread(() -> statsTextView.setText(stats.toString()));
        }).start();
    }
}
