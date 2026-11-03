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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableStateOf
import com.example.ui.components.FilterBottomSheet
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
    onOpenZenMode: () -> Unit,
    onOpenEqualizer: () -> Unit,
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
    val selectedRegion by viewModel.selectedRegion.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    // Online Directory State
    val onlineStations by viewModel.onlineStations.collectAsStateWithLifecycle()
    val isOnlineLoading by viewModel.isOnlineLoading.collectAsStateWithLifecycle()
    val onlineError by viewModel.onlineError.collectAsStateWithLifecycle()
    val onlineQuery by viewModel.onlineQuery.collectAsStateWithLifecycle()
    val selectedOnlineCountryCode by viewModel.selectedOnlineCountryCode.collectAsStateWithLifecycle()
    val savedOnlineIds by viewModel.savedOnlineIds.collectAsStateWithLifecycle()

    // Tab state: 0 = Curated & Saved, 1 = Explore 1000+ Online
    var currentTab by remember { mutableIntStateOf(0) }

    // Filter Bottom Sheet State
    var isFilterSheetOpen by remember { mutableStateOf(false) }
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Set of stream URLs already saved in local library
    val savedStreamUrls = remember(allStations) {
        allStations.map { it.streamUrl.trim() }.toSet()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBlack)
    ) {
        // Compact App Header (Sleek, low-profile pinned top bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(EmeraldAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pure Desi Radio",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Compact Header Action Buttons: Zen Mode, Equalizer, Add Custom
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenZenMode()
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SlateElevated)
                        .border(1.dp, SlateCardBorder, CircleShape)
                        .testTag("open_zen_mode_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = "OLED Zen Mode",
                        tint = CyberCyan,
                        modifier = Modifier.size(17.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenEqualizer()
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SlateElevated)
                        .border(1.dp, SlateCardBorder, CircleShape)
                        .testTag("open_equalizer_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = "Studio Equalizer",
                        tint = EmeraldAccent,
                        modifier = Modifier.size(17.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenAddStation()
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SlateElevated)
                        .border(1.dp, SlateCardBorder, CircleShape)
                        .testTag("add_custom_station_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Custom Stream",
                        tint = TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        // Compact Mode Tabs (Curated Library vs 1,000+ Online)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SlateElevated)
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (currentTab == 0) EmeraldAccent else SlateElevated)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentTab = 0
                    }
                    .padding(vertical = 6.dp)
                    .testTag("tab_curated_library"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = null,
                        tint = if (currentTab == 0) SlateBlack else TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Library (${stations.size})",
                        color = if (currentTab == 0) SlateBlack else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (currentTab == 1) CyberCyan else SlateElevated)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentTab = 1
                    }
                    .padding(vertical = 6.dp)
                    .testTag("tab_explore_online"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = if (currentTab == 1) SlateBlack else TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "1,000+ Online",
                        color = if (currentTab == 1) SlateBlack else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        if (currentTab == 0) {
            // ==================== TAB 0: CURATED & LOCAL LIBRARY ====================
            // Pinned Search and Filter Controls (Always accessible at top)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = { Text("Search AIR, stations, cities...", color = TextMuted, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_station_input"),
                    shape = RoundedCornerShape(12.dp),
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

                // Filter & Regions Trigger Row
                val hasActiveFilter = selectedCategory != "All" || selectedLanguage != "All" || selectedRegion != "All"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (hasActiveFilter) EmeraldAccent.copy(alpha = 0.18f) else SlateElevated)
                            .border(
                                1.dp,
                                if (hasActiveFilter) EmeraldAccent else SlateCardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isFilterSheetOpen = true
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("open_filter_sheet_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Filter Channels",
                            tint = if (hasActiveFilter) EmeraldAccent else TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                selectedRegion != "All" && selectedCategory != "All" -> "$selectedRegion • $selectedCategory"
                                selectedRegion != "All" -> selectedRegion
                                selectedCategory != "All" && selectedLanguage != "All" -> "$selectedCategory • $selectedLanguage"
                                selectedCategory != "All" -> selectedCategory
                                selectedLanguage != "All" -> selectedLanguage
                                else -> "Filter & Regions"
                            },
                            color = if (hasActiveFilter) EmeraldAccent else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (hasActiveFilter) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = if (hasActiveFilter) EmeraldAccent else TextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    if (hasActiveFilter) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.onCategorySelected("All")
                                viewModel.onLanguageSelected("All")
                                viewModel.onRegionSelected("All")
                            },
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SlateElevated)
                                .border(1.dp, SlateCardBorder, CircleShape)
                                .testTag("reset_filters_pill_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Reset Filters",
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "${stations.size} STATIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp
                    )
                }

                // Quick Region horizontal chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(DefaultStations.REGION_FILTERS) { regionFilter ->
                        val isSelected = (selectedRegion == regionFilter.displayName) ||
                                (selectedRegion == "All" && regionFilter.id == "all")

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) EmeraldAccent else SlateElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) EmeraldAccent else SlateCardBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (regionFilter.id == "all") {
                                        viewModel.onRegionSelected("All")
                                    } else if (isSelected) {
                                        viewModel.onRegionSelected("All")
                                    } else {
                                        viewModel.onRegionSelected(regionFilter.displayName)
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .testTag("quick_region_${regionFilter.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = regionFilter.flag, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = regionFilter.displayName,
                                color = if (isSelected) SlateBlack else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // LazyColumn taking remaining flexible space with nested weight(1f)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("stations_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Empty State or Station Items
                if (stations.isEmpty()) {
                    item(key = "empty_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No stations match filters",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Switch to '1,000+ Online' to discover live community broadcasts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        viewModel.onSearchQueryChanged("")
                                        viewModel.onCategorySelected("All")
                                        viewModel.onLanguageSelected("All")
                                        viewModel.onRegionSelected("All")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SlateElevated),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Reset All Filters", color = EmeraldAccent)
                                }
                            }
                        }
                    }
                } else {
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
            // Pinned Online Search, Countries, and Tags Controls (Always accessible at top)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Online Search Input Field
                OutlinedTextField(
                    value = onlineQuery,
                    onValueChange = { viewModel.onOnlineQueryChanged(it) },
                    placeholder = { Text("Search 1,000+ stations, AIR, cities...", color = TextMuted, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Explore, contentDescription = "Search Online", tint = CyberCyan, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (onlineQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.onOnlineQueryChanged("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_search_input"),
                    shape = RoundedCornerShape(12.dp),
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

                // Global Online Country Directory Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultStations.ONLINE_COUNTRIES.forEach { countryOption ->
                        val isSelected = selectedOnlineCountryCode.equals(countryOption.code, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CyberCyan else SlateElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) CyberCyan else SlateCardBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.onOnlineCountrySelected(countryOption.code)
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .testTag("online_country_${countryOption.code}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = countryOption.flag, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = countryOption.name,
                                color = if (isSelected) SlateBlack else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Quick Category / Language Preset Tags for Online Discovery
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                            label = { Text(tag, fontSize = 11.sp) },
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
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // Status bar: Count and Loading indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isOnlineLoading) "SCANNING DIRECTORY..." else "${onlineStations.size} ONLINE STATIONS FOUND",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnlineLoading) CyberCyan else TextMuted,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp
                    )
                    if (isOnlineLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            color = CyberCyan,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            // Online LazyColumn taking remaining flexible space with nested weight(1f)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("online_stations_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Empty / Loading / Error / Station Items
                if (isOnlineLoading && onlineStations.isEmpty()) {
                    item(key = "online_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = CyberCyan, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Querying live Indian radio directory...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Connecting to decentralized Radio-Browser network",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                } else if (onlineError != null && onlineStations.isEmpty()) {
                    item(key = "online_error") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Could not fetch online stations",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = onlineError ?: "Please check internet connection.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { viewModel.loadPopularOnlineStations() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SlateElevated),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Retry Network", color = CyberCyan)
                                }
                            }
                        }
                    }
                } else if (onlineStations.isEmpty()) {
                    item(key = "online_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No online stations found",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Try searching for a different language, tag, or city name.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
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

    // Modal Filter Bottom Sheet
    if (isFilterSheetOpen) {
        FilterBottomSheet(
            sheetState = filterSheetState,
            allStations = allStations,
            selectedCategory = selectedCategory,
            selectedLanguage = selectedLanguage,
            selectedRegion = selectedRegion,
            onCategorySelected = { viewModel.onCategorySelected(it) },
            onLanguageSelected = { viewModel.onLanguageSelected(it) },
            onRegionSelected = { viewModel.onRegionSelected(it) },
            onResetFilters = {
                viewModel.onCategorySelected("All")
                viewModel.onLanguageSelected("All")
                viewModel.onRegionSelected("All")
            },
            onDismissRequest = { isFilterSheetOpen = false }
        )
    }
}
