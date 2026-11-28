package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AccessibilityPreferences
import com.example.data.local.TarangDatabase
import com.example.data.model.PlaybackStatus
import com.example.data.repository.RadioRepository
import com.example.ui.components.AddStationDialog
import com.example.ui.components.AlarmDialog
import com.example.ui.components.EqualizerDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NowPlayingSheet
import com.example.ui.components.SleepTimerDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.StationBrowserScreen
import com.example.ui.screens.ZenModeScreen
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.TarangTheme
import com.example.ui.theme.computeAdaptiveUiConfig
import com.example.viewmodel.RadioViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: RadioViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = TarangDatabase.getDatabase(applicationContext)
        val repository = RadioRepository(database.radioDao())
        val accessibilityPreferences = AccessibilityPreferences(applicationContext)
        viewModel = ViewModelProvider(
            this,
            RadioViewModel.Factory(repository, accessibilityPreferences)
        )[RadioViewModel::class.java]

        com.example.audio.EqualizerManager.init(applicationContext)
        com.example.alarm.AlarmManagerHelper.init(applicationContext)
        com.example.audio.StreamRecorder.init(applicationContext, repository)
        com.example.widget.RadioAppWidgetProvider.updateAllWidgets(applicationContext)

        setContent {
            val isSeniorMode by viewModel.isSeniorMode.collectAsStateWithLifecycle()
            TarangTheme(isSeniorMode = isSeniorMode) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val density = LocalDensity.current
                    val adaptiveConfig = remember(maxWidth, maxHeight, density.fontScale, isSeniorMode) {
                        computeAdaptiveUiConfig(
                            maxWidth = maxWidth,
                            maxHeight = maxHeight,
                            fontScale = density.fontScale,
                            isSeniorMode = isSeniorMode
                        )
                    }
                    CompositionLocalProvider(LocalAdaptiveUiConfig provides adaptiveConfig) {
                        TarangApp(
                            viewModel = viewModel,
                            isSeniorMode = isSeniorMode
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarangApp(
    viewModel: RadioViewModel,
    isSeniorMode: Boolean = false
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val adaptive = LocalAdaptiveUiConfig.current
    val colorScheme = MaterialTheme.colorScheme

    // Request notification permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* granted or denied */ }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var currentTab by remember { mutableIntStateOf(0) } // 0 = Stations, 1 = Library, 2 = About
    var isNowPlayingExpanded by remember { mutableStateOf(false) }
    var isSleepTimerDialogOpen by remember { mutableStateOf(false) }
    var isAddStationDialogOpen by remember { mutableStateOf(false) }
    var isEqualizerDialogOpen by remember { mutableStateOf(false) }
    var isAlarmDialogOpen by remember { mutableStateOf(false) }
    var isZenModeOpen by remember { mutableStateOf(false) }

    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val allStations by viewModel.allStations.collectAsStateWithLifecycle()
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(playbackState.status, playbackState.errorMessage) {
        if (playbackState.status == PlaybackStatus.ERROR && !playbackState.errorMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(
                message = playbackState.errorMessage ?: "Stream error",
                withDismissAction = true
            )
        }
    }

    // Handle back button
    BackHandler(enabled = isNowPlayingExpanded || currentTab != 0) {
        if (isNowPlayingExpanded) {
            isNowPlayingExpanded = false
        } else if (currentTab != 0) {
            currentTab = 0
        }
    }

    val isWideScreen = adaptive.isWideScreen

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!isWideScreen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .background(colorScheme.surface)
                ) {
                    // Docked Mini Player
                    if (playbackState.currentStation != null) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onNextStation = { viewModel.playNext() },
                            onExpandClick = { isNowPlayingExpanded = true },
                            onOpenZenMode = { isZenModeOpen = true }
                        )
                    }

                    // Main Bottom Navigation Bar
                    NavigationBar(
                        containerColor = colorScheme.surface,
                        contentColor = colorScheme.onSurface,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            icon = { Icon(Icons.Default.Radio, contentDescription = "Stations") },
                            label = {
                                Text(
                                    text = "Stations",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SlateBlack,
                                selectedTextColor = colorScheme.primary,
                                indicatorColor = colorScheme.primary,
                                unselectedIconColor = colorScheme.onSurfaceVariant,
                                unselectedTextColor = colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_stations_tab")
                        )

                        NavigationBarItem(
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 },
                            icon = { Icon(Icons.Default.Favorite, contentDescription = "Library") },
                            label = {
                                Text(
                                    text = "Library",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SlateBlack,
                                selectedTextColor = colorScheme.primary,
                                indicatorColor = colorScheme.primary,
                                unselectedIconColor = colorScheme.onSurfaceVariant,
                                unselectedTextColor = colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_library_tab")
                        )

                        NavigationBarItem(
                            selected = currentTab == 2,
                            onClick = { currentTab = 2 },
                            icon = { Icon(Icons.Default.Info, contentDescription = "Settings & Privacy") },
                            label = {
                                Text(
                                    text = "Settings",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SlateBlack,
                                selectedTextColor = colorScheme.secondary,
                                indicatorColor = colorScheme.secondary,
                                unselectedIconColor = colorScheme.onSurfaceVariant,
                                unselectedTextColor = colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_privacy_tab")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Side Navigation Rail for Tablets and Wide / Landscape screens
                NavigationRail(
                    containerColor = colorScheme.surface,
                    contentColor = colorScheme.onSurface,
                    header = {
                        if (!adaptive.isCompactHeight) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Radio,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                ) {
                    NavigationRailItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(Icons.Default.Radio, contentDescription = "Stations") },
                        label = {
                            Text(
                                text = "Stations",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = SlateBlack,
                            selectedTextColor = colorScheme.primary,
                            indicatorColor = colorScheme.primary,
                            unselectedIconColor = colorScheme.onSurfaceVariant,
                            unselectedTextColor = colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_stations_tab")
                    )

                    NavigationRailItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Library") },
                        label = {
                            Text(
                                text = "Library",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = SlateBlack,
                            selectedTextColor = colorScheme.primary,
                            indicatorColor = colorScheme.primary,
                            unselectedIconColor = colorScheme.onSurfaceVariant,
                            unselectedTextColor = colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_library_tab")
                    )

                    NavigationRailItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        icon = { Icon(Icons.Default.Info, contentDescription = "Settings & Privacy") },
                        label = {
                            Text(
                                text = "Settings",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = SlateBlack,
                            selectedTextColor = colorScheme.secondary,
                            indicatorColor = colorScheme.secondary,
                            unselectedIconColor = colorScheme.onSurfaceVariant,
                            unselectedTextColor = colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_privacy_tab")
                    )
                }

                // Main Content Column with Docked Mini Player on Wide Displays
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colorScheme.background)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (currentTab) {
                            0 -> StationBrowserScreen(
                                viewModel = viewModel,
                                isSeniorMode = isSeniorMode,
                                onToggleSeniorMode = { viewModel.toggleSeniorMode() },
                                onOpenAddStation = { isAddStationDialogOpen = true },
                                onOpenZenMode = {
                                    if (playbackState.currentStation == null) {
                                        val stationToPlay = allStations.firstOrNull() ?: com.example.data.model.DefaultStations.STATIONS.first()
                                        viewModel.playStation(context, stationToPlay)
                                    }
                                    isZenModeOpen = true
                                },
                                onOpenEqualizer = { isEqualizerDialogOpen = true }
                            )
                            1 -> FavoritesScreen(
                                viewModel = viewModel,
                                onNavigateToBrowse = { currentTab = 0 }
                            )
                            2 -> AboutScreen(
                                isSeniorMode = isSeniorMode,
                                onSetSeniorMode = { viewModel.setSeniorMode(it) }
                            )
                        }
                    }

                    // Docked Mini Player spanning bottom of content area on wide screens
                    if (playbackState.currentStation != null) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onNextStation = { viewModel.playNext() },
                            onExpandClick = { isNowPlayingExpanded = true },
                            onOpenZenMode = { isZenModeOpen = true }
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    0 -> StationBrowserScreen(
                        viewModel = viewModel,
                        isSeniorMode = isSeniorMode,
                        onToggleSeniorMode = { viewModel.toggleSeniorMode() },
                        onOpenAddStation = { isAddStationDialogOpen = true },
                        onOpenZenMode = {
                            if (playbackState.currentStation == null) {
                                val stationToPlay = allStations.firstOrNull() ?: com.example.data.model.DefaultStations.STATIONS.first()
                                viewModel.playStation(context, stationToPlay)
                            }
                            isZenModeOpen = true
                        },
                        onOpenEqualizer = { isEqualizerDialogOpen = true }
                    )
                    1 -> FavoritesScreen(
                        viewModel = viewModel,
                        onNavigateToBrowse = { currentTab = 0 }
                    )
                    2 -> AboutScreen(
                        isSeniorMode = isSeniorMode,
                        onSetSeniorMode = { viewModel.setSeniorMode(it) }
                    )
                }
            }
        }
    }

    // Now Playing Modal Bottom Sheet
    if (isNowPlayingExpanded && playbackState.currentStation != null) {
        NowPlayingSheet(
            playbackState = playbackState,
            onTogglePlayPause = { viewModel.togglePlayPause() },
            onNextStation = { viewModel.playNext() },
            onPreviousStation = { viewModel.playPrevious() },
            onToggleFavorite = { station -> viewModel.toggleFavorite(station) },
            onOpenSleepTimer = { isSleepTimerDialogOpen = true },
            onOpenEqualizer = { isEqualizerDialogOpen = true },
            onOpenAlarm = { isAlarmDialogOpen = true },
            onToggleRecord = {
                val current = playbackState.currentStation ?: return@NowPlayingSheet
                if (playbackState.isRecording) {
                    viewModel.stopRecording { recording ->
                        if (recording != null) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Broadcast recording saved to Library!")
                            }
                        }
                    }
                } else {
                    viewModel.startRecording(
                        station = current,
                        onSuccess = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Recording started...")
                            }
                        },
                        onError = { err ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(err)
                            }
                        }
                    )
                }
            },
            onOpenZenMode = {
                isNowPlayingExpanded = false
                isZenModeOpen = true
            },
            onDismiss = { isNowPlayingExpanded = false }
        )
    }

    // Distraction-Free OLED Black Zen Mode Screen
    if (isZenModeOpen) {
        val activeStation = playbackState.currentStation ?: allStations.firstOrNull() ?: com.example.data.model.DefaultStations.STATIONS.first()
        LaunchedEffect(Unit) {
            if (playbackState.currentStation == null) {
                viewModel.playStation(context, activeStation)
            }
        }
        ZenModeScreen(
            playbackState = playbackState.copy(currentStation = playbackState.currentStation ?: activeStation),
            onTogglePlayPause = { viewModel.togglePlayPause() },
            onNextStation = { viewModel.playNext() },
            onPreviousStation = { viewModel.playPrevious() },
            onOpenSleepTimer = { isSleepTimerDialogOpen = true },
            onDismiss = { isZenModeOpen = false }
        )
    }

    // Equalizer Dialog
    if (isEqualizerDialogOpen) {
        EqualizerDialog(
            activeStation = playbackState.currentStation,
            isPlaying = playbackState.status == PlaybackStatus.PLAYING,
            onDismiss = { isEqualizerDialogOpen = false }
        )
    }

    // Radio Alarm Dialog
    if (isAlarmDialogOpen) {
        AlarmDialog(
            stations = allStations,
            onDismiss = { isAlarmDialogOpen = false }
        )
    }

    // Sleep Timer Dialog
    if (isSleepTimerDialogOpen) {
        SleepTimerDialog(
            isTimerActive = playbackState.isSleepTimerActive,
            remainingSeconds = playbackState.sleepTimerSecondsRemaining,
            onSetTimer = { minutes -> viewModel.setSleepTimer(minutes) },
            onCancelTimer = { viewModel.cancelSleepTimer() },
            onDismiss = { isSleepTimerDialogOpen = false }
        )
    }

    // Add Custom Station Dialog
    if (isAddStationDialogOpen) {
        AddStationDialog(
            onAddStation = { name, url, lang, cat, freq, desc ->
                viewModel.addCustomStation(name, url, lang, cat, freq, desc)
            },
            onDismiss = { isAddStationDialogOpen = false }
        )
    }
}
