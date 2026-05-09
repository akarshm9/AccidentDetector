package com.example.accidentdetector;

import android.Manifest;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class Alert extends AppCompatActivity {

    private CountDownTimer timer;
    private boolean userResponded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔥 Wake screen (VERY IMPORTANT)
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        );

        setContentView(R.layout.activity_alert);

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

    // ⏱ 15 sec countdown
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

    // 🚨 Send alert (Firebase + SMS)
    private void sendEmergencyAlert() {

        // 🔥 Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ref = database.getReference("accidents");

        String id = ref.push().getKey();

        Map<String, Object> data = new HashMap<>();
        data.put("status", "ACCIDENT");
        data.put("timestamp", System.currentTimeMillis());

        ref.child(id).setValue(data);

        // 🔥 SMS
        sendSMS();
    }

    private void sendRoadIssue() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ref = database.getReference("road_issues");

        ref.push().setValue("Road issue reported");
    }

    // 📩 SMS logic
    private void sendSMS() {

        String message = "Accident detected! Please help.";

        String[] numbers = {
                "+919334668262"

        };

        SmsManager smsManager = SmsManager.getDefault();

        for (String number : numbers) {
            smsManager.sendTextMessage(number, null, message, null, null);
        }
    }
}