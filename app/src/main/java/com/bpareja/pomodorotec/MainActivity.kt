package com.bpareja.pomodorotec

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bpareja.pomodorotec.pomodoro.PomodoroViewModel
import androidx.activity.viewModels
import com.bpareja.pomodorotec.pomodoro.PomodoroScreen


class MainActivity : ComponentActivity() {

    private val viewModel: PomodoroViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.updateTimerData()

        setContent {
            PomodoroScreen(viewModel)
        }
        // Crear el canal de notificaciones
        createNotificationChannel()
        // Solicitar permiso para notificaciones en Android 13+
        requestNotificationPermission()

        }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            // Canal exclusivo para las sesiones de concentración.
            val focusChannel = NotificationChannel(
                CHANNEL_ID_FOCUS,
                "Concentración",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos de inicio, pausa y fin de las sesiones de concentración"
                enableLights(true)
                lightColor = Color.rgb(178, 34, 34)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 100, 100, 100)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                    audioAttributes
                )
            }

            // Canal exclusivo para las sesiones de descanso.
            val breakChannel = NotificationChannel(
                CHANNEL_ID_BREAK,
                "Descanso",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos de inicio, pausa y fin de las sesiones de descanso"
                enableLights(true)
                lightColor = Color.rgb(46, 139, 87)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 500)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    audioAttributes
                )
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannels(listOf(focusChannel, breakChannel))
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE
                )
            }
        }
    }

    companion object {
        const val CHANNEL_ID_FOCUS = "pomodoro_focus_channel"
        const val CHANNEL_ID_BREAK = "pomodoro_break_channel"
        private const val REQUEST_CODE = 1
        const val NOTIFICATION_ID_FOCUS = 1
        const val NOTIFICATION_ID_BREAK = 2
    }
}