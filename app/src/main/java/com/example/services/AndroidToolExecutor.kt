package com.example.services

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.domain.model.PendingToolAction
import com.example.domain.model.ToolExecutionResult
import java.io.File
import java.io.FileOutputStream

class AndroidToolExecutor(private val context: Context) {

    fun execute(action: PendingToolAction, homeAssistantUrl: String = ""): ToolExecutionResult {
        return try {
            when (action.toolId) {
                "flashlight_on" -> setFlashlight(true)
                "flashlight_off" -> setFlashlight(false)
                "call_contact" -> openDialer(action.parameter)
                "sms_compose" -> composeSms(action.parameter, action.secondaryParam)
                "whatsapp_compose" -> openWhatsApp(action.secondaryParam.ifBlank { action.parameter })
                "set_alarm" -> setAlarm(action.parameter, action.secondaryParam)
                "set_timer" -> setTimer(action.parameter.toIntOrNull() ?: 300)
                "play_media" -> openMediaSearch(action.parameter)
                "open_app" -> launchApp(action.parameter, action.secondaryParam)
                "open_settings" -> openSettings(action.parameter)
                "maps_navigate" -> openMaps(action.parameter)
                "calendar_event" -> openCalendarEvent(action.parameter, action.secondaryParam)
                "smart_home_toggle" -> triggerSmartHome(homeAssistantUrl, action.parameter, action.secondaryParam)
                "battery_status" -> readBatteryStatus()
                else -> ToolExecutionResult(
                    success = false,
                    message = "Action '${action.title}' is ready to inspect in its module screen."
                )
            }
        } catch (e: SecurityException) {
            ToolExecutionResult(false, "Permission required before executing ${action.title}.")
        } catch (e: Exception) {
            ToolExecutionResult(false, "Could not complete ${action.title}: ${e.localizedMessage ?: "Unsupported on this device"}")
        }
    }

    fun setFlashlight(enabled: Boolean): ToolExecutionResult {
        val camManager = context.getSystemService(CameraManager::class.java)
            ?: return ToolExecutionResult(false, "Camera hardware service unavailable.", true)
        val camId = camManager.cameraIdList.firstOrNull { id ->
            val chars = camManager.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return ToolExecutionResult(false, "No flashlight hardware detected on this device.", true)

        camManager.setTorchMode(camId, enabled)
        return ToolExecutionResult(
            success = true,
            message = if (enabled) "Flashlight turned ON." else "Flashlight turned OFF.",
            offlineExecuted = true
        )
    }

    fun openDialer(phoneOrName: String): ToolExecutionResult {
        val digits = phoneOrName.filter { it.isDigit() || it == '+' }
        val hasCallPerm = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        val intent = if (digits.isNotEmpty() && hasCallPerm) {
            Intent(Intent.ACTION_CALL, Uri.parse("tel:$digits"))
        } else {
            Intent(Intent.ACTION_DIAL, if (digits.isNotEmpty()) Uri.parse("tel:$digits") else null)
        }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        context.startActivity(intent)
        return ToolExecutionResult(
            success = true,
            message = if (digits.isNotEmpty()) "Opened dialer for $phoneOrName." else "Opened Phone dialer (select contact to call).",
            offlineExecuted = true
        )
    }

    fun composeSms(recipient: String, body: String): ToolExecutionResult {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(recipient)}")).apply {
            putExtra("sms_body", body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return ToolExecutionResult(true, "Opened SMS composer with your draft.", offlineExecuted = true)
    }

    fun openWhatsApp(message: String): ToolExecutionResult {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            `package` = "com.whatsapp"
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            ToolExecutionResult(true, "Opened WhatsApp compose sheet.")
        } else {
            val fallback = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=${Uri.encode(message)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
            ToolExecutionResult(true, "WhatsApp app not installed — opened web link.")
        }
    }

    fun setAlarm(hourMinute: String, label: String): ToolExecutionResult {
        val parts = hourMinute.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, label.ifBlank { "MAX AI Alarm" })
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return ToolExecutionResult(
            true,
            "Opened Clock alarm for %02d:%02d.".format(hour, minute),
            offlineExecuted = true
        )
    }

    fun setTimer(seconds: Int): ToolExecutionResult {
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, seconds.coerceAtLeast(1))
            putExtra(AlarmClock.EXTRA_MESSAGE, "MAX AI Timer")
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return ToolExecutionResult(
            true,
            "Started ${seconds / 60}m ${seconds % 60}s timer request.",
            offlineExecuted = true
        )
    }

    fun openMediaSearch(query: String): ToolExecutionResult {
        val ytUri = Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")
        val intent = Intent(Intent.ACTION_VIEW, ytUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return ToolExecutionResult(true, "Opened media search for \"$query\".")
    }

    fun launchApp(packageName: String, label: String): ToolExecutionResult {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            ToolExecutionResult(true, "Launched ${label.ifBlank { packageName }}.", offlineExecuted = true)
        } else {
            ToolExecutionResult(false, "${label.ifBlank { packageName }} is not installed on this device.", offlineExecuted = true)
        }
    }

    fun openSettings(category: String): ToolExecutionResult {
        val action = when (category.lowercase()) {
            "wifi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "display", "brightness" -> Settings.ACTION_DISPLAY_SETTINGS
            "sound", "volume" -> Settings.ACTION_SOUND_SETTINGS
            "battery" -> Settings.ACTION_BATTERY_SAVER_SETTINGS
            "accessibility" -> Settings.ACTION_ACCESSIBILITY_SETTINGS
            "notifications" -> "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"
            "app" -> Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        val intent = Intent(action).apply {
            if (action == Settings.ACTION_APPLICATION_DETAILS_SETTINGS) {
                data = Uri.fromParts("package", context.packageName, null)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return ToolExecutionResult(true, "Opened Android ${category.replaceFirstChar { it.uppercase() }} settings.", offlineExecuted = true)
    }

    fun openMaps(query: String): ToolExecutionResult {
        val uri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            ToolExecutionResult(true, "Opened Maps navigation for \"$query\".")
        } else {
            val web = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(web)
            ToolExecutionResult(true, "Opened Google Maps in browser for \"$query\".")
        }
    }

    fun openCalendarEvent(title: String, desc: String): ToolExecutionResult {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title.ifBlank { "MAX AI Reminder" })
            putExtra(CalendarContract.Events.DESCRIPTION, desc)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return ToolExecutionResult(true, "Opened Calendar event creator.", offlineExecuted = true)
    }

    private fun triggerSmartHome(baseUrl: String, action: String, entity: String): ToolExecutionResult {
        if (baseUrl.isBlank()) {
            return ToolExecutionResult(
                false,
                "Configure your Home Assistant URL in API Configuration to control $entity ($action)."
            )
        }
        return ToolExecutionResult(
            true,
            "Prepared Home Assistant command: $action on $entity via $baseUrl."
        )
    }

    fun readBatteryStatus(): ToolExecutionResult {
        val bm = context.getSystemService(BatteryManager::class.java)
        val level = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        return ToolExecutionResult(
            success = level >= 0,
            message = if (level >= 0) "Battery level is $level%." else "Battery reading unavailable.",
            offlineExecuted = true
        )
    }

    fun exportAndShareTextFile(fileName: String, content: String, mimeType: String = "text/plain"): ToolExecutionResult {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val file = File(dir, safeName)
        file.writeText(content)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(shareIntent, "Share $safeName").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        return ToolExecutionResult(true, "Exported and opened share sheet for $safeName.", offlineExecuted = true)
    }

    fun exportAndSharePdf(title: String, body: String): ToolExecutionResult {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = "${title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)}.pdf"
        val file = File(dir, safeName)

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val titlePaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            textSize = 12f
            isAntiAlias = true
        }
        var y = 60f
        canvas.drawText(title, 40f, y, titlePaint)
        y += 32f
        body.lines().forEach { line ->
            val chunks = line.chunked(78).ifEmpty { listOf("") }
            chunks.forEach { chunk ->
                if (y < 800f) {
                    canvas.drawText(chunk, 40f, y, bodyPaint)
                    y += 18f
                }
            }
        }
        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(shareIntent, "Share PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        return ToolExecutionResult(true, "Created PDF \"$safeName\" and opened share sheet.", offlineExecuted = true)
    }
}
