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

private val TarangSeniorHighContrastColorScheme = darkColorScheme(
    primary = EmeraldGlow,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF065F46),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF7DD3FC),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF075985),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color.Black,
    background = Color(0xFF05070A),
    onBackground = SeniorTextPrimary,
    surface = SeniorSurface,
    onSurface = SeniorTextPrimary,
    surfaceVariant = SeniorElevated,
    onSurfaceVariant = SeniorTextSecondary,
    outline = SeniorCardBorder,
    outlineVariant = Color(0xFF334155),
    error = Color(0xFFF87171),
    onError = Color.Black
)

@Composable
fun TarangTheme(
    darkTheme: Boolean = true,
    isSeniorMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val currentDensity = LocalDensity.current
    // Respect full Android accessibility font scaling up to 2.0f without artificial 1.2x capping.
    // When Senior Mode is enabled, gently lift effective text scale to at least 1.35f for effortless legibility.
    val effectiveFontScale = if (isSeniorMode) {
        maxOf(currentDensity.fontScale, 1.35f).coerceIn(1.35f, 2.0f)
    } else {
        currentDensity.fontScale.coerceIn(0.85f, 2.0f)
    }

    val adaptiveDensity = Density(
        density = currentDensity.density,
        fontScale = effectiveFontScale
    )

    val colorScheme = if (isSeniorMode) {
        TarangSeniorHighContrastColorScheme
    } else {
        TarangDarkColorScheme
    }

    CompositionLocalProvider(LocalDensity provides adaptiveDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
