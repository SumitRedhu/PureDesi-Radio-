package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val TarangDarkColorScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = EmeraldGlow,
    secondary = CyberCyan,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = WarningAmber,
    onTertiary = Color.Black,
    background = SlateBlack,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    outline = SlateCardBorder,
    outlineVariant = Color(0xFF1E293B),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun TarangTheme(
    darkTheme: Boolean = true, // Default to minimalist slate dark mode
    content: @Composable () -> Unit
) {
    val currentDensity = LocalDensity.current
    // Guardrail against excessive system font scaling to prevent UI crowding and clipping
    val adaptiveDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale.coerceIn(0.85f, 1.20f)
    )

    CompositionLocalProvider(LocalDensity provides adaptiveDensity) {
        MaterialTheme(
            colorScheme = TarangDarkColorScheme,
            typography = Typography,
            content = content
        )
    }
}
