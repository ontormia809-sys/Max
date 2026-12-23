package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.AssistantPreferences
import com.example.domain.model.DiagnosticItem
import com.example.domain.model.DiagnosticStatus
import com.example.domain.model.EmotionalProfile
import com.example.domain.model.InteractionMode
import com.example.domain.model.PersonalityPreset
import com.example.domain.model.ResponseLength
import com.example.domain.model.VoiceEmotionStyle
import com.example.ui.components.GlassCard
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.MaxScreenHeader
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmotionalSettingsScreen(
    profile: EmotionalProfile,
    onUpdateProfile: (EmotionalProfile) -> Unit,
    onOpenPersonalities: () -> Unit,
    onBack: () -> Unit
) {
    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Emotional Intelligence",
                subtitle = "Active: ${profile.activePersonality.title}",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Companion Mode", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Switch(checked = profile.companionModeEnabled, onCheckedChange = { onUpdateProfile(profile.copy(companionModeEnabled = it)) }, colors = SwitchDefaults.colors(checkedThumbColor = MaxVoid, checkedTrackColor = NeonCyan))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Emotional Memory", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Switch(checked = profile.emotionalMemoryEnabled, onCheckedChange = { onUpdateProfile(profile.copy(emotionalMemoryEnabled = it)) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Daily Check-in", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Switch(checked = profile.dailyCheckInEnabled, onCheckedChange = { onUpdateProfile(profile.copy(dailyCheckInEnabled = it)) })
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(onClick = onOpenPersonalities, modifier = Modifier.fillMaxWidth()) {
                            Text("Switch Personality (${profile.activePersonality.title})", color = NeonCyan)
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        TraitSlider("Warmth", profile.warmth) { onUpdateProfile(profile.copy(warmth = it)) }
                        TraitSlider("Empathy", profile.empathy) { onUpdateProfile(profile.copy(empathy = it)) }
                        TraitSlider("Humor", profile.humor) { onUpdateProfile(profile.copy(humor = it)) }
                        TraitSlider("Formality", profile.formality) { onUpdateProfile(profile.copy(formality = it)) }
                        TraitSlider("Enthusiasm", profile.enthusiasm) { onUpdateProfile(profile.copy(enthusiasm = it)) }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Response Length", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResponseLength.entries.forEach { len ->
                                val selected = profile.responseLength == len
                                Surface(
                                    modifier = Modifier.weight(1f).clickable { onUpdateProfile(profile.copy(responseLength = len)) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) NeonCyan.copy(alpha = 0.2f) else androidx.compose.ui.graphics.Color.Transparent,
                                    border = BorderStroke(1.dp, if (selected) NeonCyan else MaxBorderSubtle)
                                ) {
                                    Text(len.label, modifier = Modifier.padding(vertical = 8.dp).padding(horizontal = 6.dp), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Voice Expression", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VoiceEmotionStyle.entries.forEach { style ->
                                val selected = profile.voiceStyle == style
                                Surface(
                                    modifier = Modifier.clickable { onUpdateProfile(profile.copy(voiceStyle = style)) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) CyberPurple.copy(alpha = 0.25f) else androidx.compose.ui.graphics.Color.Transparent,
                                    border = BorderStroke(1.dp, if (selected) CyberPurple else MaxBorderSubtle)
                                ) {
                                    Text(style.label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TraitSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
        )
    }
}

@Composable
fun PersonalitiesScreen(
    profile: EmotionalProfile,
    onSelectPreset: (PersonalityPreset) -> Unit,
    onSaveCustom: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var customName by remember(profile.customName) { mutableStateOf(profile.customName) }
    var customInst by remember(profile.customInstructions) { mutableStateOf(profile.customInstructions) }

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Personalities",
                subtitle = "10 Selectable AI Personas",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(PersonalityPreset.entries, key = { it.id }) { preset ->
                    val selected = profile.activePersonality == preset
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        glowing = selected,
                        onClick = { onSelectPreset(preset) }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.title, style = MaterialTheme.typography.titleMedium, color = if (selected) NeonCyan else TextPrimary)
                                Text(preset.bengaliTitle, style = MaterialTheme.typography.bodySmall, color = CyberPurple)
                                Text(preset.tagline, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            if (selected) {
                                Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = StatusOnline)
                            }
                        }
                    }
                }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Custom Personality Builder", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = customName, onValueChange = { customName = it }, label = { Text("Persona Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(value = customInst, onValueChange = { customInst = it }, label = { Text("Tone & Style Instructions") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { onSaveCustom(customName, customInst) }) { Text("Save Custom Persona") }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    preferences: AssistantPreferences,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetMode: (InteractionMode) -> Unit,
    onOpenRoute: (String) -> Unit,
    onClearAllData: () -> Unit,
    onBack: () -> Unit
) {
    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Settings",
                subtitle = "MAX AI Ultimate Control Center",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Language", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = preferences.language == lang
                                Surface(
                                    modifier = Modifier.weight(1f).clickable { onSetLanguage(lang) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) NeonCyan.copy(alpha = 0.2f) else androidx.compose.ui.graphics.Color.Transparent,
                                    border = BorderStroke(1.dp, if (selected) NeonCyan else MaxBorderSubtle)
                                ) {
                                    Text(lang.nativeName, modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                }
                            }
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Interaction Mode", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        InteractionMode.entries.forEach { mode ->
                            val selected = preferences.interactionMode == mode
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onSetMode(mode) }.padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(mode.label, style = MaterialTheme.typography.bodyMedium, color = if (selected) NeonCyan else TextPrimary)
                                if (selected) Text("Active", style = MaterialTheme.typography.labelSmall, color = StatusOnline)
                            }
                        }
                    }
                }

                val links = listOf(
                    "api_config" to "API Configuration & Model Selector",
                    "background" to "Background Control & OEM Guidance",
                    "permissions" to "Permission Center",
                    "emotional" to "Emotional Intelligence Lab",
                    "personalities" to "Personalities (10 Personas)",
                    "memory" to "Long-Term Memory Manager",
                    "history" to "Conversation History",
                    "diagnostics" to "System Diagnostics & Compatibility"
                )
                items(links) { (route, label) ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenRoute(route) }) {
                        Text(label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Data & Privacy", style = MaterialTheme.typography.titleMedium, color = StatusError)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onClearAllData,
                            colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = TextPrimary)
                        ) { Text("Delete All Local Data") }
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticsScreen(
    items: List<DiagnosticItem>,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Diagnostics",
                subtitle = "Live Device, AI & Service Health",
                onBack = onBack,
                trailing = {
                    OutlinedButton(onClick = onRefresh) { Text("Refresh", color = NeonCyan) }
                }
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items) { item ->
                    val statusColor = when (item.status) {
                        DiagnosticStatus.OK -> StatusOnline
                        DiagnosticStatus.WARN -> StatusWarning
                        DiagnosticStatus.INFO -> NeonCyan
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(item.value, style = MaterialTheme.typography.labelMedium, color = statusColor)
                        }
                        if (item.detail.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
