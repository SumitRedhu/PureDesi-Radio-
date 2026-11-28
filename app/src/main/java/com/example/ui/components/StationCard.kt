package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.data.model.PlaybackStatus
import com.example.data.model.Station
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StationCard(
    station: Station,
    isCurrentStation: Boolean,
    playbackStatus: PlaybackStatus,
    onPlayClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme

    val isPlayingThis = isCurrentStation && playbackStatus == PlaybackStatus.PLAYING
    val isBufferingThis = isCurrentStation && playbackStatus == PlaybackStatus.BUFFERING
    val isErrorThis = isCurrentStation && playbackStatus == PlaybackStatus.ERROR

    val cardBorderColor = if (isCurrentStation) {
        colorScheme.primary.copy(alpha = if (adaptive.isSeniorMode) 1.0f else 0.85f)
    } else {
        colorScheme.outline
    }
    val cardBorderWidth = if (isCurrentStation && adaptive.isSeniorMode) 2.dp else 1.dp
    val cardContainerColor = if (isCurrentStation) colorScheme.surfaceVariant else colorScheme.surface

    val touchSize = adaptive.minTouchTarget
    val showLeadingIcon = !adaptive.isNarrowWidth && !adaptive.isLargeText

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onPlayClick()
            }
            .testTag("station_card_${station.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        border = androidx.compose.foundation.BorderStroke(cardBorderWidth, SolidColor(cardBorderColor))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = adaptive.cardHorizontalPadding,
                    vertical = if (adaptive.isSeniorMode) 10.dp else 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hide decorative left circle on narrow phones or large-text mode so station title gets full width
            if (showLeadingIcon) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isCurrentStation) colorScheme.primary.copy(alpha = 0.16f) else colorScheme.surfaceVariant)
                        .border(
                            1.dp,
                            if (isCurrentStation) colorScheme.primary else colorScheme.outline,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPlayingThis) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Playing",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = if (isCurrentStation) colorScheme.primary else colorScheme.secondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        lineHeight = 1.25.em
                    ),
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("station_title_${station.id}")
                )

                Spacer(modifier = Modifier.height(3.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPlayingThis) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SuccessGreen.copy(alpha = 0.22f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                color = SuccessGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (station.stateOrRegion.isNotBlank() && station.stateOrRegion != "National") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberCyan.copy(alpha = 0.18f))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = station.stateOrRegion,
                                color = colorScheme.secondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else if (station.country != "India" && station.country.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(WarningAmber.copy(alpha = 0.18f))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = station.country,
                                color = colorScheme.tertiary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = "${station.language} • ${station.frequency}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 1.25.em
                        ),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Favorite Action (Enforced >= 48dp touch target, 54dp in Senior Mode)
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onFavoriteToggle()
                },
                modifier = Modifier
                    .size(touchSize)
                    .testTag("fav_button_${station.id}")
            ) {
                Icon(
                    imageVector = if (station.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (station.isFavorite) "Remove ${station.name} from Favorites" else "Add ${station.name} to Favorites",
                    tint = if (station.isFavorite) ErrorRed else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (adaptive.isSeniorMode) 26.dp else 22.dp)
                )
            }

            // Delete custom station option
            if (station.isCustom && onDeleteCustom != null) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteCustom()
                    },
                    modifier = Modifier
                        .size(touchSize)
                        .testTag("delete_button_${station.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Custom Station ${station.name}",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (adaptive.isSeniorMode) 24.dp else 20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            // Play / Pause / Retry Circle Button (Enforced >= 48dp touch target, 54dp in Senior Mode)
            Box(
                modifier = Modifier
                    .size(touchSize)
                    .clip(CircleShape)
                    .background(if (isPlayingThis) colorScheme.primary else SlateElevated)
                    .border(
                        width = if (adaptive.isSeniorMode) 1.5.dp else 1.dp,
                        color = if (isPlayingThis) colorScheme.primary else colorScheme.outline,
                        shape = CircleShape
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPlayClick()
                    }
                    .testTag("play_button_${station.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (isBufferingThis) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(if (adaptive.isSeniorMode) 24.dp else 20.dp),
                        color = colorScheme.primary,
                        strokeWidth = 2.5.dp
                    )
                } else if (isPlayingThis) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = "Pause ${station.name}",
                        tint = SlateBlack,
                        modifier = Modifier.size(if (adaptive.isSeniorMode) 28.dp else 24.dp)
                    )
                } else if (isErrorThis) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Retry ${station.name}",
                        tint = WarningAmber,
                        modifier = Modifier.size(if (adaptive.isSeniorMode) 26.dp else 22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play ${station.name}",
                        tint = if (isCurrentStation) colorScheme.primary else colorScheme.onSurface,
                        modifier = Modifier.size(if (adaptive.isSeniorMode) 28.dp else 24.dp)
                    )
                }
            }
        }
    }
}
