package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ConversationEntity
import com.example.domain.model.AllCoreModules
import com.example.domain.model.AssistantPreferences
import com.example.domain.model.CoreModuleInfo
import com.example.services.CompatibilityHelper
import com.example.ui.components.AssistantComposerBar
import com.example.ui.components.GlassCard
import com.example.ui.components.HolographicOrb
import com.example.ui.components.MaxBrandMark
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.NeuralWaveform
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxDeepNavy
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Calendar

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

private fun moduleAccent(id: String): Color = when (id) {
    "calls_sms", "location_maps", "knowledge_live" -> ElectricBlue
    "whatsapp", "notifications", "smart_home" -> StatusOnline
    "music_video", "content_image", "personas_voice", "alarms_reminders" -> CyberPurple
    "screen_camera", "memory", "study_mode" -> CyberMagenta
    "system_settings", "task_macros" -> StatusWarning
    else -> NeonCyan
}

private data class QuickTileAction(
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val command: String
)

private enum class HomeModuleCategory(val label: String, val ids: Set<String>?) {
    ALL("All 18", null),
    COMMS("Comms", setOf("calls_sms", "whatsapp", "notifications", "personas_voice")),
    DEVICE("Device", setOf("phone_control", "screen_camera", "alarms_reminders", "system_settings", "smart_home", "location_maps", "task_macros")),
    AI_CREATE("AI & Create", setOf("music_video", "files_docs", "coding_web", "knowledge_live", "memory", "study_mode", "content_image"))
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
    var visible by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(HomeModuleCategory.ALL) }
    val context = LocalContext.current
    val batteryPct = remember { CompatibilityHelper.getBatteryPercent(context) }

    LaunchedEffect(Unit) { visible = true }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAttachImage(uri) }

    val timeGreeting = remember(preferences.language.code) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (preferences.language.code) {
            "bn" -> when {
                hour < 12 -> "শুভ সকাল"
                hour < 17 -> "শুভ দুপুর"
                hour < 21 -> "শুভ সন্ধ্যা"
                else -> "শুভ রাত্রি"
            }
            "hi" -> when {
                hour < 12 -> "सुप्रभात"
                hour < 17 -> "नमस्कार"
                else -> "शुभ संध्या"
            }
            else -> when {
                hour < 12 -> "Good Morning"
                hour < 17 -> "Good Afternoon"
                hour < 21 -> "Good Evening"
                else -> "Good Night"
            }
        }
    }

    val quickTiles = remember {
        listOf(
            QuickTileAction("Torch", Icons.Filled.FlashlightOn, StatusWarning, "Turn on flashlight"),
            QuickTileAction("Silent", Icons.Filled.VolumeOff, CyberMagenta, "Put the phone on silent"),
            QuickTileAction("Music", Icons.Filled.MusicNote, CyberPurple, "Play some music"),
            QuickTileAction("Screen", Icons.Filled.CameraAlt, NeonCyanSoft, "What's on my screen?"),
            QuickTileAction("Study", Icons.Filled.School, StatusOnline, "Explain Pythagoras theorem"),
            QuickTileAction("News", Icons.Filled.Public, ElectricBlue, "What's today's news?"),
            QuickTileAction("Alarm", Icons.Filled.Alarm, NeonCyan, "Set alarm for 7 AM"),
            QuickTileAction("Sleep", Icons.Filled.Bedtime, CyberPurple, "Go to sleep")
        )
    }

    val filteredModules = remember(selectedCategory) {
        val ids = selectedCategory.ids
        if (ids == null) AllCoreModules else AllCoreModules.filter { it.id in ids }
    }

    val titleGradient = Brush.horizontalGradient(listOf(NeonCyan, ElectricBlue, CyberPurple))

    MaxGradientBackground(showGrid = true) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Minimal Razor-Sharp Luxury Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        MaxBrandMark(size = 40.dp)
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(brush = titleGradient, fontWeight = FontWeight.ExtraBold)) {
                                        append("MAX AI")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp,
                                            letterSpacing = 2.2.sp
                                        )
                                    ) {
                                        append("  ULTIMATE")
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "$timeGreeting • ${preferences.emotionalProfile.activePersonality.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(label = if (isOnline) "LIVE" else "OFFLINE", active = isOnline)
                        Surface(
                            shape = CircleShape,
                            color = MaxSurfaceElevated.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, MaxBorderSubtle)
                        ) {
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("dashboard_settings_button")
                            ) {
                                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = TextPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // 2. Full-Bleed Floating Holographic Orb Stage (No boxy rectangle!)
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically { it / 6 }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clickable(onClick = onOpenVoice),
                            contentAlignment = Alignment.Center
                        ) {
                            // Subtle deep-space concentric HUD rings behind orb
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val c = Offset(size.width / 2f, size.height / 2f)
                                val baseR = minOf(size.width, size.height) * 0.42f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            NeonCyan.copy(alpha = 0.22f),
                                            CyberPurple.copy(alpha = 0.10f),
                                            Color.Transparent
                                        ),
                                        center = c,
                                        radius = baseR * 1.9f
                                    ),
                                    radius = baseR * 1.9f,
                                    center = c
                                )
                                drawCircle(
                                    color = NeonCyan.copy(alpha = 0.10f),
                                    radius = baseR * 1.24f,
                                    center = c,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                )
                                drawCircle(
                                    color = CyberPurple.copy(alpha = 0.10f),
                                    radius = baseR * 1.48f,
                                    center = c,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                )
                            }

                            HolographicOrb(
                                size = 188.dp,
                                isActive = isGenerating,
                                isListening = isListening,
                                onClick = onOpenVoice
                            )
                        }

                        // Headline & Live Status
                        Text(
                            text = when (preferences.language.code) {
                                "bn" -> "আজ কীভাবে সাহায্য করতে পারি?"
                                "hi" -> "आज मैं आपकी कैसे मदद करूँ?"
                                else -> "How can I elevate your day?"
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp
                            ),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        NeuralWaveform(
                            active = isListening || isGenerating,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 42.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Primary Floating Action Row (Talk to MAX + Open Chat)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1.25f)
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(listOf(NeonCyan, ElectricBlue))
                                    )
                                    .clickable(onClick = onMicClick)
                                    .testTag("hero_voice_button"),
                                color = Color.Transparent,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Mic,
                                        contentDescription = null,
                                        tint = MaxVoid,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (isListening) "Listening..." else "Talk to MAX",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaxVoid,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenChat)
                                    .testTag("hero_chat_button"),
                                color = MaxSurfaceElevated.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        "Open Chat",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Unified Frosted Glass Telemetry Dock with Hairline Dividers
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaxDeepNavy.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, MaxBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DockMetric(
                                    icon = Icons.Filled.BatteryChargingFull,
                                    label = "Battery",
                                    value = if (batteryPct >= 0) "$batteryPct%" else "—",
                                    accent = StatusOnline,
                                    modifier = Modifier.weight(1f)
                                )
                                DockDivider()
                                DockMetric(
                                    icon = Icons.Filled.Language,
                                    label = "Language",
                                    value = preferences.language.nativeName,
                                    accent = NeonCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                DockDivider()
                                DockMetric(
                                    icon = Icons.Filled.AutoAwesome,
                                    label = "Engine",
                                    value = if (preferences.selectedModel.modelId.contains("hydrogen")) "Gemini 4" else "Flash",
                                    accent = CyberPurple,
                                    modifier = Modifier.weight(1f)
                                )
                                DockDivider()
                                DockMetric(
                                    icon = Icons.Filled.Tune,
                                    label = "Suite",
                                    value = "18 Tools",
                                    accent = ElectricBlue,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Sleek Command Input Capsule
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

            // 4. Luxury Icon-Tile Quick Actions
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(quickTiles) { tile ->
                        Surface(
                            modifier = Modifier
                                .width(78.dp)
                                .heightIn(min = 78.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    onQuickSend(tile.command)
                                    onOpenChat()
                                }
                                .testTag("quick_chip_${tile.label.lowercase()}"),
                            shape = RoundedCornerShape(18.dp),
                            color = MaxDeepNavy.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, tile.accent.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(tile.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(tile.icon, contentDescription = tile.label, tint = tile.accent, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    tile.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 5. Full-Bleed Scrim Companion Mode Spotlight Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(
                            BorderStroke(
                                1.2.dp,
                                Brush.linearGradient(listOf(CyberPurple.copy(alpha = 0.85f), NeonCyan.copy(alpha = 0.65f)))
                            ),
                            RoundedCornerShape(22.dp)
                        )
                        .clickable(onClick = onOpenCompanion)
                        .testTag("companion_shortcut_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_companion_aura),
                        contentDescription = "Companion Mode",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaxVoid.copy(alpha = 0.92f),
                                        MaxDeepNavy.copy(alpha = 0.72f),
                                        CyberPurple.copy(alpha = 0.28f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = CyberMagenta, modifier = Modifier.size(16.dp))
                                Text(
                                    if (preferences.emotionalProfile.companionModeEnabled) "COMPANION ACTIVE" else "COMPANION MODE",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                                    color = NeonCyanSoft,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Always here to listen",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Warm বাংলা, English & हिन्दी empathetic conversations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = NeonCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                        ) {
                            Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.ChevronRight, contentDescription = "Open Companion", tint = NeonCyan)
                            }
                        }
                    }
                }
            }

            // 6. Recent Conversations
            if (recentConversations.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Chats", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenHistory)
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("See all", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                        }
                    }
                }
                items(recentConversations.take(3), key = { it.id }) { conv ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenConversation(conv.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background((if (conv.isCompanionSession) CyberPurple else NeonCyan).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (conv.isCompanionSession) Icons.Filled.Favorite else Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    tint = if (conv.isCompanionSession) CyberPurple else NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                conv.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // 7. 18 Core Features Section Header + Category Tabs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(brush = titleGradient, fontWeight = FontWeight.ExtraBold)) {
                                        append("18 Core Features")
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text("Voice & Action Suite • Android OS Ecosystem", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HomeModuleCategory.entries) { cat ->
                            val selected = cat == selectedCategory
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedCategory = cat },
                                shape = RoundedCornerShape(50),
                                color = if (selected) NeonCyan.copy(alpha = 0.18f) else MaxDeepNavy.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, if (selected) NeonCyan else MaxBorderSubtle)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        cat.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) NeonCyan else TextSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. Corner-Glowing 2-Column Feature Suite Grid
            val pairs = filteredModules.chunked(2)
            items(pairs) { rowModules ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowModules.forEach { mod ->
                        LuxuryModuleCard(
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

            item {
                Text(
                    "MAX AI • Complete Android AI Assistant Suite • 18 Core Features",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun DockMetric(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary, maxLines = 1)
    }
}

@Composable
private fun DockDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(MaxBorderSubtle)
    )
}

@Composable
private fun LuxuryModuleCard(
    module: CoreModuleInfo,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = moduleAccent(module.id)
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.14f),
                        MaxDeepNavy.copy(alpha = 0.94f),
                        MaxVoid.copy(alpha = 0.95f)
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(accent.copy(alpha = 0.45f), MaxBorderSubtle))
                ),
                shape
            )
            .clickable(onClick = onClick)
            .testTag("module_card_${module.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = moduleIcon(module.id),
                        contentDescription = module.title,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "%02d".format(module.number),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = accent.copy(alpha = 0.9f),
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = module.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = module.bengaliTitle,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = module.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"${module.sampleCommand}\"",
                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                color = NeonCyanSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
