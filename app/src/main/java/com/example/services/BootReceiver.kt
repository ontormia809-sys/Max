package com.example.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.MaxAiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? MaxAiApplication ?: return@launch
                val prefs = app.preferences.preferences.first()
                if (prefs.emotionalProfile.dailyCheckInEnabled) {
                    ReminderWorker.setDailyCheckInEnabled(context, true)
                }
                val pendingReminders = app.repository.getPendingReminders()
                val now = System.currentTimeMillis()
                pendingReminders.filter { it.triggerAtMillis > now }.forEach { reminder ->
                    ReminderWorker.scheduleReminder(
                        context = context,
                        id = reminder.id,
                        title = reminder.title,
                        message = reminder.message,
                        delayMillis = reminder.triggerAtMillis - now
                    )
                }
                if (prefs.startAfterReboot && prefs.backgroundEnabled) {
                    MaxAssistantForegroundService.start(context, voiceMode = prefs.voiceBackgroundEnabled)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
