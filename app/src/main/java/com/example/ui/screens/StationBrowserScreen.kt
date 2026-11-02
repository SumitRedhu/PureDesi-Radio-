package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DefaultStations
import com.example.ui.components.OnlineStationCard
import com.example.ui.components.StationCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RadioViewModel

private val ONLINE_PRESET_TAGS = listOf(
    "All India Radio",
    "Bollywood",
    "Retro",
    "Bhakti",
    "Punjabi",
    "Tamil",
    "Telugu",
    "Malayalam",
    "Kannada",
    "Bengali",
    "Marathi",
    "Gujarati",
    "Ghazal",
    "News"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationBrowserScreen(
    viewModel: RadioViewModel,
    onOpenAddStation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Local / Curated State
    val stations by viewModel.filteredStations.collectAsStateWithLifecycle()
    val allStations by viewModel.allStations.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    // Online Directory State
    val onlineStations by viewModel.onlineStations.collectAsStateWithLifecycle()
    val isOnlineLoading by viewModel.isOnlineLoading.collectAsStateWithLifecycle()
    val onlineError by viewModel.onlineError.collectAsStateWithLifecycle()
    val onlineQuery by viewModel.onlineQuery.collectAsStateWithLifecycle()
    val savedOnlineIds by viewModel.savedOnlineIds.collectAsStateWithLifecycle()

    // Tab state: 0 = Curated & Saved, 1 = Explore 1000+ Online
    var currentTab by remember { mutableIntStateOf(0) }

    // Set of stream URLs already saved in local library
    val savedStreamUrls = remember(allStations) {
        allStations.map { it.streamUrl.trim() }.toSet()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBlack)
    ) {
        // App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(EmeraldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Pure Desi Radio",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Live Indian Radio • 100% Zero Telemetry",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            // Add Custom Stream Button
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenAddStation()
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(SlateElevated)
                    .testTag("add_custom_station_header_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Custom Stream",
                    tint = EmeraldAccent
                )
            }
        }

        // Top Navigation Mode Segment: Curated Library vs 1,000+ Online Directory
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SlateElevated)
                .padding(4.dp)
        ) {
            // Tab 0: Curated & Saved
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (currentTab == 0) EmeraldAccent else SlateElevated)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentTab = 0
                    }
                    .padding(vertical = 8.dp)
                    .testTag("tab_curated_library"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = null,
                        tint = if (currentTab == 0) SlateBlack else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Library (${stations.size})",
                        color = if (currentTab == 0) SlateBlack else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }

            // Tab 1: Explore 1,000+ Online
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (currentTab == 1) CyberCyan else SlateElevated)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentTab = 1
                    }
                    .padding(vertical = 8.dp)
                    .testTag("tab_explore_online"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = if (currentTab == 1) SlateBlack else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "1,000+ Online",
                        color = if (currentTab == 1) SlateBlack else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (currentTab == 0) {
            // ==================== TAB 0: CURATED & LOCAL LIBRARY ====================
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = { Text("Search AIR, stations, frequencies, cities...", color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("search_station_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedBorderColor = EmeraldAccent,
                    unfocusedBorderColor = SlateCardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = EmeraldAccent
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DefaultStations.CATEGORIES.forEach { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.onCategorySelected(category)
                        },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SlateElevated,
                            selectedContainerColor = EmeraldAccent,
                            labelColor = TextSecondary,
                            selectedLabelColor = SlateBlack
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = SlateCardBorder,
                            selectedBorderColor = EmeraldAccent,
                            enabled = true,
                            selected = isSelected
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("category_chip_$category")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Language Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DefaultStations.LANGUAGES.forEach { language ->
                    val isSelected = selectedLanguage == language
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.onLanguageSelected(language)
                        },
                        label = { Text(language) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SlateElevated.copy(alpha = 0.6f),
                            selectedContainerColor = CyberCyan,
                            labelColor = TextMuted,
                            selectedLabelColor = SlateBlack
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = SlateCardBorder.copy(alpha = 0.5f),
                            selectedBorderColor = CyberCyan,
                            enabled = true,
                            selected = isSelected
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("lang_chip_$language")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Station Count Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${stations.size} CURATED & SAVED STATIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 1.2.sp
                )
                if (searchQuery.isNotBlank() || selectedCategory != "All" || selectedLanguage != "All") {
                    Text(
                        text = "Filtered",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Station List or Empty State
            if (stations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No stations match filters",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Switch to '1,000+ Online' to discover live community broadcasts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.onSearchQueryChanged("")
                                viewModel.onCategorySelected("All")
                                viewModel.onLanguageSelected("All")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateElevated),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reset Filters", color = EmeraldAccent)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("stations_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(stations, key = { it.id }) { station ->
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
                            onFavoriteToggle = { viewModel.toggleFavorite(station) },
                            onDeleteCustom = if (station.isCustom) {
                                { viewModel.deleteCustomStation(station.id) }
                            } else null
                        )
                    }
                }
            }
        } else {
            // ==================== TAB 1: EXPLORE 1,000+ ONLINE ====================
            // Search Bar for Online Directory
            OutlinedTextField(
                value = onlineQuery,
                onValueChange = { viewModel.onOnlineQueryChanged(it) },
                placeholder = { Text("Search 1,000+ Indian stations, AIR, cities...", color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Explore, contentDescription = "Search Online", tint = CyberCyan)
                },
                trailingIcon = {
                    if (onlineQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.onOnlineQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("online_search_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = SlateCardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = CyberCyan
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Category / Language Preset Tags for Online Discovery
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ONLINE_PRESET_TAGS.forEach { tag ->
                    val isSelected = onlineQuery.equals(tag, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (isSelected) {
                                viewModel.onOnlineQueryChanged("")
                            } else {
                                viewModel.searchOnlineByTag(tag)
                            }
                        },
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SlateElevated,
                            selectedContainerColor = CyberCyan,
                            labelColor = TextSecondary,
                            selectedLabelColor = SlateBlack
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = SlateCardBorder,
                            selectedBorderColor = CyberCyan,
                            enabled = true,
                            selected = isSelected
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status bar: Count and Loading indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOnlineLoading) "SCANNING DIRECTORY..." else "${onlineStations.size} ONLINE STATIONS FOUND",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOnlineLoading) CyberCyan else TextMuted,
                    letterSpacing = 1.2.sp
                )
                if (isOnlineLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = CyberCyan,
                        strokeWidth = 2.dp
                    )
                }
            }

            if (isOnlineLoading && onlineStations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CyberCyan, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Querying live Indian radio directory...",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Connecting to decentralized Radio-Browser network",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            } else if (onlineError != null && onlineStations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Could not fetch online stations",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = onlineError ?: "Please check internet connection.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.loadPopularOnlineStations() },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateElevated),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Retry Network", color = CyberCyan)
                        }
                    }
                }
            } else if (onlineStations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No online stations found",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try searching for a different language, tag, or city name.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("online_stations_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(onlineStations, key = { it.id }) { onlineStation ->
                        val isAlreadySaved = savedOnlineIds.contains(onlineStation.id) ||
                                savedStreamUrls.contains(onlineStation.streamUrl.trim())

                        OnlineStationCard(
                            station = onlineStation,
                            isCurrentStation = playbackState.currentStation?.streamUrl == onlineStation.streamUrl ||
                                    playbackState.currentStation?.id == onlineStation.id,
                            playbackStatus = playbackState.status,
                            isSaved = isAlreadySaved,
                            onPlayClick = {
                                if (playbackState.currentStation?.streamUrl == onlineStation.streamUrl) {
                                    viewModel.togglePlayPause()
                                } else {
                                    viewModel.playStation(context, onlineStation)
                                }
                            },
                            onSaveClick = {
                                viewModel.saveOnlineStation(onlineStation) {
                                    Toast.makeText(
                                        context,
                                        "Saved '${onlineStation.name}' to My Radio!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
