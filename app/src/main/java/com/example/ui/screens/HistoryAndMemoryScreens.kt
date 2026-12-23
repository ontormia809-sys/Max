package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.local.ConversationEntity
import com.example.data.local.MemoryEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.MaxScreenHeader
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    conversations: List<ConversationEntity>,
    onOpenConversation: (Long) -> Unit,
    onNewChat: () -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onBack: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(conversations, search) {
        if (search.isBlank()) conversations
        else conversations.filter { it.title.contains(search, ignoreCase = true) }
    }
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Conversation History",
                subtitle = "${conversations.size} saved locally in Room",
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onNewChat) {
                        Icon(Icons.Filled.Add, contentDescription = "New chat", tint = NeonCyan)
                    }
                }
            )
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search conversations") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (filtered.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("No conversations yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Start a chat with MAX AI in Bengali, English, or Hindi.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { conv ->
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(conv.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("${conv.languageCode.uppercase()} • ${fmt.format(Date(conv.updatedAt))}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                IconButton(onClick = { onDeleteConversation(conv.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete conversation", tint = TextSecondary)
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
fun MemoryScreen(
    memories: List<MemoryEntity>,
    onAddMemory: (String, String, String) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onBack: () -> Unit
) {
    var category by remember { mutableStateOf("preference") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val categories = listOf("preference", "goal", "context", "reminder")

    MaxGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MaxScreenHeader(
                title = "Long-Term Memory",
                subtitle = "100% local & user-approved",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                        Text("Add Approved Memory", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Text("MAX AI never builds secret psychological profiles.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { cat ->
                                val selected = cat == category
                                Surface(
                                    modifier = Modifier.clickable { category = cat },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) CyberPurple.copy(alpha = 0.25f) else androidx.compose.ui.graphics.Color.Transparent,
                                    border = BorderStroke(1.dp, if (selected) CyberPurple else MaxBorderSubtle)
                                ) {
                                    Text(cat, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g., Language Preference)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Details") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (title.isNotBlank() && content.isNotBlank()) {
                                    onAddMemory(category, title, content)
                                    title = ""
                                    content = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid)
                        ) { Text("Save Memory") }
                    }
                }

                if (memories.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Psychology, contentDescription = null, tint = CyberPurple)
                                Text("No memories saved yet. Add preferences or goals you want MAX AI to remember.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                } else {
                    items(memories, key = { it.id }) { mem ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mem.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = CyberPurple)
                                    Text(mem.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(mem.content, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                IconButton(onClick = { onDeleteMemory(mem.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete memory", tint = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
