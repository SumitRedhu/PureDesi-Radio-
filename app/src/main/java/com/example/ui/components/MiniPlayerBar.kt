package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.data.model.PlaybackState
import com.example.data.model.PlaybackStatus
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SuccessGreen

@Composable
fun MiniPlayerBar(
    playbackState: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onNextStation: () -> Unit,
    onExpandClick: () -> Unit,
    onOpenZenMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val station = playbackState.currentStation ?: return
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme

    val showSecondaryControls = !adaptive.isNarrowWidth && !adaptive.isLargeText
    val touchSize = if (adaptive.isSeniorMode) 52.dp else 48.dp

    AnimatedVisibility(
        visible = true,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = adaptive.listHorizontalPadding, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colorScheme.surfaceVariant)
                .border(
                    width = if (adaptive.isSeniorMode) 1.5.dp else 1.dp,
                    color = colorScheme.primary.copy(alpha = if (adaptive.isSeniorMode) 0.85f else 0.45f),
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable { onExpandClick() }
                .testTag("mini_player_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showSecondaryControls) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SlateBlack)
                            .border(1.dp, colorScheme.primary.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                // Station Info
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = station.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                lineHeight = 1.2.em
                            ),
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = if (adaptive.isSeniorMode) 2 else 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (playbackState.status == PlaybackStatus.PLAYING) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val subText = if (!playbackState.trackTitle.isNullOrBlank()) {
                            "♪ ${playbackState.trackTitle}"
                        } else {
                            "${station.language} • ${station.frequency}"
                        }

                        Text(
                            text = subText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 1.2.em
                            ),
                            color = if (!playbackState.trackTitle.isNullOrBlank()) colorScheme.secondary else colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (playbackState.isRecording) {
                            Spacer(modifier = Modifier.width(6.dp))
                            val m = playbackState.recordingDurationSeconds / 60
                            val s = playbackState.recordingDurationSeconds % 60
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ErrorRed.copy(alpha = 0.2f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = String.format("● REC %02d:%02d", m, s),
                                    color = ErrorRed,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (playbackState.isSleepTimerActive && playbackState.sleepTimerSecondsRemaining != null) {
                            val mins = playbackState.sleepTimerSecondsRemaining / 60
                            Spacer(modifier = Modifier.width(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = "Sleep timer active",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${mins}m",
                                    color = CyberCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Hide decorative waveform on narrow or large-text layouts to maximize readability
                if (showSecondaryControls) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(22.dp)
                            .padding(horizontal = 4.dp)
                    ) {
                        AudioWaveformVisualizer(
                            isPlaying = playbackState.status == PlaybackStatus.PLAYING,
                            barCount = 8,
                            height = 20.dp
                        )
                    }
                }

                // Play / Pause Button (>= 48dp, 52dp in Senior Mode)
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(touchSize)
                        .testTag("mini_play_pause_button")
                ) {
                    if (playbackState.status == PlaybackStatus.BUFFERING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = colorScheme.primary,
                            strokeWidth = 2.5.dp
                        )
                    } else if (playbackState.status == PlaybackStatus.PLAYING) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = "Pause",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(if (adaptive.isSeniorMode) 30.dp else 26.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(if (adaptive.isSeniorMode) 30.dp else 26.dp)
                        )
                    }
                }

                // Next Button (>= 48dp, 52dp in Senior Mode)
                IconButton(
                    onClick = onNextStation,
                    modifier = Modifier
                        .size(touchSize)
                        .testTag("mini_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Station",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (adaptive.isSeniorMode) 28.dp else 24.dp)
                    )
                }

                // Zen Mode Direct Shortcut (shown only when space allows)
                if (showSecondaryControls) {
                    IconButton(
                        onClick = onOpenZenMode,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_zen_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = "OLED Zen Mode",
                            tint = colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
