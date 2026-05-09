package com.example.accidentdetector;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AlertAccident extends AppCompatActivity {

    private CountDownTimer timer;
    private boolean userResponded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔥 Wake screen (important for emergency)
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        );

        setContentView(R.layout.activity_alert_accident);

        Button yes = findViewById(R.id.btnYes);
        Button no = findViewById(R.id.btnNo);
        Button road = findViewById(R.id.btnRoad);

        startTimer();

        yes.setOnClickListener(v -> {
            userResponded = true;
            timer.cancel();
            Log.d("ALERT", "User is safe");
            finish();
        });

        no.setOnClickListener(v -> {
            userResponded = true;
            timer.cancel();
            Log.d("ALERT", "User confirmed accident");
            sendEmergencyAlert();
            finish();
        });

        road.setOnClickListener(v -> {
            userResponded = true;
            timer.cancel();
            Log.d("ALERT", "Road issue reported");
            sendRoadIssue();
            finish();
        });
    }

    // ⏱ Timer
    private void startTimer() {
        timer = new CountDownTimer(15000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                Log.d("TIMER", "Seconds left: " + millisUntilFinished / 1000);
            }

            @Override
            public void onFinish() {
                if (!userResponded) {
                    Log.d("ALERT", "No response → confirmed accident");
                    sendEmergencyAlert();
                    finish();
                }
            }
        }.start();
    }

    // 🚨 MAIN ENTRY (accident)
    private void sendEmergencyAlert() {
        getLastLocation();
    }

    // 📍 Get location
    private void getLastLocation() {

        FusedLocationProviderClient fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            Log.d("LOCATION", "Permission not granted");
            sendEmergencyData(0.0, 0.0); // fallback
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    double lat = 0.0;
                    double lng = 0.0;

                    if (location != null) {
                        lat = location.getLatitude();
                        lng = location.getLongitude();
                    }

                    Log.d("LOCATION", "Lat: " + lat + ", Lng: " + lng);

                    sendEmergencyData(lat, lng);
                });
    }

    // 🚀 FINAL ACTION (SMS + Firebase)
    private void sendEmergencyData(double latitude, double longitude) {

        // 📩 Build message
        String message;

        if (latitude != 0.0 && longitude != 0.0) {
            message = "🚨 Accident detected!\n"
                    + "Location: https://maps.google.com/?q="
                    + latitude + "," + longitude;
        } else {
            message = "🚨 Accident detected! Location unavailable.";
        }

        // 🔥 SMS
        String[] numbers = {
                "+919334668262"
        };

        SmsManager smsManager = SmsManager.getDefault();

        for (String number : numbers) {
            smsManager.sendTextMessage(number, null, message, null, null);
        }

        // 🔥 Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ref = database.getReference("accidents");

        String id = ref.push().getKey();

        Map<String, Object> data = new HashMap<>();
        data.put("status", "ACCIDENT");
        data.put("timestamp", System.currentTimeMillis());
        data.put("latitude", latitude);
        data.put("longitude", longitude);

        ref.child(id).setValue(data);
    }

    // 🚧 Road issue (separate)
    private void sendRoadIssue() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ref = database.getReference("road_issues");

        ref.push().setValue("Road issue reported");
    }
}