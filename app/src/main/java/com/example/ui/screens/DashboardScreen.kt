package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ConversationEntity
import com.example.domain.model.AllCoreModules
import com.example.domain.model.AssistantPreferences
import com.example.domain.model.CoreModuleInfo
import com.example.ui.components.AssistantComposerBar
import com.example.ui.components.GlassCard
import com.example.ui.components.HolographicOrb
import com.example.ui.components.MaxBrandMark
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.NeuralWaveform
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun moduleIcon(id: String): ImageVector = when (id) {
    "calls_sms" -> Icons.Filled.Call
    "whatsapp" -> Icons.AutoMirrored.Filled.Chat
    "music_video" -> Icons.Filled.MusicNote
    "phone_control" -> Icons.Filled.PhoneAndroid
    "screen_camera" -> Icons.Filled.CameraAlt
    "alarms_reminders" -> Icons.Filled.Alarm
    "notifications" -> Icons.Filled.Notifications
    "files_docs" -> Icons.Filled.Description
    "coding_web" -> Icons.Filled.Code
    "knowledge_live" -> Icons.Filled.Public
    "location_maps" -> Icons.Filled.LocationOn
    "smart_home" -> Icons.Filled.Home
    "memory" -> Icons.Filled.Memory
    "study_mode" -> Icons.Filled.School
    "task_macros" -> Icons.Filled.PlayArrow
    "personas_voice" -> Icons.Filled.Psychology
    "system_settings" -> Icons.Filled.Tune
    else -> Icons.Filled.AutoAwesome
}

@Composable
fun DashboardScreen(
    preferences: AssistantPreferences,
    isOnline: Boolean,
    isListening: Boolean,
    isGenerating: Boolean,
    hasAttachment: Boolean,
    recentConversations: List<ConversationEntity>,
    onQuickSend: (String) -> Unit,
    onAttachImage: (android.net.Uri) -> Unit,
    onMicClick: () -> Unit,
    onSpeakerClick: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenCompanion: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenConversation: (Long) -> Unit,
    onOpenModule: (CoreModuleInfo) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAttachImage(uri) }

    MaxGradientBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header bar with MAX AI logo, connection status, and settings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MaxBrandMark(size = 40.dp)
                        Column {
                            Text("MAX AI Ultimate", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                "${preferences.emotionalProfile.activePersonality.title} • ${preferences.interactionMode.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill(label = if (isOnline) "ONLINE" else "OFFLINE", active = isOnline)
                        IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("dashboard_settings_button")) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = TextPrimary)
                        }
                    }
                }
            }

            // Hero Holographic 3D Orb & Waveform
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowing = true,
                    onClick = onOpenVoice
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HolographicOrb(
                            size = 152.dp,
                            isActive = isGenerating,
                            isListening = isListening,
                            onClick = onOpenVoice
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when (preferences.language.code) {
                                "bn" -> "আজ কীভাবে সাহায্য করতে পারি?"
                                "hi" -> "आज मैं आपकी कैसे मदद करूँ?"
                                else -> "How can I help you today?"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        NeuralWaveform(active = isListening || isGenerating, modifier = Modifier.padding(horizontal = 24.dp))
                    }
                }
            }

            // Input Composer Bar (text + attach + mic + speaker + send)
            item {
                AssistantComposerBar(
                    value = input,
                    onValueChange = { input = it },
                    onSend = {
                        if (input.isNotBlank() || hasAttachment) {
                            onQuickSend(input)
                            input = ""
                            onOpenChat()
                        }
                    },
                    onAttachClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onMicClick = onMicClick,
                    onSpeakerClick = onSpeakerClick,
                    isListening = isListening,
                    isGenerating = isGenerating,
                    hasAttachment = hasAttachment
                )
            }

            // Companion Mode Shortcut Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("companion_shortcut_card"),
                    glowing = preferences.emotionalProfile.companionModeEnabled,
                    onClick = onOpenCompanion
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_companion_aura),
                            contentDescription = "Companion Mode",
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = CyberPurple, modifier = Modifier.size(16.dp))
                                Text("Companion Mode", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            Text(
                                "Warm Bengali/English empathetic chats, goals & optional daily check-ins.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Recent Conversations
            if (recentConversations.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Conversations", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "See all",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            modifier = Modifier.clickable(onClick = onOpenHistory).padding(8.dp)
                        )
                    }
                }
                items(recentConversations.take(3), key = { it.id }) { conv ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenConversation(conv.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                if (conv.isCompanionSession) Icons.Filled.Favorite else Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = if (conv.isCompanionSession) CyberPurple else NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                conv.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 18 Core Module Cards header
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("18 Core Modules", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("Tap any module", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }

            // 2-column grid of all 18 Core Modules
            val pairs = AllCoreModules.chunked(2)
            items(pairs) { rowModules ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowModules.forEach { mod ->
                        ModuleGridCard(
                            module = mod,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenModule(mod) }
                        )
                    }
                    if (rowModules.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ModuleGridCard(
    module: CoreModuleInfo,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier.testTag("module_card_${module.id}"),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = NeonCyan.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f))
            ) {
                Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = moduleIcon(module.id),
                        contentDescription = module.title,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = "%02d".format(module.number),
                style = MaterialTheme.typography.labelSmall,
                color = CyberPurple
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = module.title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = module.bengaliTitle,
            style = MaterialTheme.typography.bodySmall,
            color = ElectricBlue,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = module.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (module.offlineReady) "OFFLINE + ONLINE" else "ONLINE",
            style = MaterialTheme.typography.labelSmall,
            color = if (module.offlineReady) StatusOnline else TextSecondary
        )
    }
}
