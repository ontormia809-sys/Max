package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxDeepNavy
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class WhiteboardStroke(val points: List<Offset>, val color: Color)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyWhiteboardCard(
    onAskTutor: (String) -> Unit
) {
    val palette = listOf(NeonCyan, CyberPurple, CyberMagenta, StatusOnline)
    var selectedColor by remember { mutableStateOf(NeonCyan) }
    val strokes = remember { mutableStateListOf<WhiteboardStroke>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var question by remember { mutableStateOf("") }

    GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("14 • Interactive Study Whiteboard", style = MaterialTheme.typography.titleMedium, color = CyberMagenta)
                Text("Sketch diagrams or formulas, then ask Max AI Tutor", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    modifier = Modifier.testTag("whiteboard_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo stroke", tint = TextPrimary)
                }
                IconButton(
                    onClick = { strokes.clear() },
                    modifier = Modifier.testTag("whiteboard_clear_button")
                ) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear whiteboard", tint = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Ink color selector (48dp touch targets)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Ink:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            palette.forEach { color ->
                val isSelected = color == selectedColor
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(if (isSelected) 2.5.dp else 1.dp, if (isSelected) TextPrimary else MaxBorderSubtle, CircleShape)
                        .clickable { selectedColor = color }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Touch drawing canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaxDeepNavy)
                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .pointerInput(selectedColor) {
                    detectDragGestures(
                        onDragStart = { start ->
                            currentPoints = listOf(start)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            currentPoints = currentPoints + change.position
                        },
                        onDragEnd = {
                            if (currentPoints.size > 1) {
                                strokes.add(WhiteboardStroke(currentPoints, selectedColor))
                            }
                            currentPoints = emptyList()
                        },
                        onDragCancel = {
                            currentPoints = emptyList()
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val gridStep = 28.dp.toPx()
                val gridColor = NeonCyan.copy(alpha = 0.08f)
                var gx = gridStep
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += gridStep
                }
                var gy = gridStep
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += gridStep
                }

                fun drawStroke(points: List<Offset>, color: Color) {
                    if (points.size < 2) return
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                strokes.forEach { drawStroke(it.points, it.color) }
                drawStroke(currentPoints, selectedColor)
            }
            if (strokes.isEmpty() && currentPoints.isEmpty()) {
                Text(
                    "Draw a triangle, graph, or note here",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val topics = listOf(
            "Explain Pythagoras theorem",
            "Quiz me on Newton's laws",
            "Solve x² - 5x + 6 = 0",
            "বাংলা ব্যাকরণ শেখাও"
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            topics.forEach { topic ->
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { onAskTutor(topic) },
                    shape = RoundedCornerShape(12.dp),
                    color = CyberMagenta.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CyberMagenta.copy(alpha = 0.4f))
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(topic, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                label = { Text("Ask AI Tutor...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val q = question.trim().ifBlank { "Explain Pythagoras theorem step by step" }
                    onAskTutor(q)
                    question = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberMagenta, contentColor = MaxVoid)
            ) { Text("Ask") }
        }
    }
}
