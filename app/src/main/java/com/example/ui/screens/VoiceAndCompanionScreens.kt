package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.voice.PlaybackState
import com.example.domain.model.AssistantPreferences
import com.example.domain.model.EmotionalProfile
import com.example.domain.model.InteractionMode
import com.example.domain.model.VoiceEmotionStyle
import com.example.ui.components.GlassCard
import com.example.ui.components.HolographicOrb
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.MaxScreenHeader
import com.example.ui.components.NeuralWaveform
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceAssistantScreen(
    preferences: AssistantPreferences,
    isListening: Boolean,
    audioLevel: Float,
    playbackState: PlaybackState,
    voiceProvider: String,
    voiceError: String?,
    onSetMode: (InteractionMode) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetVoiceStyle: (VoiceEmotionStyle) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onTestSpeak: (String) -> Unit,
    onPauseResume: () -> Unit,
    onStopSpeak: () -> Unit,
    onBack: () -> Unit
) {
    var transcriptPreview by remember { mutableStateOf("Tap the microphone to speak in বাংলা, English, or हिन्दी.") }

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Voice Assistant",
                subtitle = "Provider: $voiceProvider",
                onBack = onBack
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HolographicOrb(
                    size = 196.dp,
                    isListening = isListening,
                    isSpeaking = playbackState == PlaybackState.PLAYING,
                    audioLevel = audioLevel,
                    onClick = { if (isListening) onStopListening() else onStartListening() }
                )
                Spacer(modifier = Modifier.height(10.dp))
                NeuralWaveform(
                    active = isListening || playbackState == PlaybackState.PLAYING,
                    audioLevel = audioLevel,
                    barColor = if (isListening) CyberMagenta else if (playbackState == PlaybackState.PLAYING) StatusOnline else NeonCyan
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = when {
                        isListening -> "Listening..."
                        playbackState == PlaybackState.SYNTHESIZING -> "Synthesizing voice..."
                        playbackState == PlaybackState.PLAYING -> "Speaking..."
                        playbackState == PlaybackState.PAUSED -> "Paused"
                        else -> transcriptPreview
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                if (!voiceError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(voiceError, style = MaterialTheme.typography.bodySmall, color = CyberMagenta)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { if (isListening) onStopListening() else onStartListening() },
                        shape = CircleShape,
                        color = if (isListening) CyberMagenta else NeonCyan,
                        modifier = Modifier.testTag("voice_mic_primary")
                    ) {
                        Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = if (isListening) "Stop listening" else "Start listening",
                                tint = MaxVoid,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    IconButton(onClick = onPauseResume) {
                        Icon(
                            if (playbackState == PlaybackState.PLAYING) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Pause or resume",
                            tint = NeonCyan
                        )
                    }
                    IconButton(onClick = onStopSpeak) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop playback", tint = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Interaction Mode", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    InteractionMode.entries.forEach { mode ->
                        val selected = preferences.interactionMode == mode
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { onSetMode(mode) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) NeonCyan.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent,
                            border = BorderStroke(1.dp, if (selected) NeonCyan else MaxBorderSubtle)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(mode.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(mode.subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Speech Speed (${"%.2f".format(preferences.voiceSpeed)}x)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Slider(
                        value = preferences.voiceSpeed,
                        onValueChange = onSetSpeed,
                        valueRange = 0.7f..1.3f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Emotional Voice Delivery", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoiceEmotionStyle.entries.forEach { style ->
                            val selected = preferences.emotionalProfile.voiceStyle == style
                            Surface(
                                modifier = Modifier.clickable { onSetVoiceStyle(style) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) CyberPurple.copy(alpha = 0.25f) else androidx.compose.ui.graphics.Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) CyberPurple else MaxBorderSubtle)
                            ) {
                                Text(style.label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onTestSpeak("আমি তোমার সঙ্গে কথা বলার জন্য প্রস্তুত! আজ তোমার দিনটা কেমন যাচ্ছে?") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = TextPrimary)
                    ) { Text("Test Bengali Voice Sample") }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun CompanionModeScreen(
    profile: EmotionalProfile,
    onUpdateProfile: (EmotionalProfile) -> Unit,
    onStartCompanionChat: (String) -> Unit,
    onOpenEmotionalSettings: () -> Unit,
    onOpenPersonalities: () -> Unit,
    onBack: () -> Unit
) {
    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Companion Mode",
                subtitle = "Active Persona: ${profile.activePersonality.title}",
                onBack = onBack
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_companion_aura),
                        contentDescription = "Companion Aura",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Text(profile.activePersonality.bengaliTitle, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                        Text(profile.activePersonality.tagline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), glowing = profile.companionModeEnabled) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Companion Mode", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Extra warm, encouraging tone & session continuity", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = profile.companionModeEnabled,
                            onCheckedChange = { onUpdateProfile(profile.copy(companionModeEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaxVoid, checkedTrackColor = NeonCyan)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Friendly Check-in", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Scheduled gentle check-in notification via WorkManager", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = profile.dailyCheckInEnabled,
                            onCheckedChange = { onUpdateProfile(profile.copy(dailyCheckInEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaxVoid, checkedTrackColor = CyberPurple)
                        )
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Start a Warm Conversation", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    val starters = listOf(
                        "তুমি কেমন আছো?",
                        "আজ আমার মনটা খুব খারাপ।",
                        "আজ আমি পরীক্ষায় ভালো করেছি!",
                        "একটা জোক বলো।",
                        "Help me stay motivated for my goals today."
                    )
                    starters.forEach { starter ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onStartCompanionChat(starter) },
                            shape = RoundedCornerShape(14.dp),
                            color = CyberPurple.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, CyberPurple.copy(alpha = 0.4f))
                        ) {
                            Text(starter, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenPersonalities,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = TextPrimary)
                    ) { Text("10 Personas") }
                    Button(
                        onClick = onOpenEmotionalSettings,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid)
                    ) { Text("Emotion Lab") }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Transparency Notice: MAX AI simulates empathetic conversation using AI. It does not possess real human feelings or consciousness and respects healthy personal boundaries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
