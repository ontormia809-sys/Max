package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.InteractionMode
import com.example.ui.components.GlassCard
import com.example.ui.components.HolographicOrb
import com.example.ui.components.MaxGradientBackground
import com.example.ui.components.NeuralWaveform
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MaxBorderSubtle
import com.example.ui.theme.MaxVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(700),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1700)
        onFinished()
    }

    MaxGradientBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .alpha(alpha)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HolographicOrb(size = 200.dp, isActive = true)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "MAX AI",
                    style = MaterialTheme.typography.displayLarge,
                    color = NeonCyan
                )
                Text(
                    text = "ULTIMATE",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberPurple,
                    letterSpacing = MaterialTheme.typography.titleLarge.letterSpacing
                )
                Spacer(modifier = Modifier.height(14.dp))
                NeuralWaveform(active = true, modifier = Modifier.widthIn(max = 220.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "বাংলা • English • हिन्दी",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    currentMode: InteractionMode,
    onLanguageSelect: (AppLanguage) -> Unit,
    onModeSelect: (InteractionMode) -> Unit,
    onComplete: () -> Unit
) {
    MaxGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 600.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_neural),
                contentDescription = "MAX AI Neural Horizon",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Welcome to MAX AI Ultimate",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your warm, multilingual AI assistant with 18 integrated modules, local-first privacy, and online + offline tools.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), glowing = true) {
                Text("Default Language", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == currentLanguage
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onLanguageSelect(lang) }
                                .testTag("onboard_lang_${lang.code}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) NeonCyan.copy(alpha = 0.18f) else Color.Transparent,
                            border = BorderStroke(1.dp, if (selected) NeonCyan else MaxBorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(lang.nativeName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(lang.displayName, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Interaction Mode", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                InteractionMode.entries.forEach { mode ->
                    val selected = mode == currentMode
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onModeSelect(mode) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) CyberPurple.copy(alpha = 0.18f) else Color.Transparent,
                        border = BorderStroke(1.dp, if (selected) CyberPurple else MaxBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(mode.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NeonCyan)
                    Text("Gemini AI via keyless Firebase App Check", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = CyberPurple)
                    Text("Simulated emotional empathy — always honest & respectful", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = ElectricBlue)
                    Text("No secret recording & no broad storage permissions", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_start_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MaxVoid)
            ) {
                Text("Launch MAX AI Ultimate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
