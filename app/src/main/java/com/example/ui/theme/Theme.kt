package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = CyberBlack,
    primaryContainer = Color(0xFF00363F),
    onPrimaryContainer = NeonCyan,

    secondary = NeonEmerald,
    onSecondary = CyberBlack,
    secondaryContainer = Color(0xFF003822),
    onSecondaryContainer = NeonEmerald,

    tertiary = AlertAmber,
    onTertiary = CyberBlack,
    tertiaryContainer = Color(0xFF4A3400),
    onTertiaryContainer = AlertAmber,

    background = CyberBlack,
    onBackground = TextPrimary,

    surface = CyberDarkSurface,
    onSurface = TextPrimary,

    surfaceVariant = CyberCardBg,
    onSurfaceVariant = TextSecondary,

    error = CriticalRed,
    onError = Color.White,
    errorContainer = Color(0xFF4C0010),
    onErrorContainer = CriticalRed,

    outline = CyberCardBorder,
    outlineVariant = Color(0xFF162544)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberColorScheme,
        typography = Typography,
        content = content
    )
}
