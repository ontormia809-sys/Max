package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MaxDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = MaxVoid,
    primaryContainer = Color(0xFF0A2A43),
    onPrimaryContainer = NeonCyanSoft,
    secondary = CyberPurple,
    onSecondary = TextPrimary,
    secondaryContainer = Color(0xFF231845),
    onSecondaryContainer = Color(0xFFD8CCFF),
    tertiary = ElectricBlue,
    onTertiary = TextPrimary,
    background = MaxVoid,
    onBackground = TextPrimary,
    surface = MaxDeepNavy,
    onSurface = TextPrimary,
    surfaceVariant = MaxSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = MaxBorderSubtle,
    outlineVariant = MaxBorderGlow,
    error = StatusError,
    onError = TextPrimary
)

val MaxShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MaxAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaxDarkColorScheme,
        typography = MaxTypography,
        shapes = MaxShapes,
        content = content
    )
}
