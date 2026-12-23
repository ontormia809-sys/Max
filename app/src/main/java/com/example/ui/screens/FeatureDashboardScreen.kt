package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.unit.dp
import com.example.data.local.MacroEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReminderEntity
import com.example.domain.model.AllCoreModules
import com.example.domain.model.PendingToolAction
import com.example.ui.components.GlassCard
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.MaxScreenHeader
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ImageGenState

@Composable
fun FeatureDashboardScreen(
    selectedModuleId: String?,
    notes: List<NoteEntity>,
    reminders: List<ReminderEntity>,
    macros: List<MacroEntity>,
    imageGenState: ImageGenState,
    onRunTool: (PendingToolAction) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAddReminder: (String, String, Int) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onAddMacro: (String, String, String) -> Unit,
    onDeleteMacro: (Long) -> Unit,
    onExportPdf: (String, String) -> Unit,
    onExportHtml: (String, String) -> Unit,
    onGenerateImage: (String) -> Unit,
    onSendPromptToChat: (String) -> Unit,
    onBack: () -> Unit
) {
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

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Feature Hub",
                subtitle = "18 Interactive Core Modules",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick Hardware & System Actions (Modules 01, 02, 03, 04, 11, 17)
                if (activeFilter in listOf("all", "system_settings", "calls_sms", "whatsapp", "music_video", "phone_control", "location_maps")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                            Text("Instant Controls (Modules 01–04, 11, 17)", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(10.dp))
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
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_settings", "Wi-Fi", "", "wifi", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Wi-Fi", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("open_settings", "Bluetooth", "", "bluetooth", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Bluetooth", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("battery_status", "Battery", "", requiresConfirmation = false)) }, modifier = Modifier.weight(1f)) { Text("Battery", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = waMessage, onValueChange = { waMessage = it }, label = { Text("WhatsApp / SMS Draft") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("whatsapp_compose", "WhatsApp", "", "", waMessage, false)) }, modifier = Modifier.weight(1f)) { Text("WhatsApp", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("sms_compose", "SMS", "", "", waMessage, false)) }, modifier = Modifier.weight(1f)) { Text("SMS", color = TextPrimary) }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("call_contact", "Dialer", "", "", "", false)) }, modifier = Modifier.weight(1f)) { Text("Dialer", color = TextPrimary) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = mediaQuery, onValueChange = { mediaQuery = it }, label = { Text("Music / Video Search") }, modifier = Modifier.weight(1f))
                                Button(onClick = { onRunTool(PendingToolAction("play_media", "Media", "", mediaQuery, requiresConfirmation = false)) }) { Text("Play") }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = mapsQuery, onValueChange = { mapsQuery = it }, label = { Text("Maps Destination") }, modifier = Modifier.weight(1f))
                                Button(onClick = { onRunTool(PendingToolAction("maps_navigate", "Maps", "", mapsQuery, requiresConfirmation = false)) }) { Text("Go") }
                            }
                        }
                    }
                }

                // Module 06: Reminders & Alarms
                if (activeFilter in listOf("all", "alarms_reminders")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("06 • Alarms, Timers & Scheduled Reminders", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = remTitle, onValueChange = { remTitle = it }, label = { Text("Reminder title") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = remMins, onValueChange = { remMins = it }, label = { Text("Min") }, modifier = Modifier.size(width = 80.dp, height = 64.dp))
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
                                ) { Text("Schedule Reminder") }
                                OutlinedButton(onClick = { onRunTool(PendingToolAction("set_alarm", "7 AM", "", "7:00", "MAX AI Alarm", false)) }) { Text("7 AM Alarm", color = TextPrimary) }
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

                // Module 08 & 09: Notes, PDF & HTML Export
                if (activeFilter in listOf("all", "files_docs", "coding_web")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("08 & 09 • Notes, PDF & Web Export", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = noteTitle, onValueChange = { noteTitle = it }, label = { Text("Document / Note Title") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = noteBody, onValueChange = { noteBody = it }, label = { Text("Content or HTML/JS draft") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    if (noteTitle.isNotBlank()) {
                                        onAddNote(noteTitle, noteBody)
                                        noteTitle = ""
                                        noteBody = ""
                                    }
                                }, modifier = Modifier.weight(1f)) { Text("Save Note") }
                                OutlinedButton(onClick = {
                                    onExportPdf(noteTitle.ifBlank { "MAX_AI_Document" }, noteBody.ifBlank { "Generated by MAX AI Ultimate" })
                                }) {
                                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(" PDF", color = TextPrimary)
                                }
                                OutlinedButton(onClick = {
                                    onExportHtml(noteTitle.ifBlank { "index.html" }, noteBody.ifBlank { "<html><body><h1>MAX AI Ultimate</h1></body></html>" })
                                }) { Text("HTML", color = TextPrimary) }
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

                // Module 15: Task Macros
                if (activeFilter in listOf("all", "task_macros")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("15 • Reusable Task Macros", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = macroName, onValueChange = { macroName = it }, label = { Text("Macro Name (e.g., Morning Focus)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = macroTrigger, onValueChange = { macroTrigger = it }, label = { Text("Trigger Phrase") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = {
                                if (macroName.isNotBlank()) {
                                    onAddMacro(macroName, macroTrigger.ifBlank { macroName }, "Battery check → Reminder → Companion greeting")
                                    macroName = ""
                                    macroTrigger = ""
                                }
                            }) { Text("Save Macro") }
                            macros.forEach { m ->
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${m.name} (\"${m.triggerPhrase}\")", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(m.stepsSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = { onDeleteMacro(m.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete macro", tint = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                // Module 18: AI Image Studio (gemini-nano-banana-2.1)
                if (activeFilter in listOf("all", "content_image")) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                            Text("18 • AI Image Generation Studio", style = MaterialTheme.typography.titleMedium, color = CyberPurple)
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

                // All 18 module quick-launch prompts
                item {
                    Text("Quick AI Launchers (All 18 Modules)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                items(AllCoreModules, key = { it.id }) { mod ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onSendPromptToChat(mod.sampleCommand) },
                        shape = RoundedCornerShape(14.dp),
                        color = androidx.compose.ui.graphics.Color(0xFF0E162E),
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
