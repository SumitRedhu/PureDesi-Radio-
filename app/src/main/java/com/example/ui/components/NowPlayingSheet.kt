package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.data.model.PlaybackState
import com.example.data.model.PlaybackStatus
import com.example.data.model.Station
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NowPlayingSheet(
    playbackState: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onNextStation: () -> Unit,
    onPreviousStation: () -> Unit,
    onToggleFavorite: (Station) -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAlarm: () -> Unit,
    onToggleRecord: () -> Unit,
    onOpenZenMode: () -> Unit,
    onDismiss: () -> Unit
) {
    val station = playbackState.currentStation ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme

    val isPlaying = playbackState.status == PlaybackStatus.PLAYING
    val isBuffering = playbackState.status == PlaybackStatus.BUFFERING

    val pulseTransition = rememberInfiniteTransition(label = "RadioPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isPlaying) 1.06f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val isCompactHeight = adaptive.isCompactHeight || adaptive.maxHeightDp < 600.dp
    val touchSize = adaptive.minTouchTarget
    val heroCardSize = when {
        isCompactHeight -> 136.dp
        adaptive.isLargeText -> 196.dp
        else -> 236.dp
    }
    val heroIconBoxSize = if (isCompactHeight) 46.dp else 72.dp
    val heroIconSize = if (isCompactHeight) 24.dp else 36.dp
    val topSpacerHeight = if (isCompactHeight) 8.dp else 18.dp
    val middleSpacerHeight = if (isCompactHeight) 12.dp else 24.dp
    val toolsPerRow = if (adaptive.isNarrowWidth || adaptive.isLargeText) 2 else 4

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.background,
        dragHandle = null,
        modifier = Modifier.testTag("now_playing_sheet")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = if (isCompactHeight || adaptive.isNarrowWidth) 16.dp else 24.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (isCompactHeight) 6.dp else 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(touchSize)
                            .testTag("close_now_playing_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Collapse",
                            tint = colorScheme.onBackground,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "PLAYING FROM",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            letterSpacing = 1.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = station.category,
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenZenMode,
                            modifier = Modifier
                                .size(touchSize)
                                .testTag("open_zen_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = "OLED Zen Mode",
                                tint = colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = { onToggleFavorite(station) },
                            modifier = Modifier
                                .size(touchSize)
                                .testTag("favorite_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (station.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (station.isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = if (station.isFavorite) ErrorRed else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(topSpacerHeight))

                // Large Radio Tuner Hero Card
                Box(
                    modifier = Modifier
                        .size(heroCardSize)
                        .scale(pulseScale)
                        .clip(RoundedCornerShape(if (isCompactHeight) 24.dp else 32.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colorScheme.surfaceVariant,
                                    colorScheme.surface,
                                    colorScheme.background
                                )
                            )
                        )
                        .border(
                            2.dp,
                            if (isPlaying) colorScheme.primary.copy(alpha = 0.85f) else colorScheme.outline,
                            RoundedCornerShape(if (isCompactHeight) 24.dp else 32.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(if (isCompactHeight) 8.dp else 14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(heroIconBoxSize)
                                .clip(CircleShape)
                                .background(if (isPlaying) colorScheme.primary.copy(alpha = 0.2f) else colorScheme.surfaceVariant)
                                .border(
                                    1.5.dp,
                                    if (isPlaying) colorScheme.primary else colorScheme.outline,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.Radio,
                                contentDescription = null,
                                tint = if (isPlaying) colorScheme.primary else colorScheme.secondary,
                                modifier = Modifier.size(heroIconSize)
                            )
                        }

                        Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 12.dp))

                        Text(
                            text = station.frequency,
                            style = if (isCompactHeight) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = station.language.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.secondary,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(middleSpacerHeight))

                // Station Name & Description
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 1.25.em),
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!playbackState.trackTitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = SolidColor(colorScheme.secondary.copy(alpha = 0.55f))
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Now Playing: ${playbackState.trackTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Status Indicator (Live / Buffering)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BUFFERING STREAM...",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarningAmber,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    } else if (isPlaying) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LIVE AUDIO STREAM",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    } else {
                        Text(
                            text = "READY TO STREAM",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Error Message (if any)
                if (playbackState.status == PlaybackStatus.ERROR && playbackState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.15f)),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = SolidColor(ErrorRed.copy(alpha = 0.5f))
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = playbackState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 20.dp))

                // Dynamic Equalizer Waveform
                AudioWaveformVisualizer(
                    isPlaying = isPlaying,
                    barCount = 36,
                    height = if (isCompactHeight) 38.dp else 52.dp
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 20.dp))

                // Adaptive Audio Tools (4-up normally, clean 2x2 grid at large text or narrow width)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = toolsPerRow,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Equalizer Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = touchSize)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.surfaceVariant)
                            .border(1.dp, colorScheme.outline, RoundedCornerShape(14.dp))
                            .clickable {
                                coroutineScope.launch {
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                            .testTag("open_equalizer_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Equalizer",
                                tint = colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "EQ",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Sleep Timer Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = touchSize)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (playbackState.isSleepTimerActive) colorScheme.primary.copy(alpha = 0.18f)
                                else colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                if (playbackState.isSleepTimerActive) colorScheme.primary else colorScheme.outline,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onOpenSleepTimer() }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                            .testTag("sleep_timer_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bedtime,
                                contentDescription = "Sleep Timer",
                                tint = if (playbackState.isSleepTimerActive) colorScheme.primary else colorScheme.secondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            if (playbackState.isSleepTimerActive && playbackState.sleepTimerSecondsRemaining != null) {
                                val m = playbackState.sleepTimerSecondsRemaining / 60
                                val s = playbackState.sleepTimerSecondsRemaining % 60
                                Text(
                                    text = String.format("%02d:%02d", m, s),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = "Timer",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Alarm Clock Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = touchSize)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.surfaceVariant)
                            .border(1.dp, colorScheme.outline, RoundedCornerShape(14.dp))
                            .clickable { onOpenAlarm() }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                            .testTag("open_alarm_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = "Alarm Clock",
                                tint = colorScheme.secondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Alarm",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Live Record Broadcast Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = touchSize)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (playbackState.isRecording) ErrorRed.copy(alpha = 0.2f)
                                else colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                if (playbackState.isRecording) ErrorRed else colorScheme.outline,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onToggleRecord() }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                            .testTag("record_broadcast_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (playbackState.isRecording) Icons.Default.Stop else Icons.Default.FiberManualRecord,
                                contentDescription = if (playbackState.isRecording) "Stop Recording" else "Record Broadcast",
                                tint = ErrorRed,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            if (playbackState.isRecording) {
                                val m = playbackState.recordingDurationSeconds / 60
                                val s = playbackState.recordingDurationSeconds % 60
                                Text(
                                    text = String.format("%02d:%02d", m, s),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorRed,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = "Record",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 14.dp else 26.dp))

                // Playback Controls Row
                val skipSize = if (adaptive.isSeniorMode) 62.dp else 56.dp
                val heroPlaySize = if (adaptive.isSeniorMode) 82.dp else 76.dp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPreviousStation,
                        modifier = Modifier
                            .size(skipSize)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .testTag("prev_station_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous Station",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(heroPlaySize)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldAccent, EmeraldGlow)
                                )
                            )
                            .border(3.dp, colorScheme.secondary.copy(alpha = 0.65f), CircleShape)
                            .clickable { onTogglePlayPause() }
                            .testTag("play_pause_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = SlateBlack,
                                strokeWidth = 3.5.dp
                            )
                        } else if (isPlaying) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = "Pause",
                                tint = SlateBlack,
                                modifier = Modifier.size(38.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = SlateBlack,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onNextStation,
                        modifier = Modifier
                            .size(skipSize)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .testTag("next_station_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next Station",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Real-Time Material3 Sliders Equalizer Section
                PlaybackEqualizerSection(
                    isPlaying = isPlaying,
                    onOpenStudioConsole = onOpenEqualizer,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Privacy & Technical Guarantee Badge
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(colorScheme.outline))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Zero Telemetry",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Telemetry-Free Direct Stream",
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "No tracking, zero ads, no third-party data collection. Streams directly from public radio broadcast servers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                lineHeight = 1.35.em
                            )
                        }
                    }
                }
            }
        }
    }
}
