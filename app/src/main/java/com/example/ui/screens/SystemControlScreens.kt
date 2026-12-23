package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.model.AssistantPreferences
import com.example.domain.model.BackgroundMode
import com.example.domain.model.GeminiModelOption
import com.example.services.CompatibilityHelper
import com.example.services.MaxAccessibilityService
import com.example.services.MaxNotificationListenerService
import com.example.ui.components.GlassCard
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.MaxScreenHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ApiTestState

@Composable
fun BackgroundControlScreen(
    preferences: AssistantPreferences,
    serviceRunning: Boolean,
    serviceModeLabel: String,
    onUpdateBackground: (Boolean, Boolean, Boolean, BackgroundMode) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val oem = remember { CompatibilityHelper.getOemGuidance() }
    val batteryUnrestricted = CompatibilityHelper.isBatteryOptimizationIgnored(context)
    val batteryPct = CompatibilityHelper.getBatteryPercent(context)

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Background Control",
                subtitle = "Authorized Foreground Service & WorkManager",
                onBack = onBack,
                trailing = {
                    StatusPill(label = if (serviceRunning) "RUNNING" else "STOPPED", active = serviceRunning)
                }
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), glowing = serviceRunning) {
                        Text("Actual Service Status: $serviceModeLabel", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Text("Battery: ${if (batteryPct >= 0) "$batteryPct%" else "Unknown"} • Optimization: ${if (batteryUnrestricted) "Unrestricted" else "Restricted"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Background Assistant", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Shows persistent notification while active", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Switch(
                                checked = preferences.backgroundEnabled,
                                onCheckedChange = {
                                    onUpdateBackground(it, preferences.voiceBackgroundEnabled, preferences.startAfterReboot, preferences.backgroundMode)
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = MaxVoid, checkedTrackColor = NeonCyan)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Voice Background Mode", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Never secretly records audio; requires mic permission", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Switch(
                                checked = preferences.voiceBackgroundEnabled,
                                onCheckedChange = {
                                    onUpdateBackground(preferences.backgroundEnabled, it, preferences.startAfterReboot, if (it) BackgroundMode.VOICE else BackgroundMode.NORMAL)
                                }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Start After Reboot", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Restores eligible WorkManager reminders on boot", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Switch(
                                checked = preferences.startAfterReboot,
                                onCheckedChange = {
                                    onUpdateBackground(preferences.backgroundEnabled, preferences.voiceBackgroundEnabled, it, preferences.backgroundMode)
                                }
                            )
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Background Modes (A–D)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        BackgroundMode.entries.forEach { mode ->
                            val selected = preferences.backgroundMode == mode
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable {
                                    onUpdateBackground(preferences.backgroundEnabled, preferences.voiceBackgroundEnabled, preferences.startAfterReboot, mode)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) CyberPurple.copy(alpha = 0.2f) else androidx.compose.ui.graphics.Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) CyberPurple else MaxBorderSubtle)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${mode.code}. ${mode.title}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(mode.description, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("${oem.brand} (${oem.skin}) Guidance", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Text(oem.instructions, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(onClick = { CompatibilityHelper.openBatteryOptimizationSettings(context) }) {
                            Text("Open Battery Settings", color = NeonCyan)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ApiConfigScreen(
    preferences: AssistantPreferences,
    hasRuntimeBackendToken: Boolean,
    apiTestState: ApiTestState,
    backendTestState: ApiTestState,
    onSelectModel: (GeminiModelOption) -> Unit,
    onSaveConfig: (String, String, String, String) -> Unit,
    onClearBackendToken: () -> Unit,
    onTestGemini: () -> Unit,
    onTestBackend: (String) -> Unit,
    onBack: () -> Unit
) {
    var voiceId by remember(preferences.elevenLabsVoiceId) { mutableStateOf(preferences.elevenLabsVoiceId) }
    var backendUrl by remember(preferences.backendBaseUrl) { mutableStateOf(preferences.backendBaseUrl) }
    var homeUrl by remember(preferences.homeAssistantUrl) { mutableStateOf(preferences.homeAssistantUrl) }
    var backendTokenInput by remember { mutableStateOf("") }

    val hasVoiceId = voiceId.trim().isNotBlank() && !voiceId.trim().startsWith("YOUR_")
    val hasBackendUrl = backendUrl.trim().startsWith("https://") && !backendUrl.trim().startsWith("YOUR_")

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "API Configuration",
                subtitle = "Secure Credential & Model Dashboard",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                        Text("Environment Secrets Status (Values Hidden)", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Spacer(modifier = Modifier.height(6.dp))
                        SecretStatusRow("MAX_BACKEND_URL", if (hasBackendUrl) "SET" else "MISSING", hasBackendUrl)
                        SecretStatusRow("MAX_BACKEND_TOKEN", if (hasRuntimeBackendToken) "SET" else "MISSING", hasRuntimeBackendToken)
                        SecretStatusRow("ELEVENLABS_VOICE_ID", if (hasVoiceId) "SET" else "MISSING", hasVoiceId)
                        SecretStatusRow("ELEVENLABS_API_KEY", "RENDER ONLY", false)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "No ElevenLabs API keys or backend tokens are embedded in this APK. Store ELEVENLABS_API_KEY and BACKEND_AUTH_TOKEN in Render environment variables. Enter your matching MAX_BACKEND_TOKEN below (encrypted in Android Keystore).",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                        Text("Gemini AI Brain (Keyless)", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Text("Authenticated securely via Firebase AI Logic & App Check. No GEMINI_API_KEY is stored inside the APK.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        GeminiModelOption.entries.forEach { option ->
                            val selected = preferences.selectedModel == option
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { onSelectModel(option) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NeonCyan.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) NeonCyan else MaxBorderSubtle)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(option.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("${option.modelId} • ${option.note}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onTestGemini,
                            enabled = apiTestState !is ApiTestState.Testing,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid)
                        ) { Text(if (apiTestState is ApiTestState.Testing) "Testing..." else "Test Gemini Connection") }
                        Spacer(modifier = Modifier.height(6.dp))
                        when (apiTestState) {
                            is ApiTestState.Success -> Text("OK: ${apiTestState.message}", style = MaterialTheme.typography.bodySmall, color = StatusOnline)
                            is ApiTestState.Error -> Text("Error: ${apiTestState.message}", style = MaterialTheme.typography.bodySmall, color = StatusError)
                            else -> Unit
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("ElevenLabs Voice & Render Backend Proxy", style = MaterialTheme.typography.titleMedium, color = CyberPurple)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = backendUrl,
                            onValueChange = { backendUrl = it },
                            label = { Text("MAX_BACKEND_URL (https://...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("backend_url_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = backendTokenInput,
                            onValueChange = { backendTokenInput = it },
                            label = {
                                Text(
                                    if (hasRuntimeBackendToken) {
                                        "MAX_BACKEND_TOKEN (leave blank to keep stored)"
                                    } else {
                                        "MAX_BACKEND_TOKEN (Keystore-encrypted)"
                                    }
                                )
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().testTag("backend_token_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = voiceId,
                            onValueChange = { voiceId = it },
                            label = { Text("ELEVENLABS_VOICE_ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("voice_id_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = homeUrl,
                            onValueChange = { homeUrl = it },
                            label = { Text("Home Assistant URL (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("home_assistant_url_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onSaveConfig(voiceId, backendUrl, homeUrl, backendTokenInput)
                                    backendTokenInput = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = TextPrimary),
                                modifier = Modifier.weight(1f).testTag("save_api_config_button")
                            ) { Text("Save") }
                            OutlinedButton(
                                onClick = { onTestBackend(backendUrl) },
                                enabled = backendTestState !is ApiTestState.Testing,
                                modifier = Modifier.weight(1f).testTag("verify_backend_button")
                            ) { Text(if (backendTestState is ApiTestState.Testing) "Checking..." else "Verify Backend", color = NeonCyan) }
                        }
                        if (hasRuntimeBackendToken) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onClearBackendToken,
                                modifier = Modifier.fillMaxWidth().testTag("clear_backend_token_button")
                            ) { Text("Clear Stored Backend Token", color = StatusError) }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        when (backendTestState) {
                            is ApiTestState.Success -> Text("OK: ${backendTestState.message}", style = MaterialTheme.typography.bodySmall, color = StatusOnline)
                            is ApiTestState.Error -> Text("Error: ${backendTestState.message}", style = MaterialTheme.typography.bodySmall, color = StatusError)
                            else -> Unit
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Rate Limiting & Secret Protection", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("• All ElevenLabs calls route strictly through the authenticated HTTPS proxy\n• Runtime MAX_BACKEND_TOKEN is AES-256-GCM encrypted in Android Keystore\n• Client limit: 20 Gemini req/min; backend enforces 45 req/min + Helmet + timing-safe Bearer auth\n• Private keys and tokens are never embedded in the APK or printed to logcat", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SecretStatusRow(name: String, badge: String, active: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        StatusPill(label = badge, active = active)
    }
}

private data class PermSpec(val title: String, val reason: String, val permission: String?, val settingsAction: String? = null)

@Composable
fun PermissionCenterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refreshKey += 1
    }

    val specs = remember(refreshKey) {
        buildList {
            add(PermSpec("Microphone", "Voice input only when explicitly activated", Manifest.permission.RECORD_AUDIO))
            add(PermSpec("Camera", "Photo capture & flashlight hardware access", Manifest.permission.CAMERA))
            add(PermSpec("Contacts", "Look up contacts when placing calls", Manifest.permission.READ_CONTACTS))
            add(PermSpec("Phone", "Place approved calls via dialer", Manifest.permission.CALL_PHONE))
            add(PermSpec("SMS", "Compose or send approved SMS messages", Manifest.permission.SEND_SMS))
            add(PermSpec("Location", "Nearby places & GPS navigation", Manifest.permission.ACCESS_FINE_LOCATION))
            add(PermSpec("Calendar", "Create reminders & events", Manifest.permission.WRITE_CALENDAR))
            if (Build.VERSION.SDK_INT >= 33) {
                add(PermSpec("Notifications", "Show reminders & background status", Manifest.permission.POST_NOTIFICATIONS))
            }
            add(PermSpec("Notification Listener", "Summarize authorized alerts", null, "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
            add(PermSpec("Accessibility", "Optional user-approved phone control", null, Settings.ACTION_ACCESSIBILITY_SETTINGS))
            add(PermSpec("Storage / Photos", "Zero-permission Photo Picker & SAF used", null))
        }
    }

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Permission Center",
                subtitle = "Least-privilege runtime permissions",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(specs) { spec ->
                    val granted = when {
                        spec.permission != null -> ContextCompat.checkSelfPermission(context, spec.permission) == PackageManager.PERMISSION_GRANTED
                        spec.title == "Notification Listener" -> MaxNotificationListenerService.isEnabled(context)
                        spec.title == "Accessibility" -> MaxAccessibilityService.isEnabledInSettings(context)
                        else -> true
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(spec.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(spec.reason, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            if (granted) {
                                StatusPill(label = "GRANTED", active = true)
                            } else {
                                OutlinedButton(onClick = {
                                    if (spec.permission != null) {
                                        launcher.launch(spec.permission)
                                    } else if (spec.settingsAction != null) {
                                        runCatching {
                                            context.startActivity(Intent(spec.settingsAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        }
                                    }
                                }) { Text("Grant", color = NeonCyan) }
                            }
                        }
                    }
                }
            }
        }
    }
}
