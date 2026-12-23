package com.example.services

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.MaxAiApplication
import com.example.R
import java.util.concurrent.TimeUnit

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "MAX AI Reminder"
        val message = inputData.getString(KEY_MESSAGE) ?: "Hope your day is going smoothly!"
        val notifId = inputData.getInt(KEY_ID, System.currentTimeMillis().toInt())

        val canNotify = android.os.Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        if (canNotify) {
            val openIntent = PendingIntent.getActivity(
                applicationContext,
                notifId,
                Intent(applicationContext, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val notification = NotificationCompat.Builder(applicationContext, MaxAiApplication.CHANNEL_REMINDERS)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setContentIntent(openIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            NotificationManagerCompat.from(applicationContext).notify(notifId, notification)
        }
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
        const val KEY_ID = "notif_id"
        private const val DAILY_CHECKIN_WORK = "max_ai_daily_checkin"

        fun scheduleReminder(context: Context, id: Long, title: String, message: String, delayMillis: Long) {
            val data = Data.Builder()
                .putString(KEY_TITLE, title)
                .putString(KEY_MESSAGE, message)
                .putInt(KEY_ID, id.toInt())
                .build()
            val req = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delayMillis.coerceAtLeast(1000L), TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("reminder_$id")
                .build()
            WorkManager.getInstance(context).enqueue(req)
        }

        fun setDailyCheckInEnabled(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (enabled) {
                val data = Data.Builder()
                    .putString(KEY_TITLE, "MAX AI Daily Check-in")
                    .putString(KEY_MESSAGE, "আজ আপনার দিনটা কেমন যাচ্ছে? চাইলে একটু কথা বলুন!")
                    .putInt(KEY_ID, 9001)
                    .build()
                val req = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
                    .setInitialDelay(12, TimeUnit.HOURS)
                    .setInputData(data)
                    .build()
                wm.enqueueUniquePeriodicWork(
                    DAILY_CHECKIN_WORK,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    req
                )
            } else {
                wm.cancelUniqueWork(DAILY_CHECKIN_WORK)
            }
        }
    }
}
