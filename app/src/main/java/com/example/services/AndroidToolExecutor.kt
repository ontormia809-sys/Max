package com.example.services

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import android.view.KeyEvent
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
                "whatsapp_compose" -> openWhatsApp(action.secondaryParam.ifBlank { action.parameter }, action.parameter)
                "set_alarm" -> setAlarm(action.parameter, action.secondaryParam)
                "set_timer" -> setTimer(action.parameter.toIntOrNull() ?: 300)
                "play_media" -> openMediaSearch(action.parameter, action.secondaryParam.ifBlank { "youtube" })
                "media_control" -> sendMediaKey(action.parameter)
                "open_app" -> launchApp(action.parameter, action.secondaryParam)
                "open_settings" -> openSettings(action.parameter)
                "ringer_mode" -> setRingerMode(action.parameter)
                "volume_control" -> adjustVolume(action.parameter)
                "lock_screen" -> lockScreen()
                "scroll_screen" -> scrollScreen(action.parameter != "up")
                "nav_action" -> performNavAction(action.parameter)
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

    fun setRingerMode(mode: String): ToolExecutionResult {
        val audioManager = context.getSystemService(AudioManager::class.java)
            ?: return ToolExecutionResult(false, "Audio service unavailable.", true)
        val nm = context.getSystemService(NotificationManager::class.java)

        return when (mode.lowercase()) {
            "silent" -> {
                if (nm != null && !nm.isNotificationPolicyAccessGranted) {
                    val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    ToolExecutionResult(false, "Grant Do Not Disturb access to switch directly to Silent mode.", true)
                } else {
                    audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
                    ToolExecutionResult(true, "Phone set to Silent mode.", true)
                }
            }
            "vibrate" -> {
                audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                ToolExecutionResult(true, "Phone set to Vibrate mode.", true)
            }
            else -> {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                ToolExecutionResult(true, "Phone ringer set to Normal mode.", true)
            }
        }
    }

    fun adjustVolume(action: String): ToolExecutionResult {
        val am = context.getSystemService(AudioManager::class.java)
            ?: return ToolExecutionResult(false, "Audio service unavailable.", true)
        return when (action.lowercase()) {
            "up" -> {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                ToolExecutionResult(true, "Media volume increased.", true)
            }
            "down" -> {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                ToolExecutionResult(true, "Media volume decreased.", true)
            }
            "mute" -> {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
                ToolExecutionResult(true, "Media volume muted.", true)
            }
            else -> ToolExecutionResult(false, "Unknown volume command.", true)
        }
    }

    fun sendMediaKey(command: String): ToolExecutionResult {
        val am = context.getSystemService(AudioManager::class.java)
            ?: return ToolExecutionResult(false, "Audio service unavailable.", true)
        val keyCode = when (command.lowercase()) {
            "next" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "prev", "previous" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            else -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
        }
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        val label = when (keyCode) {
            KeyEvent.KEYCODE_MEDIA_NEXT -> "Skipped to next track."
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> "Returned to previous track."
            else -> "Toggled media play/pause."
        }
        return ToolExecutionResult(true, label, offlineExecuted = true)
    }

    fun lockScreen(): ToolExecutionResult {
        if (!MaxAccessibilityService.isConnected()) {
            openSettings("accessibility")
            return ToolExecutionResult(false, "Enable MAX AI Phone Control in Accessibility to lock the screen.", true)
        }
        val ok = MaxAccessibilityService.performLockScreen()
        return ToolExecutionResult(
            success = ok,
            message = if (ok) "Screen locked." else "Lock screen requires Android 9+ with Accessibility enabled.",
            offlineExecuted = true
        )
    }

    fun scrollScreen(down: Boolean): ToolExecutionResult {
        if (!MaxAccessibilityService.isConnected()) {
            openSettings("accessibility")
            return ToolExecutionResult(false, "Enable MAX AI Phone Control in Accessibility to swipe/scroll.", true)
        }
        val ok = MaxAccessibilityService.performScroll(down)
        return ToolExecutionResult(ok, if (ok) "Scrolled ${if (down) "down" else "up"}." else "Scroll gesture blocked by system.", true)
    }

    fun performNavAction(action: String): ToolExecutionResult {
        if (!MaxAccessibilityService.isConnected()) {
            openSettings("accessibility")
            return ToolExecutionResult(false, "Enable MAX AI Phone Control in Accessibility first.", true)
        }
        val ok = when (action.lowercase()) {
            "back" -> MaxAccessibilityService.performBack()
            "home" -> MaxAccessibilityService.performHome()
            "recents" -> MaxAccessibilityService.performRecents()
            else -> false
        }
        return ToolExecutionResult(ok, if (ok) "Performed $action." else "Navigation action unavailable.", true)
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

    fun openWhatsApp(message: String, recipientOrPhone: String = ""): ToolExecutionResult {
        val phoneDigits = recipientOrPhone.filter { it.isDigit() }
        if (phoneDigits.length >= 8) {
            val waIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/$phoneDigits?text=${Uri.encode(message)}")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(waIntent)
            return ToolExecutionResult(true, "Opened WhatsApp chat for $recipientOrPhone.")
        }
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

    fun openMediaSearch(query: String, platform: String = "youtube"): ToolExecutionResult {
        val uri = if (platform.lowercase() == "spotify") {
            Uri.parse("https://open.spotify.com/search/${Uri.encode(query)}")
        } else {
            Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        val label = if (platform.lowercase() == "spotify") "Spotify" else "YouTube"
        return ToolExecutionResult(true, "Opened $label search for \"$query\".")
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
            "dnd" -> Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS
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
                "Configure your Home Assistant URL in Settings → API Configuration to control $entity ($action)."
            )
        }
        return ToolExecutionResult(
            true,
            "Prepared Home Assistant command ($action → $entity) for $baseUrl. Configure your HA access token on the backend proxy to execute remotely."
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

    fun exportAndShareWordDoc(title: String, body: String): ToolExecutionResult {
        val safeTitle = title.ifBlank { "MAX_AI_Document" }
        val escapedBody = body
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\n", "<br/>")
        val docHtml = """
            <html><head><meta charset="utf-8"/><title>$safeTitle</title></head>
            <body style="font-family:Calibri,Arial,sans-serif;line-height:1.5;padding:24px;">
            <h1 style="color:#0A2540;">$safeTitle</h1>
            <p>$escapedBody</p>
            <hr/><small>Created by MAX AI Ultimate</small>
            </body></html>
        """.trimIndent()
        val fileName = "${safeTitle.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)}.doc"
        return exportAndShareTextFile(fileName, docHtml, "application/msword")
    }

    fun exportAndShareExcelCsv(title: String, body: String): ToolExecutionResult {
        val safeTitle = title.ifBlank { "MAX_AI_Sheet" }
        val rows = body.lines().filter { it.isNotBlank() }.ifEmpty {
            listOf("Item,Value", "Created By,MAX AI Ultimate", "Title,${safeTitle.replace(",", " ")}")
        }
        val csv = rows.joinToString("\n") { line ->
            if (line.contains(",")) line else "\"${line.replace("\"", "\"\"")}\""
        }
        val fileName = "${safeTitle.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)}.csv"
        return exportAndShareTextFile(fileName, csv, "text/csv")
    }

    fun exportAndShareSlidesHtml(title: String, body: String): ToolExecutionResult {
        val safeTitle = title.ifBlank { "MAX_AI_Presentation" }
        val sections = body.lines().filter { it.isNotBlank() }.ifEmpty {
            listOf("Overview — Key highlights generated by MAX AI Ultimate", "Next Steps — Action plan")
        }
        val slidesMarkup = sections.mapIndexed { idx, line ->
            val safeLine = line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            """
            <section class="slide">
              <div class="badge">SLIDE ${idx + 1} / ${sections.size}</div>
              <h2>$safeLine</h2>
            </section>
            """.trimIndent()
        }.joinToString("\n")
        val deckHtml = """
            <!doctype html><html><head><meta charset="utf-8"/><meta name="viewport" content="width=device-width,initial-scale=1"/>
            <title>$safeTitle</title>
            <style>
              body{margin:0;background:#050814;color:#f1f5f9;font-family:system-ui,sans-serif;padding:24px;}
              h1{color:#00e5ff;text-align:center;}
              .slide{background:#0f172a;border:1px solid #00e5ff55;border-radius:20px;padding:32px;margin:20px auto;max-width:720px;min-height:180px;box-shadow:0 8px 32px #0008;}
              .badge{color:#8b5cf6;font-size:12px;letter-spacing:2px;margin-bottom:12px;}
            </style></head><body><h1>$safeTitle</h1>$slidesMarkup</body></html>
        """.trimIndent()
        val fileName = "${safeTitle.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)}_slides.html"
        return exportAndShareTextFile(fileName, deckHtml, "text/html")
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
