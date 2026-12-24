package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.MessageEntity
import com.example.domain.model.EmotionSignal
import com.example.domain.model.PendingToolAction
import com.example.ui.components.AssistantComposerBar
import com.example.ui.components.GlassCard
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.MaxScreenHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    messages: List<MessageEntity>,
    streamingReply: String,
    isGenerating: Boolean,
    isOnline: Boolean,
    isListening: Boolean,
    chatError: String?,
    attachedImage: Bitmap?,
    pendingTool: PendingToolAction?,
    isCompanion: Boolean = false,
    onSend: (String) -> Unit,
    onNewChat: () -> Unit,
    onAttachImage: (android.net.Uri) -> Unit,
    onClearImage: () -> Unit,
    onMicClick: () -> Unit,
    onSpeakText: (String) -> Unit,
    onConfirmTool: () -> Unit,
    onDismissTool: () -> Unit,
    onCorrectEmotion: (Long, EmotionSignal) -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var correctionTargetId by remember { mutableStateOf<Long?>(null) }
    val listState = rememberLazyListState()

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAttachImage(uri) }

    LaunchedEffect(messages.size, streamingReply) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (correctionTargetId != null) {
        AlertDialog(
            onDismissRequest = { correctionTargetId = null },
            containerColor = MaxSurfaceElevated,
            title = { Text("Adjust Tone Interpretation", color = TextPrimary) },
            text = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EmotionSignal.entries.forEach { signal ->
                        Surface(
                            modifier = Modifier.clickable {
                                correctionTargetId?.let { id -> onCorrectEmotion(id, signal) }
                                correctionTargetId = null
                            },
                            color = NeonCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
                        ) {
                            Text(
                                "${signal.label} (${signal.bengaliLabel})",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { correctionTargetId = null }) { Text("Close", color = NeonCyan) }
            }
        )
    }

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = if (isCompanion) "Companion Chat" else "MAX AI Chat",
                subtitle = "বাংলা • English • हिन्दी • Auto-detect",
                onBack = onBack,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(label = if (isOnline) "ONLINE" else "OFFLINE", active = isOnline)
                        IconButton(onClick = onNewChat, modifier = Modifier.testTag("new_chat_button")) {
                            Icon(Icons.Filled.Add, contentDescription = "New Chat", tint = NeonCyan)
                        }
                    }
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && streamingReply.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Start a natural conversation", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(modifier = Modifier.height(6.dp))
                            val starters = listOf(
                                "আজ আমার মনটা খুব খারাপ।",
                                "আজ আমি পরীক্ষায় ভালো করেছি!",
                                "Explain Pythagoras theorem",
                                "Turn on flashlight",
                                "Set alarm for 7 AM",
                                "একটা জোক বলো।"
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                starters.forEach { prompt ->
                                    Surface(
                                        modifier = Modifier.clickable { onSend(prompt) },
                                        color = CyberPurple.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, CyberPurple.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            prompt,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 18.dp
                            ),
                            color = if (isUser) NeonCyan.copy(alpha = 0.18f) else MaxSurfaceElevated.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, if (isUser) NeonCyan.copy(alpha = 0.5f) else MaxBorderSubtle)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (!msg.toolSummary.isNullOrBlank()) {
                                    Text(
                                        "Tool: ${msg.toolSummary}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                                Text(msg.content, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val displayEmotion = msg.userCorrectedEmotion ?: msg.emotionTag
                                    if (!displayEmotion.isNullOrBlank()) {
                                        Surface(
                                            modifier = Modifier
                                                .let {
                                                    if (isUser) {
                                                        it.clickable { correctionTargetId = msg.id }
                                                    } else it
                                                },
                                            color = CyberPurple.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                if (isUser) "Tone: $displayEmotion • Tap to edit" else displayEmotion,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    if (!isUser) {
                                        IconButton(
                                            onClick = { onSpeakText(msg.content) },
                                            modifier = Modifier.testTag("speak_msg_${msg.id}")
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Speak reply",
                                                tint = NeonCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isGenerating || streamingReply.isNotEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.widthIn(max = 310.dp), glowing = true) {
                            if (streamingReply.isNotEmpty()) {
                                Text(streamingReply, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonCyan, strokeWidth = 2.dp)
                                    Text("Thinking...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                        }
                    }
                }

                if (pendingTool != null) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                            Text("Confirm Action: ${pendingTool.title}", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Text(pendingTool.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onConfirmTool,
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid),
                                    modifier = Modifier.testTag("confirm_tool_button")
                                ) { Text("Confirm") }
                                OutlinedButton(onClick = onDismissTool) { Text("Cancel", color = TextPrimary) }
                            }
                        }
                    }
                }

                if (!chatError.isNullOrBlank()) {
                    item {
                        Surface(
                            color = StatusError.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(chatError, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f))
                                IconButton(onClick = onDismissError) {
                                    Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            if (attachedImage != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = attachedImage.asImageBitmap(),
                        contentDescription = "Attached preview",
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Image attached for Gemini Vision", style = MaterialTheme.typography.bodySmall, color = NeonCyan, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClearImage) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove image", tint = TextSecondary)
                    }
                }
            }

            AssistantComposerBar(
                value = input,
                onValueChange = { input = it },
                onSend = {
                    if (input.isNotBlank() || attachedImage != null) {
                        onSend(input)
                        input = ""
                    }
                },
                onAttachClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onMicClick = onMicClick,
                onSpeakerClick = {
                    messages.lastOrNull { it.role == "assistant" }?.let { onSpeakText(it.content) }
                },
                isListening = isListening,
                isGenerating = isGenerating,
                hasAttachment = attachedImage != null,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
