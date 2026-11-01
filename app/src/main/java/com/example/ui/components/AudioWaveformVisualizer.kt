package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import kotlin.math.sin

@Composable
fun AudioWaveformVisualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 28,
    height: Dp = 64.dp
) {
    val transition = rememberInfiniteTransition(label = "WaveformAnimation")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f, // 2*PI
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barSpacing = canvasWidth / barCount
        val barWidth = (barSpacing * 0.58f).coerceAtLeast(3f)

        val gradientBrush = Brush.verticalGradient(
            colors = listOf(
                CyberCyan,
                EmeraldAccent
            ),
            startY = 0f,
            endY = canvasHeight
        )

        for (i in 0 until barCount) {
            val normalizedX = i.toFloat() / barCount
            val waveHeightRatio = if (isPlaying) {
                val wave1 = (sin(phase + normalizedX * 5.0).toFloat() + 1f) / 2f
                val wave2 = (sin(-phase * 1.3f + normalizedX * 8.0).toFloat() + 1f) / 2f
                val combined = (wave1 * 0.65f + wave2 * 0.35f)
                (combined * 0.85f + 0.15f).coerceIn(0.12f, 0.98f)
            } else {
                0.08f // resting flat baseline
            }

            val barHeight = canvasHeight * waveHeightRatio
            val x = i * barSpacing + (barSpacing - barWidth) / 2f
            val y = (canvasHeight - barHeight) / 2f

            drawRoundRect(
                brush = gradientBrush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
