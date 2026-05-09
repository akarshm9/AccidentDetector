package com.example.accidentdetector;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class NotificationActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action=intent.getStringExtra("ACTION_TYPE");
        if (action!=null){
//            switch (action){
//                case "YES_ACCIDENT":
//                    sendToFirebase("YES_ACCIDENT");
//                    break;
//                case "NO_ACCIDENT":
//                    sendToFirebase("NO_ACCIDENT");
//                    break;
//                case "ROAD_ISSUES":
//                    sendToFirebase("BAD_ROADS");
//                    break;
//            }
        }
    }


}
