package com.example.accidentdetector;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseApp;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity  {
Toolbar tlbr;
Switch sw;
TextView txt1,txt2,txt3;
DecimalFormat df;
    @RequiresApi(api = Build.VERSION_CODES.O)
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
        FirebaseApp.initializeApp(this);
        tlbr=findViewById(R.id.apptlbr);
        sw=findViewById(R.id.switch1);
        txt1=findViewById(R.id.txtX);
        txt2=findViewById(R.id.txtY);
        txt3=findViewById(R.id.txtZ);
        setSupportActionBar(tlbr);
        getSupportActionBar().setTitle("Check Accident");
        getSupportActionBar().setSubtitle("Bike accidents detector app");
        //txt.setText("No preview");
        //sw.isActivated();
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.SEND_SMS},
                1);
        ActivityCompat.requestPermissions(this,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                101);
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {

            Intent notify = new Intent(MainActivity.this, SensorService.class);

            if (isChecked) {
                android.util.Log.d("MAIN", "Starting Service");
                try {
                    startForegroundService(notify);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Error starting service", Toast.LENGTH_SHORT).show();
                }
            } else {
                android.util.Log.d("MAIN", "Stopping Service");
                stopService(notify);
            }
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

    }

}