package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CapturedNotificationEntity
import com.example.data.local.MacroEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReminderEntity
import com.example.domain.model.AllCoreModules
import com.example.domain.model.PendingToolAction
import com.example.services.MaxAccessibilityService
import com.example.services.MaxNotificationListenerService
import com.example.ui.components.GlassCard
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.MaxScreenHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxSurface
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ImageGenState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeatureDashboardScreen(
    selectedModuleId: String?,
    notes: List<NoteEntity>,
    reminders: List<ReminderEntity>,
    macros: List<MacroEntity>,
    notifications: List<CapturedNotificationEntity>,
    imageGenState: ImageGenState,
    onRunTool: (PendingToolAction) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAddReminder: (String, String, Int) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onAddMacro: (String, String, String) -> Unit,
    onRunMacro: (MacroEntity) -> Unit,
    onDeleteMacro: (Long) -> Unit,
    onExportPdf: (String, String) -> Unit,
    onExportWord: (String, String) -> Unit,
    onExportExcel: (String, String) -> Unit,
    onExportSlides: (String, String) -> Unit,
    onExportHtml: (String, String) -> Unit,
    onReadNotificationsAloud: () -> Unit,
    onReadScreenToChat: () -> Unit,
    onSleepMaxAi: () -> Unit,
    onAttachCameraBitmap: (Bitmap) -> Unit,
    onAttachPhotoUri: (android.net.Uri) -> Unit,
    onOpenPersonalities: () -> Unit,
    onGenerateImage: (String) -> Unit,
    onSendPromptToChat: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var activeFilter by remember(selectedModuleId) { mutableStateOf(selectedModuleId ?: "all") }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }
    var remTitle by remember { mutableStateOf("") }
    var remMins by remember { mutableStateOf("10") }
    var macroName by remember { mutableStateOf("") }
    var macroTrigger by remember { mutableStateOf("") }
    var imgPrompt by remember { mutableStateOf("") }
    var mapsQuery by remember { mutableStateOf("airport") }
    var mediaQuery by remember { mutableStateOf("Bengali acoustic songs") }
    var waMessage by remember { mutableStateOf("Good morning!") }
    var waRecipient by remember { mutableStateOf("") }

    val contactPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onAttachPhotoUri(uri)
            onSendPromptToChat("Analyze this photo and describe what you see.")
        }
    }

    val whatsappPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "image/*"
                    `package` = "com.whatsapp"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, waMessage)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(share)
            }
        }
    }

    val cameraPreview = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            onAttachCameraBitmap(bmp)
            onSendPromptToChat("Describe what you see in this camera photo.")
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(viewIntent)
            }
        }
    }

    val accessibilityReady = MaxAccessibilityService.isEnabledInSettings(context)
    val notifListenerReady = MaxNotificationListenerService.isEnabled(context)

    MaxGradientBackground(showGrid = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Feature Hub",
                subtitle = "18 Interactive Core Modules",
                onBack = onBack
            )

            // Scrollable module filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChipItem("All 18", activeFilter == "all") { activeFilter = "all" }
                }
                items(AllCoreModules, key = { it.id }) { mod ->
                    FilterChipItem("${"%02d".format(mod.number)} ${mod.title}", activeFilter == mod.id) {
                        activeFilter = mod.id
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Modules 01, 02, 03, 11, 17: Calls, WhatsApp, Music, Maps, System Controls
                if (activeFilter in listOf("all", "system_settings", "calls_sms", "whatsapp", "music_video", "location_maps")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                            Text("01–03, 11 & 17 • Communication, Media & System", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(10.dp))

                            // Torch + Silent / Vibrate / Normal
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onRunTool(PendingToolAction("flashlight_on", "Torch ON", "", requiresConfirmation = false)) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid)
                                ) {
                                    Icon(Icons.Filled.FlashlightOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(" ON")
                                }
                                OutlinedButton(
                                    onClick = { onRunTool(PendingToolAction("flashlight_off", "Torch OFF", "", requiresConfirmation = false)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Torch OFF", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("ringer_mode", "Silent", "", "silent", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Silent", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("ringer_mode", "Vibrate", "", "vibrate", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Vibrate", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("ringer_mode", "Normal", "", "normal", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Ring", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("volume_control", "Vol -", "", "down", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Vol -", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("volume_control", "Vol +", "", "up", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Vol +", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_settings", "Brightness", "", "brightness", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Bright", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_settings", "Wi-Fi", "", "wifi", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Wi-Fi", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_settings", "Bluetooth", "", "bluetooth", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("BT", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("battery_status", "Battery", "", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Battery", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("lock_screen", "Lock", "", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Lock screen", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(value = waRecipient, onValueChange = { waRecipient = it }, label = { Text("Phone number / Contact (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = waMessage, onValueChange = { waMessage = it }, label = { Text("WhatsApp / SMS Draft") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("whatsapp_compose", "WhatsApp", "", waRecipient, waMessage, false)) }, modifier = Modifier.weight(1f)) { Text("WhatsApp", color = StatusOnline) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("sms_compose", "SMS", "", waRecipient, waMessage, false)) }, modifier = Modifier.weight(1f)) { Text("SMS", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("call_contact", "Dialer", "", waRecipient, "", false)) }, modifier = Modifier.weight(1f)) { Text("Dialer", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { contactPicker.launch(null) }, modifier = Modifier.weight(1f)) { Text("Pick Contact", color = NeonCyan) }
                                OutlinedButton(onClick = { whatsappPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f)) { Text("WA Photo", color = StatusOnline) }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(value = mediaQuery, onValueChange = { mediaQuery = it }, label = { Text("Spotify / YouTube Search") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onRunTool(PendingToolAction("play_media", "YouTube", "", mediaQuery, "youtube", false)) }, modifier = Modifier.weight(1f)) { Text("YouTube") }
                                Button(onClick = { onRunTool(PendingToolAction("play_media", "Spotify", "", mediaQuery, "spotify", false)) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = StatusOnline, contentColor = MaxVoid)) { Text("Spotify") }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                IconButton(onClick = { onRunTool(PendingToolAction("media_control", "Prev", "", "prev", requiresConfirmation = false)) }) {
                                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous track", tint = TextPrimary)
                                }
                                IconButton(onClick = { onRunTool(PendingToolAction("media_control", "Play/Pause", "", "play_pause", requiresConfirmation = false)) }) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play or pause", tint = NeonCyan)
                                }
                                IconButton(onClick = { onRunTool(PendingToolAction("media_control", "Next", "", "next", requiresConfirmation = false)) }) {
                                    Icon(Icons.Filled.SkipNext, contentDescription = "Next track", tint = TextPrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = mapsQuery, onValueChange = { mapsQuery = it }, label = { Text("Maps Destination") }, singleLine = true, modifier = Modifier.weight(1f))
                                Button(onClick = { onRunTool(PendingToolAction("maps_navigate", "Maps", "", mapsQuery, requiresConfirmation = false)) }) { Text("Go") }
                            }
                        }
                    }
                }

                // Module 04: Phone Control (Accessibility)
                if (activeFilter in listOf("all", "phone_control")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("04 • Phone Control", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                StatusPill(label = if (accessibilityReady) "ENABLED" else "SETUP", active = accessibilityReady)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("nav_action", "Back", "", "back", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Back", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("nav_action", "Home", "", "home", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Home", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("nav_action", "Recents", "", "recents", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Apps", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("scroll_screen", "Scroll Up", "", "up", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Scroll Up", color = NeonCyan) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("scroll_screen", "Scroll Down", "", "down", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Scroll Down", color = NeonCyan) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_app", "Instagram", "", "com.instagram.android", "Instagram", false)) }, modifier = Modifier.weight(1f)) { Text("IG", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_app", "YouTube", "", "com.google.android.youtube", "YouTube", false)) }, modifier = Modifier.weight(1f)) { Text("YT", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_app", "Spotify", "", "com.spotify.music", "Spotify", false)) }, modifier = Modifier.weight(1f)) { Text("Spotify", color = TextPrimary) }
                            }
                        }
                    }
                }

                // Module 05: Screen & Camera
                if (activeFilter in listOf("all", "screen_camera")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                            Text("05 • Screen & Camera Vision", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                            Text("Read active screen text or capture/pick an image for Gemini Vision Q&A.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { cameraPreview.launch(null) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid)
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(" Camera")
                                }
                                OutlinedButton(
                                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Pick Photo", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onReadScreenToChat,
                                modifier = Modifier.fillMaxWidth().testTag("read_screen_button")
                            ) { Text("What's on my screen?", color = NeonCyan) }
                        }
                    }
                }

                // Module 06: Alarms & Reminders
                if (activeFilter in listOf("all", "alarms_reminders")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("06 • Alarms, Timers, Calendar & Reminders", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = remTitle, onValueChange = { remTitle = it }, label = { Text("Reminder title") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = remMins, onValueChange = { remMins = it }, label = { Text("Min") }, singleLine = true, modifier = Modifier.size(width = 80.dp, height = 64.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onAddReminder(remTitle.ifBlank { "MAX AI Reminder" }, "Scheduled task", remMins.toIntOrNull() ?: 10)
                                        remTitle = ""
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid)
                                ) { Text("Schedule") }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("set_alarm", "7 AM", "", "7:00", "MAX AI Alarm", false)) }) { Text("7 AM", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("set_timer", "5m Timer", "", "300", requiresConfirmation = false)) }) { Text("5m", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("calendar_event", "Calendar", "", remTitle, "MAX AI Event", false)) }) { Text("Cal", color = TextPrimary) }
                            }
                            reminders.forEach { rem ->
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("• ${rem.title}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onDeleteReminder(rem.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete reminder", tint = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                // Module 07: Notifications
                if (activeFilter in listOf("all", "notifications")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("07 • Notifications Readout", style = MaterialTheme.typography.titleMedium, color = StatusOnline)
                                StatusPill(label = if (notifListenerReady) "ACTIVE" else "SETUP", active = notifListenerReady)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (notifications.isEmpty()) {
                                Text("No captured notifications yet. Enable Notification Access to read alerts out loud.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                notifications.take(4).forEach { n ->
                                    Text("• ${n.appLabel}: ${n.title} — ${n.text}", style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onReadNotificationsAloud,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusOnline, contentColor = MaxVoid)
                                ) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(" Read Aloud")
                                }
                                OutlinedButton(
                                    onClick = { onRunTool(PendingToolAction("open_settings", "Notification Access", "", "notifications", requiresConfirmation = false)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Access", color = TextPrimary) }
                            }
                        }
                    }
                }

                // Module 08 & 09: Files & Docs (Word, Excel, PPT, PDF) + Coding & Websites
                if (activeFilter in listOf("all", "files_docs", "coding_web")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("08 & 09 • Files, Docs & Websites", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = noteTitle, onValueChange = { noteTitle = it }, label = { Text("Document / Website Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = noteBody, onValueChange = { noteBody = it }, label = { Text("Content, CSV rows, Slides, or HTML") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    if (noteTitle.isNotBlank()) {
                                        onAddNote(noteTitle, noteBody)
                                        noteTitle = ""
                                        noteBody = ""
                                    }
                                }) { Text("Save") }
                                OutlinedButton(onClick = { onExportWord(noteTitle.ifBlank { "Resume" }, noteBody.ifBlank { "Name:\nRole:\nSkills:\nCreated with MAX AI Ultimate" }) }) { Text("Word", color = ElectricBlue) }
                                OutlinedButton(onClick = { onExportExcel(noteTitle.ifBlank { "Budget" }, noteBody.ifBlank { "Item,Amount\nCoffee,120\nInternet,800" }) }) { Text("Excel", color = StatusOnline) }
                                OutlinedButton(onClick = { onExportSlides(noteTitle.ifBlank { "Deck" }, noteBody.ifBlank { "Slide 1: Welcome\nSlide 2: Key Points\nSlide 3: Next Steps" }) }) { Text("PPT", color = CyberPurple) }
                                OutlinedButton(onClick = { onExportPdf(noteTitle.ifBlank { "Document" }, noteBody.ifBlank { "Generated by MAX AI Ultimate" }) }) { Text("PDF", color = NeonCyan) }
                                OutlinedButton(onClick = { onExportHtml(noteTitle.ifBlank { "index.html" }, noteBody.ifBlank { "<!doctype html><html><body><h1>MAX AI Website</h1></body></html>" }) }) { Text("HTML", color = TextPrimary) }
                                OutlinedButton(onClick = { filePicker.launch(arrayOf("*/*")) }) { Text("Find File", color = TextPrimary) }
                            }
                            if (activeFilter in listOf("all", "coding_web")) {
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Build a website for my cafe", "Create a portfolio page in HTML", "Make a resume in Word").forEach { prompt ->
                                        OutlinedButton(onClick = { onSendPromptToChat(prompt) }) { Text(prompt, color = NeonCyan) }
                                    }
                                }
                            }
                            notes.forEach { note ->
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(note.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(note.body.take(70), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = { onExportPdf(note.title, note.body) }) {
                                        Icon(Icons.Filled.Share, contentDescription = "Share PDF", tint = NeonCyan)
                                    }
                                    IconButton(onClick = { onDeleteNote(note.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                // Module 10: Knowledge & Live Info
                if (activeFilter in listOf("all", "knowledge_live")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("10 • Knowledge & Live Info", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("What's today's news?", "Weather update today", "Latest cricket scores", "Tech stock trends", "YouTube growth tips").forEach { p ->
                                    OutlinedButton(onClick = { onSendPromptToChat(p) }) { Text(p, color = TextPrimary) }
                                }
                            }
                        }
                    }
                }

                // Module 12: Smart Home
                if (activeFilter in listOf("all", "smart_home")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("12 • Smart Home (Lights, Fans & Plugs)", style = MaterialTheme.typography.titleMedium, color = StatusOnline)
                            Text("Configure your Home Assistant URL in Settings → API Configuration for live control.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("smart_home_toggle", "Light ON", "", "turn_on", "light.bedroom", false)) }, modifier = Modifier.weight(1f)) { Text("Light ON", color = StatusOnline) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("smart_home_toggle", "Light OFF", "", "turn_off", "light.bedroom", false)) }, modifier = Modifier.weight(1f)) { Text("Light OFF", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("smart_home_toggle", "Fan ON", "", "turn_on", "fan.bedroom", false)) }, modifier = Modifier.weight(1f)) { Text("Fan ON", color = NeonCyan) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("smart_home_toggle", "Plug OFF", "", "turn_off", "switch.smart_plug", false)) }, modifier = Modifier.weight(1f)) { Text("Plug OFF", color = TextPrimary) }
                            }
                        }
                    }
                }

                // Module 14: Interactive Study Whiteboard
                if (activeFilter in listOf("all", "study_mode")) {
                    item {
                        StudyWhiteboardCard(onAskTutor = onSendPromptToChat)
                    }
                }

                // Module 15: Task Macros (Now runnable!)
                if (activeFilter in listOf("all", "task_macros")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("15 • Reusable Task Macros", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = macroName, onValueChange = { macroName = it }, label = { Text("Macro Name (e.g., Morning Routine)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = macroTrigger, onValueChange = { macroTrigger = it }, label = { Text("Trigger Phrase") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    if (macroName.isNotBlank()) {
                                        onAddMacro(macroName, macroTrigger.ifBlank { macroName }, "Battery check → Reminders → Greeting")
                                        macroName = ""
                                        macroTrigger = ""
                                    }
                                }, modifier = Modifier.weight(1f)) { Text("Save Macro") }
                                OutlinedButton(onClick = {
                                    onAddMacro("Morning Routine", "Run my morning routine", "Battery status → Today's reminders → Weather greeting")
                                }) { Text("+ Starter", color = NeonCyan) }
                            }
                            macros.forEach { m ->
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${m.name} (\"${m.triggerPhrase}\")", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(m.stepsSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = { onRunMacro(m) }, modifier = Modifier.testTag("run_macro_${m.id}")) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Run macro", tint = StatusOnline)
                                    }
                                    IconButton(onClick = { onDeleteMacro(m.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete macro", tint = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                // Module 16: Personas & Sleep Control
                if (activeFilter in listOf("all", "personas_voice")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("16 • Personas, Voice & Sleep", style = MaterialTheme.typography.titleMedium, color = CyberPurple)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onOpenPersonalities, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = TextPrimary)) {
                                    Text("Switch Persona")
                                }
                                OutlinedButton(onClick = onSleepMaxAi, modifier = Modifier.weight(1f).testTag("sleep_max_button")) {
                                    Icon(Icons.Filled.Bedtime, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Text(" Sleep", color = NeonCyan)
                                }
                            }
                        }
                    }
                }

                // Module 18: Content & AI Image Studio
                if (activeFilter in listOf("all", "content_image")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                            Text("18 • Content Writing & AI Image Studio", style = MaterialTheme.typography.titleMedium, color = CyberPurple)
                            Text("Powered by Gemini Nano Banana 2.1 (requires Firebase Blaze plan)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = imgPrompt, onValueChange = { imgPrompt = it }, label = { Text("Describe an image to generate...") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onGenerateImage(imgPrompt) },
                                enabled = imgPrompt.isNotBlank() && imageGenState !is ImageGenState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = TextPrimary)
                            ) { Text("Generate Image") }
                            Spacer(modifier = Modifier.height(10.dp))
                            when (imageGenState) {
                                ImageGenState.Idle -> Unit
                                ImageGenState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CyberPurple, strokeWidth = 2.dp)
                                    Text("Generating image (30–60s)...", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                                }
                                is ImageGenState.Success -> {
                                    Image(
                                        bitmap = imageGenState.bitmap.asImageBitmap(),
                                        contentDescription = imageGenState.prompt,
                                        modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                is ImageGenState.Error -> Text(imageGenState.message, color = StatusError, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Quick AI Launchers for All 18 Modules
                item {
                    Text("Quick AI Launchers (All 18 Modules)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                items(AllCoreModules, key = { it.id }) { mod ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onSendPromptToChat(mod.sampleCommand) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaxSurface,
                        border = BorderStroke(1.dp, MaxBorderSubtle)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(moduleIcon(mod.id), contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${"%02d".format(mod.number)} • ${mod.title}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Try: \"${mod.sampleCommand}\"", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(if (mod.offlineReady) "OFFLINE" else "AI", style = MaterialTheme.typography.labelSmall, color = if (mod.offlineReady) StatusOnline else CyberPurple)
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) NeonCyan.copy(alpha = 0.22f) else MaxSurface,
        border = BorderStroke(1.dp, if (selected) NeonCyan else MaxBorderSubtle)
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) NeonCyan else TextPrimary)
        }
    }
}
