package com.example.alarmclockapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alarmclockapp.ui.theme.AlarmClockAppTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Step 1 — Battery Optimization disable request
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val packageName = packageName
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
        }

        // ✅ Step 2 — Exact alarm permission (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }

        enableEdgeToEdge()
        setContent {
            AlarmClockAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AlarmScreen(this, Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun LiveClock() {
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(1000)
        }
    }
    Text(
        text = currentTime.format(DateTimeFormatter.ofPattern("hh:mm:ss a")),
        style = MaterialTheme.typography.headlineLarge
    )
}

@Composable
fun AlarmScreen(context: Context, modifier: Modifier = Modifier) {
    var selectedTime by remember { mutableStateOf("") }
    var selectedTone by remember { mutableStateOf(R.raw.alarm_sound) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LiveClock()

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = if (selectedTime.isEmpty()) "No Alarm Set" else "Alarm: $selectedTime")

        Spacer(modifier = Modifier.height(20.dp))

        Text("Select Tone:")
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.Center) {
            Button(onClick = { selectedTone = R.raw.alarm_sound }) { Text("Tone 1") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { selectedTone = R.raw.alarm_sound2 }) { Text("Tone 2") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { selectedTone = R.raw.alarm_sound3 }) { Text("Tone 3") }
        }


        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            val calendar = Calendar.getInstance()
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val calNow = Calendar.getInstance()
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)

                    if (calendar.before(calNow)) {
                        calendar.add(Calendar.DAY_OF_MONTH, 1)
                    }

                    selectedTime = String.format(
                        "%02d:%02d %s",
                        if (hour % 12 == 0) 12 else hour % 12,
                        minute,
                        if (hour < 12) "AM" else "PM"
                    )

                    setAlarm(context, calendar, selectedTone)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        }) {
            Text("Set Alarm")
        }
    }
}

fun setAlarm(context: Context, calendar: Calendar, tone: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, AlarmReceiver::class.java).apply {
        putExtra("tone", tone)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        intent,
        PendingIntent.FLAG_IMMUTABLE
    )

    // ✅ Use setExactAndAllowWhileIdle for Doze mode
    alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        calendar.timeInMillis,
        pendingIntent
    )

    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    Toast.makeText(
        context,
        "Alarm set for ${String.format("%02d:%02d", hour, minute)}",
        Toast.LENGTH_SHORT
    ).show()
}
