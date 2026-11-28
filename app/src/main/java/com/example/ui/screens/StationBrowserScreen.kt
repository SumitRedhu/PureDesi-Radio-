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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DefaultStations
import com.example.data.model.PlaybackState
import com.example.data.model.Station
import com.example.ui.components.FilterBottomSheet
import com.example.ui.components.OnlineStationCard
import com.example.ui.components.StationCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.SlateBlack
import com.example.viewmodel.RadioViewModel
import kotlinx.coroutines.launch

@Composable
fun CompactSearchBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_station_input",
    accentColor: Color = EmeraldAccent
) {
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme
    val minHeight = adaptive.minTouchTarget

    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surfaceVariant)
            .border(1.dp, colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(if (adaptive.isSeniorMode) 20.dp else 18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("${testTag}_clear")
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear search",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationBrowserScreen(
    viewModel: RadioViewModel,
    isSeniorMode: Boolean = false,
    onToggleSeniorMode: () -> Unit = {},
    onOpenAddStation: () -> Unit,
    onOpenZenMode: () -> Unit,
    onOpenEqualizer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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

    var isFilterSheetOpen by remember { mutableStateOf(false) }
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val savedStreamUrls = remember(allStations) {
        allStations.map { it.streamUrl.trim() }.toSet()
    }

    StationBrowserContent(
        stations = stations,
        searchQuery = searchQuery,
        selectedCategory = selectedCategory,
        selectedLanguage = selectedLanguage,
        selectedRegion = selectedRegion,
        playbackState = playbackState,
        onlineStations = onlineStations,
        isOnlineLoading = isOnlineLoading,
        onlineError = onlineError,
        onlineQuery = onlineQuery,
        selectedOnlineCountryCode = selectedOnlineCountryCode,
        savedOnlineIds = savedOnlineIds,
        savedStreamUrls = savedStreamUrls,
        isSeniorMode = isSeniorMode,
        onToggleSeniorMode = onToggleSeniorMode,
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
        onRegionSelected = { viewModel.onRegionSelected(it) },
        onResetFilters = {
            viewModel.onSearchQueryChanged("")
            viewModel.onCategorySelected("All")
            viewModel.onLanguageSelected("All")
            viewModel.onRegionSelected("All")
        },
        onOpenFilterSheet = { isFilterSheetOpen = true },
        onPlayStation = { station ->
            if (playbackState.currentStation?.id == station.id) {
                viewModel.togglePlayPause()
            } else {
                viewModel.playStation(context, station)
            }
        },
        onToggleFavorite = { viewModel.toggleFavorite(it) },
        onDeleteCustomStation = { viewModel.deleteCustomStation(it) },
        onOnlineQueryChanged = { viewModel.onOnlineQueryChanged(it) },
        onOnlineCountrySelected = { viewModel.onOnlineCountrySelected(it) },
        onRetryOnline = { viewModel.loadPopularOnlineStations() },
        onPlayOnlineStation = { onlineStation ->
            if (playbackState.currentStation?.streamUrl == onlineStation.streamUrl) {
                viewModel.togglePlayPause()
            } else {
                viewModel.playStation(context, onlineStation)
            }
        },
        onSaveOnlineStation = { onlineStation ->
            viewModel.saveOnlineStation(onlineStation) {
                Toast.makeText(
                    context,
                    "Saved '${onlineStation.name}' to My Radio!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onOpenAddStation = onOpenAddStation,
        onOpenZenMode = onOpenZenMode,
        onOpenEqualizer = onOpenEqualizer,
        modifier = modifier
    )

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

@Composable
fun StationBrowserContent(
    stations: List<Station>,
    searchQuery: String,
    selectedCategory: String,
    selectedLanguage: String,
    selectedRegion: String,
    playbackState: PlaybackState,
    onlineStations: List<Station> = emptyList(),
    isOnlineLoading: Boolean = false,
    onlineError: String? = null,
    onlineQuery: String = "",
    selectedOnlineCountryCode: String = "IN",
    savedOnlineIds: Set<String> = emptySet(),
    savedStreamUrls: Set<String> = emptySet(),
    isSeniorMode: Boolean = false,
    onToggleSeniorMode: () -> Unit = {},
    onSearchQueryChanged: (String) -> Unit = {},
    onRegionSelected: (String) -> Unit = {},
    onResetFilters: () -> Unit = {},
    onOpenFilterSheet: () -> Unit = {},
    onPlayStation: (Station) -> Unit = {},
    onToggleFavorite: (Station) -> Unit = {},
    onDeleteCustomStation: (String) -> Unit = {},
    onOnlineQueryChanged: (String) -> Unit = {},
    onOnlineCountrySelected: (String) -> Unit = {},
    onRetryOnline: () -> Unit = {},
    onPlayOnlineStation: (Station) -> Unit = {},
    onSaveOnlineStation: (Station) -> Unit = {},
    onOpenAddStation: () -> Unit = {},
    onOpenZenMode: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme
    val coroutineScope = rememberCoroutineScope()

    var currentTab by remember { mutableIntStateOf(0) } // 0 = Library, 1 = 1,000+ Online

    val curatedListState: LazyListState = rememberLazyListState()
    val curatedGridState: LazyGridState = rememberLazyGridState()
    val onlineListState: LazyListState = rememberLazyListState()
    val onlineGridState: LazyGridState = rememberLazyGridState()

    val isWideScreen = adaptive.isWideScreen
    val touchSize = adaptive.minTouchTarget
    val showBrandIcon = !adaptive.isNarrowWidth && !adaptive.isLargeText
    val showZenInTopBar = !adaptive.isNarrowWidth && !adaptive.isLargeText

    val isHeaderCollapsed by remember(currentTab, isWideScreen) {
        derivedStateOf {
            when {
                currentTab == 0 && isWideScreen -> curatedGridState.firstVisibleItemIndex > 0
                currentTab == 0 && !isWideScreen -> curatedListState.firstVisibleItemIndex > 0
                currentTab == 1 && isWideScreen -> onlineGridState.firstVisibleItemIndex > 0
                else -> onlineListState.firstVisibleItemIndex > 0
            }
        }
    }

    val scrollToTopSearch: () -> Unit = {
        coroutineScope.launch {
            when {
                currentTab == 0 && isWideScreen -> curatedGridState.animateScrollToItem(0)
                currentTab == 0 && !isWideScreen -> curatedListState.animateScrollToItem(0)
                currentTab == 1 && isWideScreen -> onlineGridState.animateScrollToItem(0)
                else -> onlineListState.animateScrollToItem(0)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        // ==================== SLIM ALWAYS-VISIBLE TOP BAR ====================
        // Search, tabs, and filters scroll away inside the list so stations fill the screen on
        // small phones, landscape mode, and 200% font scale.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = adaptive.listHorizontalPadding, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBrandIcon) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "Pure Desi Radio",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Quick Jump-to-Search icon whenever search header has scrolled off-screen
                AnimatedVisibility(
                    visible = isHeaderCollapsed,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scrollToTopSearch()
                        },
                        modifier = Modifier
                            .size(touchSize)
                            .testTag("scroll_to_search_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSeniorMode) 42.dp else 36.dp)
                                .clip(CircleShape)
                                .background(colorScheme.primary.copy(alpha = 0.2f))
                                .border(1.dp, colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Jump to Search",
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Quick 1-Tap Senior Mode Toggle ("Aa")
                Box(
                    modifier = Modifier
                        .heightIn(min = touchSize)
                        .widthIn(min = touchSize)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleSeniorMode()
                        }
                        .testTag("toggle_senior_mode_header_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSeniorMode) colorScheme.primary else colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (isSeniorMode) colorScheme.primary else colorScheme.outline,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aa",
                            color = if (isSeniorMode) SlateBlack else colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }

                if (showZenInTopBar) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenZenMode()
                        },
                        modifier = Modifier
                            .size(touchSize)
                            .testTag("open_zen_mode_header_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceVariant)
                                .border(1.dp, colorScheme.outline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = "OLED Zen Mode",
                                tint = colorScheme.secondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenEqualizer()
                    },
                    modifier = Modifier
                        .size(touchSize)
                        .testTag("open_equalizer_header_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSeniorMode) 42.dp else 36.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .border(1.dp, colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Studio Equalizer",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenAddStation()
                    },
                    modifier = Modifier
                        .size(touchSize)
                        .testTag("add_custom_station_header_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSeniorMode) 42.dp else 36.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .border(1.dp, colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Custom Stream",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // ==================== SCROLLABLE CONTENT WITH COLLAPSIBLE SEARCH HEADER ====================
        val collapsibleHeader: @Composable () -> Unit = {
            CollapsibleBrowserHeader(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    currentTab = tab
                },
                curatedCount = stations.size,
                searchQuery = searchQuery,
                onSearchQueryChanged = onSearchQueryChanged,
                selectedCategory = selectedCategory,
                selectedLanguage = selectedLanguage,
                selectedRegion = selectedRegion,
                onRegionSelected = onRegionSelected,
                onOpenFilterSheet = onOpenFilterSheet,
                onResetFilters = onResetFilters,
                onlineQuery = onlineQuery,
                onOnlineQueryChanged = onOnlineQueryChanged,
                selectedOnlineCountryCode = selectedOnlineCountryCode,
                onOnlineCountrySelected = onOnlineCountrySelected,
                onlineCount = onlineStations.size,
                isOnlineLoading = isOnlineLoading
            )
        }

        if (currentTab == 0) {
            if (isWideScreen) {
                LazyVerticalGrid(
                    state = curatedGridState,
                    columns = GridCells.Adaptive(minSize = adaptive.gridMinColumnWidth),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("stations_list"),
                    contentPadding = PaddingValues(
                        start = adaptive.listHorizontalPadding,
                        end = adaptive.listHorizontalPadding,
                        top = 2.dp,
                        bottom = 16.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "collapsible_search_header", span = { GridItemSpan(maxLineSpan) }) {
                        collapsibleHeader()
                    }
                    if (stations.isEmpty()) {
                        item(key = "empty_state", span = { GridItemSpan(maxLineSpan) }) {
                            EmptyCuratedStationsBlock(onResetFilters = onResetFilters)
                        }
                    } else {
                        items(stations, key = { it.id }) { station ->
                            StationCard(
                                station = station,
                                isCurrentStation = playbackState.currentStation?.id == station.id,
                                playbackStatus = playbackState.status,
                                onPlayClick = { onPlayStation(station) },
                                onFavoriteToggle = { onToggleFavorite(station) },
                                onDeleteCustom = if (station.isCustom) {
                                    { onDeleteCustomStation(station.id) }
                                } else null
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = curatedListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("stations_list"),
                    contentPadding = PaddingValues(
                        start = adaptive.listHorizontalPadding,
                        end = adaptive.listHorizontalPadding,
                        top = 2.dp,
                        bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "collapsible_search_header") {
                        collapsibleHeader()
                    }
                    if (stations.isEmpty()) {
                        item(key = "empty_state") {
                            EmptyCuratedStationsBlock(onResetFilters = onResetFilters)
                        }
                    } else {
                        items(stations, key = { it.id }) { station ->
                            StationCard(
                                station = station,
                                isCurrentStation = playbackState.currentStation?.id == station.id,
                                playbackStatus = playbackState.status,
                                onPlayClick = { onPlayStation(station) },
                                onFavoriteToggle = { onToggleFavorite(station) },
                                onDeleteCustom = if (station.isCustom) {
                                    { onDeleteCustomStation(station.id) }
                                } else null
                            )
                        }
                    }
                }
            }
        } else {
            // ==================== TAB 1: EXPLORE 1,000+ ONLINE ====================
            if (isWideScreen) {
                LazyVerticalGrid(
                    state = onlineGridState,
                    columns = GridCells.Adaptive(minSize = adaptive.gridMinColumnWidth),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("online_stations_list"),
                    contentPadding = PaddingValues(
                        start = adaptive.listHorizontalPadding,
                        end = adaptive.listHorizontalPadding,
                        top = 2.dp,
                        bottom = 16.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "collapsible_search_header", span = { GridItemSpan(maxLineSpan) }) {
                        collapsibleHeader()
                    }
                    when {
                        isOnlineLoading && onlineStations.isEmpty() -> {
                            item(key = "online_loading", span = { GridItemSpan(maxLineSpan) }) {
                                OnlineLoadingBlock()
                            }
                        }
                        onlineError != null && onlineStations.isEmpty() -> {
                            item(key = "online_error", span = { GridItemSpan(maxLineSpan) }) {
                                OnlineErrorBlock(error = onlineError, onRetry = onRetryOnline)
                            }
                        }
                        onlineStations.isEmpty() -> {
                            item(key = "online_empty", span = { GridItemSpan(maxLineSpan) }) {
                                OnlineEmptyBlock()
                            }
                        }
                        else -> {
                            items(onlineStations, key = { it.id }) { onlineStation ->
                                val isAlreadySaved = savedOnlineIds.contains(onlineStation.id) ||
                                        savedStreamUrls.contains(onlineStation.streamUrl.trim())
                                OnlineStationCard(
                                    station = onlineStation,
                                    isCurrentStation = playbackState.currentStation?.streamUrl == onlineStation.streamUrl ||
                                            playbackState.currentStation?.id == onlineStation.id,
                                    playbackStatus = playbackState.status,
                                    isSaved = isAlreadySaved,
                                    onPlayClick = { onPlayOnlineStation(onlineStation) },
                                    onSaveClick = { onSaveOnlineStation(onlineStation) }
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = onlineListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("online_stations_list"),
                    contentPadding = PaddingValues(
                        start = adaptive.listHorizontalPadding,
                        end = adaptive.listHorizontalPadding,
                        top = 2.dp,
                        bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "collapsible_search_header") {
                        collapsibleHeader()
                    }
                    when {
                        isOnlineLoading && onlineStations.isEmpty() -> {
                            item(key = "online_loading") {
                                OnlineLoadingBlock()
                            }
                        }
                        onlineError != null && onlineStations.isEmpty() -> {
                            item(key = "online_error") {
                                OnlineErrorBlock(error = onlineError, onRetry = onRetryOnline)
                            }
                        }
                        onlineStations.isEmpty() -> {
                            item(key = "online_empty") {
                                OnlineEmptyBlock()
                            }
                        }
                        else -> {
                            items(onlineStations, key = { it.id }) { onlineStation ->
                                val isAlreadySaved = savedOnlineIds.contains(onlineStation.id) ||
                                        savedStreamUrls.contains(onlineStation.streamUrl.trim())
                                OnlineStationCard(
                                    station = onlineStation,
                                    isCurrentStation = playbackState.currentStation?.streamUrl == onlineStation.streamUrl ||
                                            playbackState.currentStation?.id == onlineStation.id,
                                    playbackStatus = playbackState.status,
                                    isSaved = isAlreadySaved,
                                    onPlayClick = { onPlayOnlineStation(onlineStation) },
                                    onSaveClick = { onSaveOnlineStation(onlineStation) }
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
private fun CollapsibleBrowserHeader(
    currentTab: Int,
    onTabSelected: (Int) -> Unit,
    curatedCount: Int,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    selectedCategory: String,
    selectedLanguage: String,
    selectedRegion: String,
    onRegionSelected: (String) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    onlineQuery: String,
    onOnlineQueryChanged: (String) -> Unit,
    selectedOnlineCountryCode: String,
    onOnlineCountrySelected: (String) -> Unit,
    onlineCount: Int,
    isOnlineLoading: Boolean
) {
    val haptic = LocalHapticFeedback.current
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme
    val touchSize = adaptive.minTouchTarget
    val hideTabIcons = adaptive.isNarrowWidth || adaptive.isLargeText
    val chipMinHeight = if (adaptive.isSeniorMode) 48.dp else 40.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .testTag("collapsible_search_header"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Mode Switcher Tabs (Library vs 1,000+ Online)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colorScheme.surfaceVariant)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = touchSize)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (currentTab == 0) colorScheme.primary else colorScheme.surfaceVariant)
                    .clickable { onTabSelected(0) }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("tab_curated_library"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!hideTabIcons) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = if (currentTab == 0) SlateBlack else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = "Library ($curatedCount)",
                        color = if (currentTab == 0) SlateBlack else colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = touchSize)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (currentTab == 1) colorScheme.secondary else colorScheme.surfaceVariant)
                    .clickable { onTabSelected(1) }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("tab_explore_online"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!hideTabIcons) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = if (currentTab == 1) SlateBlack else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = "1,000+ Online",
                        color = if (currentTab == 1) SlateBlack else colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (currentTab == 0) {
            // Row 2: Flexible Search Bar + Accessible Filter Button Side-by-Side
            val hasActiveFilter = selectedCategory != "All" || selectedLanguage != "All" || selectedRegion != "All"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactSearchBox(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = "Search stations, AIR, cities...",
                    modifier = Modifier.weight(1f),
                    testTag = "search_station_input",
                    accentColor = colorScheme.primary
                )

                val showFilterText = !adaptive.isNarrowWidth && !adaptive.isLargeText
                Row(
                    modifier = Modifier
                        .heightIn(min = touchSize)
                        .widthIn(min = touchSize)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (hasActiveFilter) colorScheme.primary.copy(alpha = 0.2f)
                            else colorScheme.surfaceVariant
                        )
                        .border(
                            1.dp,
                            if (hasActiveFilter) colorScheme.primary else colorScheme.outline,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenFilterSheet()
                        }
                        .padding(horizontal = if (showFilterText) 12.dp else 10.dp, vertical = 8.dp)
                        .testTag("open_filter_sheet_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter Channels",
                        tint = if (hasActiveFilter) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (adaptive.isSeniorMode) 22.dp else 18.dp)
                    )
                    if (showFilterText) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (hasActiveFilter) "Filtered" else "Filter",
                            color = if (hasActiveFilter) colorScheme.primary else colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                if (hasActiveFilter) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onResetFilters()
                        },
                        modifier = Modifier
                            .size(touchSize)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .border(1.dp, colorScheme.outline, CircleShape)
                            .testTag("reset_filters_pill_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Reset Filters",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Row 3: Quick Region Chips (Scroll horizontally)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DefaultStations.REGION_FILTERS.forEach { regionFilter ->
                    val isSelected = (selectedRegion == regionFilter.displayName) ||
                            (selectedRegion == "All" && regionFilter.id == "all")

                    Row(
                        modifier = Modifier
                            .heightIn(min = chipMinHeight)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) colorScheme.primary else colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) colorScheme.primary else colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (regionFilter.id == "all" || isSelected) {
                                    onRegionSelected("All")
                                } else {
                                    onRegionSelected(regionFilter.displayName)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("quick_region_${regionFilter.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = regionFilter.flag, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = regionFilter.displayName,
                            color = if (isSelected) SlateBlack else colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        } else {
            // Online Search Input Field
            CompactSearchBox(
                value = onlineQuery,
                onValueChange = onOnlineQueryChanged,
                placeholder = "Search 1,000+ stations, AIR, cities...",
                modifier = Modifier.fillMaxWidth(),
                testTag = "online_search_input",
                accentColor = CyberCyan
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
                            .heightIn(min = chipMinHeight)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) colorScheme.secondary else colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) colorScheme.secondary else colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOnlineCountrySelected(countryOption.code)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("online_country_${countryOption.code}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = countryOption.flag, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = countryOption.name,
                            color = if (isSelected) SlateBlack else colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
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
                    text = if (isOnlineLoading) "SCANNING DIRECTORY..." else "$onlineCount ONLINE STATIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOnlineLoading) colorScheme.secondary else colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                if (isOnlineLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = colorScheme.secondary,
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCuratedStationsBlock(onResetFilters: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val adaptive = LocalAdaptiveUiConfig.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.SearchOff,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "No stations match filters",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Switch to '1,000+ Online' to discover live community broadcasts.",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 1.35.em
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onResetFilters,
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = adaptive.minTouchTarget)
            ) {
                Text("Reset All Filters", color = colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OnlineLoadingBlock() {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = colorScheme.secondary, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Querying live Indian radio directory...",
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Connecting to decentralized Radio-Browser network",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun OnlineErrorBlock(error: String, onRetry: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val adaptive = LocalAdaptiveUiConfig.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Could not fetch online stations",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = adaptive.minTouchTarget)
            ) {
                Text("Retry Network", color = colorScheme.secondary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OnlineEmptyBlock() {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.SearchOff,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No online stations found",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Try searching for a different language, tag, or city name.",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
