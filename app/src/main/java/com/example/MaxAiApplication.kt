package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.data.local.MaxAiDatabase
import com.example.data.local.MaxPreferencesRepository
import com.example.data.repository.MaxAiRepository

class MaxAiApplication : Application() {

    val database: MaxAiDatabase by lazy { MaxAiDatabase.getInstance(this) }
    val preferences: MaxPreferencesRepository by lazy { MaxPreferencesRepository(this) }
    val repository: MaxAiRepository by lazy { MaxAiRepository(database) }

    override fun onCreate() {
        super.onCreate()
        // Never initialize Firebase App Check here; it must run in MainActivity.onCreate with launch intent.
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return

            val assistantChannel = NotificationChannel(
                CHANNEL_ASSISTANT,
                getString(R.string.notif_channel_assistant),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Persistent status notification while MAX AI Background Assistant is enabled."
                setShowBadge(false)
            }

            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                getString(R.string.notif_channel_reminders),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Scheduled reminders, timers, and user-approved daily check-ins."
            }

            manager.createNotificationChannel(assistantChannel)
            manager.createNotificationChannel(remindersChannel)
        }
    }

    companion object {
        const val CHANNEL_ASSISTANT = "max_ai_assistant_channel"
        const val CHANNEL_REMINDERS = "max_ai_reminders_channel"
    }
}
