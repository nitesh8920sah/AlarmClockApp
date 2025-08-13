package com.example.alarmclockapp

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alarmclockapp.ui.theme.AlarmClockAppTheme

class AlarmRingingActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Intent से tone लो
        val tone = intent.getIntExtra("tone", R.raw.alarm_sound)

        // MediaPlayer से ringtone बजाओ
        mediaPlayer = MediaPlayer.create(this, tone).apply {
            isLooping = true
            start()
        }

        setContent {
            AlarmClockAppTheme {
                AlarmRingingScreen {
                    mediaPlayer?.stop()
                    mediaPlayer?.release()
                    finish()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}

@Composable
fun AlarmRingingScreen(onDismiss: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("⏰ Alarm Ringing!", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = { onDismiss() }) {
            Text("Dismiss Alarm")
        }
    }
}
