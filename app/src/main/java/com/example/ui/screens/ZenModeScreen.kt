package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlaybackState
import com.example.data.model.PlaybackStatus
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun ZenModeScreen(
    playbackState: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onNextStation: () -> Unit,
    onPreviousStation: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onDismiss() }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val station = playbackState.currentStation

    // Audio Manager for volume gestures
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVolume = remember { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15 }
    var currentVolume by remember {
        mutableIntStateOf(audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxVolume / 2))
    }
    var showVolumeIndicator by remember { mutableStateOf(false) }

    // Toggle overlay visibility on single tap
    var showControls by remember { mutableStateOf(true) }

    // Live Clock timer
    var currentTimeString by remember { mutableStateOf("") }
    var currentDateString by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val dateFormat = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        while (true) {
            val now = Date()
            currentTimeString = timeFormat.format(now)
            currentDateString = dateFormat.format(now)
            delay(1000L)
        }
    }

    // Auto-hide controls after 6 seconds of inactivity
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(6000L)
            showControls = false
        }
    }

    // Auto-hide volume gauge after gesture
    LaunchedEffect(showVolumeIndicator, currentVolume) {
        if (showVolumeIndicator) {
            delay(1500L)
            showVolumeIndicator = false
        }
    }

    fun triggerHapticFeedback() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(20L)
            }
        } catch (_: Exception) {}
    }

    fun adjustVolume(delta: Int) {
        val newVol = (currentVolume + delta).coerceIn(0, maxVolume)
        if (newVol != currentVolume) {
            currentVolume = newVol
            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, newVol, 0)
            showVolumeIndicator = true
            triggerHapticFeedback()
        }
    }

    // Gesture detection parameters
    var totalDragY by remember { mutableFloatStateOf(0f) }
    var totalDragX by remember { mutableFloatStateOf(0f) }

    val isPlaying = playbackState.status == PlaybackStatus.PLAYING
    val isBuffering = playbackState.status == PlaybackStatus.BUFFERING

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black) // True #000000 OLED deep black
            .testTag("zen_mode_screen")
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        triggerHapticFeedback()
                        onTogglePlayPause()
                    },
                    onTap = {
                        showControls = !showControls
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        totalDragY = 0f
                        totalDragX = 0f
                    },
                    onDragEnd = {
                        // Horizontal swipe check
                        if (abs(totalDragX) > 160f && abs(totalDragX) > abs(totalDragY)) {
                            triggerHapticFeedback()
                            if (totalDragX > 0) {
                                onPreviousStation()
                            } else {
                                onNextStation()
                            }
                        }
                        totalDragY = 0f
                        totalDragX = 0f
                    },
                    onDragCancel = {
                        totalDragY = 0f
                        totalDragX = 0f
                    },
                    onDrag = { _, dragAmount ->
                        totalDragX += dragAmount.x
                        totalDragY += dragAmount.y

                        // Vertical drag for volume
                        if (abs(totalDragY) > 28f && abs(totalDragY) > abs(totalDragX)) {
                            if (totalDragY < -28f) {
                                adjustVolume(+1)
                                totalDragY = 0f
                            } else if (totalDragY > 28f) {
                                adjustVolume(-1)
                                totalDragY = 0f
                            }
                        }
                    }
                )
            }
    ) {
        // TOP HUD (Clock & Exit Button)
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Exit Zen Mode Button
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SlateElevated.copy(alpha = 0.6f))
                        .border(1.dp, SlateCardBorder.copy(alpha = 0.4f), CircleShape)
                        .testTag("exit_zen_button"),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(42.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit Zen Mode",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Sleep Timer status or shortcut
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (playbackState.isSleepTimerActive) EmeraldAccent.copy(alpha = 0.2f) else SlateElevated.copy(alpha = 0.6f))
                        .border(1.dp, if (playbackState.isSleepTimerActive) EmeraldAccent else SlateCardBorder.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("zen_sleep_timer_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.pointerInput(Unit) {
                            detectTapGestures { onOpenSleepTimer() }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bedtime,
                            contentDescription = "Sleep Timer",
                            tint = if (playbackState.isSleepTimerActive) EmeraldAccent else CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (playbackState.isSleepTimerActive && playbackState.sleepTimerSecondsRemaining != null) {
                            val m = playbackState.sleepTimerSecondsRemaining / 60
                            val s = playbackState.sleepTimerSecondsRemaining % 60
                            Text(
                                text = String.format("%02d:%02d", m, s),
                                color = EmeraldAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        } else {
                            Text(
                                text = "Timer",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // CENTER IMMERSION: Large Clock, Station Details, and Glowing Zen Visualizer
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Digital Clock
            Text(
                text = currentTimeString,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                fontSize = 58.sp,
                letterSpacing = (-1).sp
            )

            Text(
                text = currentDateString,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Glowing Waveform Centerpiece
            ZenAudioWaveform(
                isPlaying = isPlaying,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Station Name
            if (station != null) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldAccent.copy(alpha = 0.15f))
                            .border(1.dp, EmeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = station.frequency,
                            color = EmeraldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = station.language,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (isPlaying) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                    } else if (isBuffering) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(WarningAmber)
                        )
                    }
                }

                // Live Song Title (if available)
                if (!playbackState.trackTitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlateElevated.copy(alpha = 0.5f))
                            .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = playbackState.trackTitle,
                            color = CyberCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Text(
                    text = "Pure Desi Radio",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextMuted
                )
            }
        }

        // BOTTOM HUD: Subtle Gesture Hints & Quick Play/Pause
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quick Playback Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    IconButton(
                        onClick = {
                            triggerHapticFeedback()
                            onPreviousStation()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SlateElevated.copy(alpha = 0.6f))
                            .testTag("zen_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous Station",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            triggerHapticFeedback()
                            onTogglePlayPause()
                        },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) EmeraldAccent else SlateElevated)
                            .testTag("zen_play_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = if (isPlaying) Color.Black else TextPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            triggerHapticFeedback()
                            onNextStation()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SlateElevated.copy(alpha = 0.6f))
                            .testTag("zen_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next Station",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = "Swipe ↕ Volume • Swipe ↔ Stations • 2× Tap Play/Pause",
                    color = TextMuted,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // VERTICAL VOLUME GAUGE (Right Edge Overlay)
        AnimatedVisibility(
            visible = showVolumeIndicator,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.85f))
                    .border(1.dp, EmeraldAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp, horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = if (currentVolume > 0) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                    contentDescription = null,
                    tint = EmeraldAccent,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Vertical Volume Bar
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(110.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(SlateElevated),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val fillPercent = if (maxVolume > 0) (currentVolume.toFloat() / maxVolume) else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fillPercent)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(CyberCyan, EmeraldAccent)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$currentVolume",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

/**
 * Minimal glowing audio waveform visualizer tailored specifically for AMOLED OLED displays.
 */
@Composable
private fun ZenAudioWaveform(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val barCount = 28
    val infiniteTransition = rememberInfiniteTransition(label = "zen_waveform")

    // Staggered animated height fractions for a breathing organic equalizer
    val animFractions = List(barCount) { index ->
        val duration = 400 + (index * 45) % 450
        val delayMs = (index * 35) % 300
        val anim by infiniteTransition.animateFloat(
            initialValue = 0.15f,
            targetValue = if (isPlaying) 0.95f else 0.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, delayMillis = delayMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$index"
        )
        anim
    }

    Canvas(modifier = modifier) {
        val totalWidth = size.width
        val canvasHeight = size.height
        val totalGaps = barCount - 1
        val gapWidth = 6.dp.toPx()
        val barWidth = ((totalWidth - (totalGaps * gapWidth)) / barCount).coerceAtLeast(2.dp.toPx())

        for (i in 0 until barCount) {
            val fraction = if (isPlaying) animFractions[i] else 0.12f
            val currentBarHeight = (canvasHeight * fraction).coerceAtLeast(4.dp.toPx())
            val x = i * (barWidth + gapWidth)
            val y = (canvasHeight - currentBarHeight) / 2f

            // Emerald & Cyan cyber gradient
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        CyberCyan.copy(alpha = 0.9f),
                        EmeraldAccent.copy(alpha = 0.95f)
                    ),
                    startY = y,
                    endY = y + currentBarHeight
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, currentBarHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2, barWidth / 2)
            )
        }
    }
}
