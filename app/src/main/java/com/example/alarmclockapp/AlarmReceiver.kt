package com.example.alarmclockapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val tone = intent?.getIntExtra("tone", R.raw.alarm_sound) ?: R.raw.alarm_sound
        val ringIntent = Intent(context, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra("tone", tone)
        }
        context?.startActivity(ringIntent)
    }
}











