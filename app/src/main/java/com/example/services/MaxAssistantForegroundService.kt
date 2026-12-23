package com.example.services

import android.Manifest
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.MaxAiApplication
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MaxAssistantForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            _isRunning.value = false
            _activeModeLabel.value = "Stopped"
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val voiceModeRequested = intent?.getBooleanExtra(EXTRA_VOICE_MODE, false) ?: false
        val hasMicPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val useMicType = voiceModeRequested && hasMicPermission

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, MaxAssistantForegroundService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val modeText = if (useMicType) "Voice Background Ready" else "Background Assistant Active"
        val notification = NotificationCompat.Builder(this, MaxAiApplication.CHANNEL_ASSISTANT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("MAX AI Ultimate")
            .setContentText(modeText)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "Stop", stopIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val type = if (useMicType && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            }
            startForeground(NOTIFICATION_ID, notification, type)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        _isRunning.value = true
        _activeModeLabel.value = modeText
        _startedAtMillis.value = System.currentTimeMillis()
        return START_STICKY
    }

    override fun onDestroy() {
        _isRunning.value = false
        _activeModeLabel.value = "Stopped"
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.maxai.ACTION_START_SERVICE"
        const val ACTION_STOP = "com.example.maxai.ACTION_STOP_SERVICE"
        const val EXTRA_VOICE_MODE = "extra_voice_mode"
        private const val NOTIFICATION_ID = 4100

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        private val _activeModeLabel = MutableStateFlow("Stopped")
        val activeModeLabel: StateFlow<String> = _activeModeLabel.asStateFlow()

        private val _startedAtMillis = MutableStateFlow(0L)
        val startedAtMillis: StateFlow<Long> = _startedAtMillis.asStateFlow()

        fun start(context: Context, voiceMode: Boolean) {
            val intent = Intent(context, MaxAssistantForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_VOICE_MODE, voiceMode)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, MaxAssistantForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
