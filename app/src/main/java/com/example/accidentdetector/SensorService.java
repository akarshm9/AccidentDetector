package com.example.accidentdetector;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class SensorService extends Service implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accelerometer, gyroscope;

    // 🔥 Thresholds (research-based)
    private static final float ACC_THRESHOLD_HIGH = 20f;
    private static final float ACC_THRESHOLD_LOW = 6f;
    private static final float GYRO_THRESHOLD = 3.1f;

    // 🔥 State variables
    private double lastAcceleration = 9.8;
    private double lastGyro = 0;

    private boolean possibleAccident = false;

    // 🔥 Cooldown
    private long lastTriggerTime = 0;
    private static final long COOLDOWN = 10000; // 10 sec

    @Override
    public void onCreate() {
        super.onCreate();

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (gyroscope != null) {
            sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        String CHANNEL_ID = "accident_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Accident Detection",
                    NotificationManager.IMPORTANCE_HIGH
            );
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Accident Detector")
                .setContentText("Monitoring sensors...")
                .setSmallIcon(R.drawable.outline_bigtop_updates_24)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();

        startForeground(1, notification);

        return START_STICKY;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {

            float ax = event.values[0];
            float ay = event.values[1];
            float az = event.values[2];

            double accMag = Math.sqrt(ax * ax + ay * ay + az * az);
            lastAcceleration = accMag;

            Log.d("ACC", "Acc: " + accMag);

            detectAccident();

        }

        if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {

            float gx = event.values[0];
            float gy = event.values[1];
            float gz = event.values[2];

            double gyroMag = Math.sqrt(gx * gx + gy * gy + gz * gz);
            lastGyro = gyroMag;

            Log.d("GYRO", "Gyro: " + gyroMag);

            detectAccident();
        }
    }

    // 🔥 CORE LOGIC
    private void detectAccident() {

        long currentTime = System.currentTimeMillis();

        // Step 1: High acceleration + rotation
        if (lastAcceleration > ACC_THRESHOLD_HIGH) {
            possibleAccident = true;
        }
        if (lastAcceleration > ACC_THRESHOLD_HIGH && lastGyro > GYRO_THRESHOLD) {

            if (currentTime - lastTriggerTime > COOLDOWN) {

                possibleAccident = true;

                Log.d("ACCIDENT", "Possible accident detected");

                // Step 2: Wait and check inactivity
                new android.os.Handler(getMainLooper()).postDelayed(() -> {

                    if (possibleAccident && lastAcceleration < ACC_THRESHOLD_LOW) {

                        Log.d("ACCIDENT", "Confirmed accident!");

                        triggerAccidentAlert();
                        lastTriggerTime = System.currentTimeMillis();
                    }

                    possibleAccident = false;

                }, 3500); // 1.5 sec delay
            }
        }
    }

    // 🔥 ALERT TRIGGER
    private void triggerAccidentAlert() {

        Intent intent = new Intent(this, AlertAccident.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(this, "accident_channel")
                .setContentTitle("Accident Detected!")
                .setContentText("Tap to respond")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setFullScreenIntent(pendingIntent, true)
                .build();

        startForeground(1, notification);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
