package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MaxBorderGlow
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxDeepNavy
import com.example.ui.theme.MaxSurfaceGlass
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MaxGradientBackground(showGrid: Boolean = true, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF050A1B),
                        MaxVoid,
                        Color(0xFF070A1C)
                    )
                )
            )
    ) {
        if (showGrid) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Multi-layered ambient cosmic aurora
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.13f), ElectricBlue.copy(alpha = 0.06f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.18f),
                        radius = size.width * 0.92f
                    ),
                    radius = size.width * 0.92f,
                    center = Offset(size.width * 0.5f, size.height * 0.18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyberPurple.copy(alpha = 0.12f), CyberMagenta.copy(alpha = 0.04f), Color.Transparent),
                        center = Offset(size.width * 0.86f, size.height * 0.52f),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.86f, size.height * 0.52f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.10f, size.height * 0.82f),
                        radius = size.width * 0.70f
                    ),
                    radius = size.width * 0.70f,
                    center = Offset(size.width * 0.10f, size.height * 0.82f)
                )
                // Ultra-fine precision HUD grid
                val step = 40.dp.toPx()
                val gridColor = NeonCyan.copy(alpha = 0.028f)
                var x = 0f
                while (x <= size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
                // Deterministic subtle starlight accents (zero allocation jitter)
                val starCoords = listOf(
                    0.12f to 0.09f, 0.84f to 0.07f, 0.27f to 0.22f, 0.73f to 0.28f,
                    0.08f to 0.41f, 0.91f to 0.36f, 0.19f to 0.58f, 0.81f to 0.68f,
                    0.44f to 0.06f, 0.62f to 0.14f, 0.33f to 0.76f, 0.69f to 0.88f
                )
                starCoords.forEachIndexed { idx, (fx, fy) ->
                    drawCircle(
                        color = if (idx % 2 == 0) NeonCyan.copy(alpha = 0.30f) else CyberPurple.copy(alpha = 0.28f),
                        radius = if (idx % 3 == 0) 2.2f else 1.4f,
                        center = Offset(size.width * fx, size.height * fy)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowing: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (glowing) {
        Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.75f), ElectricBlue.copy(alpha = 0.45f), CyberPurple.copy(alpha = 0.65f)))
    } else {
        Brush.linearGradient(listOf(MaxBorderSubtle, NeonCyan.copy(alpha = 0.08f), MaxBorderSubtle))
    }
    val shape = RoundedCornerShape(20.dp)
    val surfaceBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xD9141E3B),
            MaxSurfaceGlass
        )
    )
    val baseModifier = modifier
        .clip(shape)
        .background(surfaceBrush)
        .border(BorderStroke(1.dp, borderBrush), shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun MaxBrandMark(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_launcher_art),
        contentDescription = "MAX AI Ultimate logo",
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, NeonCyan.copy(alpha = 0.5f), CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun StatusPill(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (active) StatusOnline else StatusOffline
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}

@Composable
fun HolographicOrb(
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
    isActive: Boolean = false,
    isListening: Boolean = false,
    isSpeaking: Boolean = false,
    audioLevel: Float = 0f,
    onClick: (() -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "orb")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isActive || isListening || isSpeaking) 5000 else 12000, easing = LinearEasing)
        ),
        label = "orb_rot"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening || isSpeaking) 900 else 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    val coreScale = pulse + (audioLevel * 0.15f)
    val primaryRing = when {
        isListening -> CyberMagenta
        isSpeaking -> StatusOnline
        else -> NeonCyan
    }

    Box(
        modifier = modifier
            .size(size)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = (minOf(this.size.width, this.size.height) / 2f) * 0.88f

            // Outer ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryRing.copy(alpha = 0.34f), CyberPurple.copy(alpha = 0.12f), Color.Transparent),
                    center = center,
                    radius = radius * 1.15f * coreScale
                ),
                radius = radius * 1.15f * coreScale,
                center = center
            )

            // Rotating orbital ring 1
            drawArc(
                brush = Brush.sweepGradient(listOf(primaryRing, ElectricBlue, CyberPurple, Color.Transparent, primaryRing)),
                startAngle = rotation,
                sweepAngle = 290f,
                useCenter = false,
                style = Stroke(width = 3.dp.toPx()),
                topLeft = Offset(center.x - radius * 0.95f, center.y - radius * 0.95f),
                size = androidx.compose.ui.geometry.Size(radius * 1.9f, radius * 1.9f)
            )

            // Counter-rotating orbital ring 2
            drawArc(
                brush = Brush.sweepGradient(listOf(CyberPurple, NeonCyan, Color.Transparent, CyberPurple)),
                startAngle = -rotation * 1.3f,
                sweepAngle = 210f,
                useCenter = false,
                style = Stroke(width = 2.dp.toPx()),
                topLeft = Offset(center.x - radius * 0.8f, center.y - radius * 0.8f),
                size = androidx.compose.ui.geometry.Size(radius * 1.6f, radius * 1.6f)
            )

            // Orbiting particle dots
            for (i in 0 until 6) {
                val angleRad = ((rotation + i * 60f) * PI / 180.0)
                val dotR = radius * 0.95f
                val px = center.x + (dotR * cos(angleRad)).toFloat()
                val py = center.y + (dotR * sin(angleRad)).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) primaryRing else CyberPurple,
                    radius = if (isListening || isSpeaking) 3.5.dp.toPx() else 2.5.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        // Core holographic orb artwork
        Image(
            painter = painterResource(id = R.drawable.img_max_orb_hero),
            contentDescription = "MAX AI animated holographic orb",
            modifier = Modifier
                .size(size * 0.66f * coreScale.coerceIn(0.88f, 1.08f))
                .clip(CircleShape)
                .border(1.5.dp, primaryRing.copy(alpha = 0.65f), CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun NeuralWaveform(
    modifier: Modifier = Modifier,
    active: Boolean,
    audioLevel: Float = 0.35f,
    barColor: Color = NeonCyan
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing)),
        label = "wave_phase"
    )
    Canvas(modifier = modifier.height(36.dp).fillMaxWidth()) {
        val barCount = 28
        val step = size.width / barCount
        val centerY = size.height / 2f
        for (i in 0 until barCount) {
            val norm = sin(phase + i * 0.45f)
            val amp = if (active) {
                (0.25f + 0.7f * audioLevel.coerceAtLeast(0.35f)) * ((norm + 1f) / 2f)
            } else {
                0.12f + 0.10f * ((norm + 1f) / 2f)
            }
            val barH = (size.height * amp).coerceAtLeast(4.dp.toPx())
            val x = i * step + step / 2f
            drawLine(
                brush = Brush.verticalGradient(listOf(barColor, CyberPurple)),
                start = Offset(x, centerY - barH / 2f),
                end = Offset(x, centerY + barH / 2f),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}

@Composable
fun MaxScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun AssistantComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onAttachClick: () -> Unit,
    onMicClick: () -> Unit,
    onSpeakerClick: () -> Unit,
    isListening: Boolean,
    isGenerating: Boolean,
    hasAttachment: Boolean,
    modifier: Modifier = Modifier
) {
    val readyToSend = !isGenerating && (value.isNotBlank() || hasAttachment)
    val rimBrush = if (isListening) {
        Brush.linearGradient(listOf(CyberMagenta, CyberPurple, CyberMagenta))
    } else {
        Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.7f), ElectricBlue.copy(alpha = 0.45f), CyberPurple.copy(alpha = 0.65f)))
    }
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xE6111B36), MaxDeepNavy.copy(alpha = 0.96f))
                )
            )
            .border(BorderStroke(1.2.dp, rimBrush), shape)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        if (isListening) "Listening..." else "Ask in বাংলা, English, or हिन्दी...",
                        color = TextSecondary.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("message_input"),
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = NeonCyan
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() })
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onAttachClick, modifier = Modifier.testTag("attach_button")) {
                        Icon(
                            imageVector = Icons.Filled.AttachFile,
                            contentDescription = "Attach image",
                            tint = if (hasAttachment) NeonCyan else TextSecondary
                        )
                    }
                    IconButton(onClick = onMicClick, modifier = Modifier.testTag("mic_button")) {
                        Icon(
                            imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Voice input",
                            tint = if (isListening) CyberMagenta else TextSecondary
                        )
                    }
                    IconButton(onClick = onSpeakerClick, modifier = Modifier.testTag("speaker_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Read latest reply aloud",
                            tint = TextSecondary
                        )
                    }
                }
                Surface(
                    onClick = onSend,
                    enabled = readyToSend,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (readyToSend) {
                                Brush.linearGradient(listOf(NeonCyan, ElectricBlue))
                            } else {
                                Brush.linearGradient(listOf(MaxBorderSubtle, MaxBorderSubtle))
                            }
                        )
                        .testTag("send_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = if (readyToSend) MaxVoid else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
