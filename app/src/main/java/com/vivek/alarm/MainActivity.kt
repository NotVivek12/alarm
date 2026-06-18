package com.vivek.alarm

import android.app.*
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.Toast
import java.util.*

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val button = findViewById<Button>(R.id.setAlarm)
        button.setOnClickListener {
            val currentTime = Calendar.getInstance()
            val timePicker = TimePickerDialog(this,
                { _, hour, minute ->
                    val calendar = Calendar.getInstance()
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)

                    // Ensure time is in the future
                    if (calendar.before(Calendar.getInstance())) {
                        calendar.add(Calendar.DATE, 1)
                    }

                    val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
                    
                    // Check for exact alarm permission on Android 12+
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (!alarmManager.canScheduleExactAlarms()) {
                            Toast.makeText(this, "Please grant Alarm permission in Settings", Toast.LENGTH_LONG).show()
                            val intent = Intent().apply {
                                action = Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                            }
                            startActivity(intent)
                            return@TimePickerDialog
                        }
                    }

                    val intent = Intent(this, AlarmReceiver::class.java)
                    val pendingIntent = PendingIntent.getBroadcast(
                        this, 
                        0, 
                        intent, 
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    try {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendar.timeInMillis,
                            pendingIntent
                        )
                        
                        val timeText = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
                        Toast.makeText(this, "Alarm set for $timeText", Toast.LENGTH_SHORT).show()
                        Log.d("AlarmApp", "Alarm scheduled for: ${calendar.time}")
                    } catch (e: Exception) {
                        Log.e("AlarmApp", "Error setting alarm", e)
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }, 
                currentTime.get(Calendar.HOUR_OF_DAY), 
                currentTime.get(Calendar.MINUTE), 
                true
            )
            timePicker.show()
        }
    }
}