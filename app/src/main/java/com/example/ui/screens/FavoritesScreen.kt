package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Recording
import com.example.ui.components.StationCard
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.SlateBlack
import com.example.viewmodel.RadioViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FavoritesScreen(
    viewModel: RadioViewModel,
    onNavigateToBrowse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme

    val favorites by viewModel.favoriteStations.collectAsStateWithLifecycle()
    val recents by viewModel.recentStations.collectAsStateWithLifecycle()
    val recordings by viewModel.allRecordings.collectAsStateWithLifecycle()
    val playingRecordingId by viewModel.playingRecordingId.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Favorites, 1 = Recordings, 2 = Recents

    val isWideScreen = adaptive.isWideScreen
    val hideTabIcons = adaptive.isNarrowWidth || adaptive.isLargeText

    val headerBlock: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!adaptive.isCompactHeight) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.titleLarge,
                            color = colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Stored locally on your device • 100% Private",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (selectedTab == 2 && recents.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.clearRecents() },
                            modifier = Modifier
                                .size(adaptive.minTouchTarget)
                                .testTag("clear_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear History",
                                tint = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Segmented Switcher Tab (Favorites, Recordings, Recent) with >= 48dp touch height
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceVariant)
                    .padding(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Tab 0: Starred Favorites
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = adaptive.minTouchTarget)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 0) colorScheme.primary else colorScheme.surfaceVariant)
                            .clickable { selectedTab = 0 }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("tab_favorites"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!hideTabIcons) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = if (selectedTab == 0) SlateBlack else ErrorRed,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "Favs (${favorites.size})",
                                color = if (selectedTab == 0) SlateBlack else colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Tab 1: Recorded Broadcasts
                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .heightIn(min = adaptive.minTouchTarget)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 1) ErrorRed.copy(alpha = 0.9f) else colorScheme.surfaceVariant)
                            .clickable { selectedTab = 1 }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("tab_recordings"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!hideTabIcons) {
                                Icon(
                                    imageVector = Icons.Default.FiberManualRecord,
                                    contentDescription = null,
                                    tint = if (selectedTab == 1) colorScheme.onError else ErrorRed,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "Tapes (${recordings.size})",
                                color = if (selectedTab == 1) colorScheme.onError else colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Tab 2: Recent Stations
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = adaptive.minTouchTarget)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 2) colorScheme.secondary else colorScheme.surfaceVariant)
                            .clickable { selectedTab = 2 }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("tab_recents"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!hideTabIcons) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = if (selectedTab == 2) SlateBlack else colorScheme.secondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "Recent (${recents.size})",
                                color = if (selectedTab == 2) SlateBlack else colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        when (selectedTab) {
            0, 2 -> {
                val currentList = if (selectedTab == 0) favorites else recents
                if (isWideScreen) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = adaptive.gridMinColumnWidth),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("library_stations_list"),
                        contentPadding = PaddingValues(
                            start = adaptive.listHorizontalPadding,
                            end = adaptive.listHorizontalPadding,
                            top = 6.dp,
                            bottom = 16.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "library_header", span = { GridItemSpan(maxLineSpan) }) {
                            headerBlock()
                        }
                        if (currentList.isEmpty()) {
                            item(key = "library_empty", span = { GridItemSpan(maxLineSpan) }) {
                                EmptyLibraryBlock(
                                    isFavorites = selectedTab == 0,
                                    onNavigateToBrowse = onNavigateToBrowse
                                )
                            }
                        } else {
                            items(currentList, key = { it.id }) { station ->
                                StationCard(
                                    station = station,
                                    isCurrentStation = playbackState.currentStation?.id == station.id,
                                    playbackStatus = playbackState.status,
                                    onPlayClick = {
                                        if (playbackState.currentStation?.id == station.id) {
                                            viewModel.togglePlayPause()
                                        } else {
                                            viewModel.playStation(context, station)
                                        }
                                    },
                                    onFavoriteToggle = { viewModel.toggleFavorite(station) }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("library_stations_list"),
                        contentPadding = PaddingValues(
                            start = adaptive.listHorizontalPadding,
                            end = adaptive.listHorizontalPadding,
                            top = 6.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "library_header") {
                            headerBlock()
                        }
                        if (currentList.isEmpty()) {
                            item(key = "library_empty") {
                                EmptyLibraryBlock(
                                    isFavorites = selectedTab == 0,
                                    onNavigateToBrowse = onNavigateToBrowse
                                )
                            }
                        } else {
                            items(currentList, key = { it.id }) { station ->
                                StationCard(
                                    station = station,
                                    isCurrentStation = playbackState.currentStation?.id == station.id,
                                    playbackStatus = playbackState.status,
                                    onPlayClick = {
                                        if (playbackState.currentStation?.id == station.id) {
                                            viewModel.togglePlayPause()
                                        } else {
                                            viewModel.playStation(context, station)
                                        }
                                    },
                                    onFavoriteToggle = { viewModel.toggleFavorite(station) }
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                // Recorded Broadcasts Tab
                if (isWideScreen) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = adaptive.gridMinColumnWidth),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("recordings_list"),
                        contentPadding = PaddingValues(
                            start = adaptive.listHorizontalPadding,
                            end = adaptive.listHorizontalPadding,
                            top = 6.dp,
                            bottom = 16.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "recordings_header", span = { GridItemSpan(maxLineSpan) }) {
                            headerBlock()
                        }
                        if (recordings.isEmpty()) {
                            item(key = "recordings_empty", span = { GridItemSpan(maxLineSpan) }) {
                                EmptyRecordingsBlock(onNavigateToBrowse = onNavigateToBrowse)
                            }
                        } else {
                            items(recordings, key = { it.id }) { recording ->
                                val isPlayingThis = playingRecordingId == recording.id
                                RecordingItemCard(
                                    recording = recording,
                                    isPlayingThis = isPlayingThis,
                                    onTogglePlay = { viewModel.togglePlayRecording(recording) },
                                    onShare = { viewModel.shareRecording(context, recording) },
                                    onDelete = { viewModel.deleteRecording(recording) }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("recordings_list"),
                        contentPadding = PaddingValues(
                            start = adaptive.listHorizontalPadding,
                            end = adaptive.listHorizontalPadding,
                            top = 6.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "recordings_header") {
                            headerBlock()
                        }
                        if (recordings.isEmpty()) {
                            item(key = "recordings_empty") {
                                EmptyRecordingsBlock(onNavigateToBrowse = onNavigateToBrowse)
                            }
                        } else {
                            items(recordings, key = { it.id }) { recording ->
                                val isPlayingThis = playingRecordingId == recording.id
                                RecordingItemCard(
                                    recording = recording,
                                    isPlayingThis = isPlayingThis,
                                    onTogglePlay = { viewModel.togglePlayRecording(recording) },
                                    onShare = { viewModel.shareRecording(context, recording) },
                                    onDelete = { viewModel.deleteRecording(recording) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryBlock(
    isFavorites: Boolean,
    onNavigateToBrowse: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val adaptive = LocalAdaptiveUiConfig.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorites) Icons.Default.FavoriteBorder else Icons.Default.History,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isFavorites) "No favorites saved yet" else "No recent history",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isFavorites) {
                    "Tap the heart icon on any radio station in Browse to save it here for fast access."
                } else {
                    "Stations you listen to will automatically appear here."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 1.35.em
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onNavigateToBrowse,
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = adaptive.minTouchTarget)
            ) {
                Text("Explore All Stations", color = SlateBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EmptyRecordingsBlock(onNavigateToBrowse: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val adaptive = LocalAdaptiveUiConfig.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FiberManualRecord,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "No Broadcast Recordings Yet",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap the 'Record' button in the player sheet while listening to live audio to save broadcasts locally.",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 1.35.em
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onNavigateToBrowse,
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = adaptive.minTouchTarget)
            ) {
                Text("Listen to Live Radio", color = SlateBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RecordingItemCard(
    recording: Recording,
    isPlayingThis: Boolean,
    onTogglePlay: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme
    val touchSize = adaptive.minTouchTarget

    val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(recording.recordedAt))
    val durMin = recording.durationSeconds / 60
    val durSec = recording.durationSeconds % 60
    val sizeMb = String.format(Locale.US, "%.1f MB", recording.fileSizeBytes / (1024f * 1024f))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("recording_card_${recording.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(
                if (isPlayingThis) colorScheme.primary else colorScheme.outline
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = adaptive.cardHorizontalPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play/Stop Button (>= 48dp / 54dp Senior)
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(touchSize)
                    .clip(CircleShape)
                    .background(if (isPlayingThis) colorScheme.primary else colorScheme.background)
                    .testTag("play_recording_${recording.id}")
            ) {
                Icon(
                    imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlayingThis) "Pause" else "Play",
                    tint = if (isPlayingThis) SlateBlack else colorScheme.primary,
                    modifier = Modifier.size(if (adaptive.isSeniorMode) 26.dp else 22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recording.stationName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        lineHeight = 1.25.em
                    ),
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$dateStr • ${String.format(Locale.US, "%02d:%02d", durMin, durSec)} • $sizeMb",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isPlayingThis) colorScheme.primary else colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Share button (>= 48dp)
            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .size(touchSize)
                    .testTag("share_recording_${recording.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share Recording",
                    tint = colorScheme.secondary,
                    modifier = Modifier.size(if (adaptive.isSeniorMode) 24.dp else 20.dp)
                )
            }

            // Delete button (>= 48dp)
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(touchSize)
                    .testTag("delete_recording_${recording.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Recording",
                    tint = ErrorRed,
                    modifier = Modifier.size(if (adaptive.isSeniorMode) 24.dp else 20.dp)
                )
            }
        }
    }
}
