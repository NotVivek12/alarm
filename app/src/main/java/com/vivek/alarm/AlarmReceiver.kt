package com.vivek.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Log to Logcat
        Log.d("AlarmApp", "Alarm Received! onReceive triggered.")
        
        // Show the Toast
        Toast.makeText(context, "Alarm Time Reached!", Toast.LENGTH_LONG).show()
    }
}