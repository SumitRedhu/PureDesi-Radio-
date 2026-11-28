package com.example.ui.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.data.model.DefaultStations
import com.example.data.model.PlaybackState
import com.example.data.model.PlaybackStatus
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.OnlineStationCard
import com.example.ui.components.StationCard
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.StationBrowserContent
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.TarangTheme
import com.example.ui.theme.computeAdaptiveUiConfig

@Preview(
    name = "1. Compact Phone (320dp • 1.0x)",
    widthDp = 320,
    heightDp = 568,
    fontScale = 1.0f,
    showBackground = true
)
@Preview(
    name = "2. Phone Large Text (360dp • 1.5x)",
    widthDp = 360,
    heightDp = 640,
    fontScale = 1.5f,
    showBackground = true
)
@Preview(
    name = "3. Phone Max Text (360dp • 2.0x)",
    widthDp = 360,
    heightDp = 640,
    fontScale = 2.0f,
    showBackground = true
)
@Preview(
    name = "4. Landscape Phone (640x360dp • 1.3x)",
    widthDp = 640,
    heightDp = 360,
    fontScale = 1.3f,
    showBackground = true
)
@Preview(
    name = "5. Expanded Tablet (840dp • 1.2x)",
    widthDp = 840,
    heightDp = 900,
    fontScale = 1.2f,
    showBackground = true
)
annotation class DeviceAndFontPreviews

@Composable
private fun AdaptivePreviewHost(
    isSeniorMode: Boolean = false,
    content: @Composable () -> Unit
) {
    TarangTheme(isSeniorMode = isSeniorMode) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val density = LocalDensity.current
            val adaptiveConfig = computeAdaptiveUiConfig(
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                fontScale = density.fontScale,
                isSeniorMode = isSeniorMode
            )
            CompositionLocalProvider(LocalAdaptiveUiConfig provides adaptiveConfig) {
                content()
            }
        }
    }
}

@DeviceAndFontPreviews
@Composable
fun PreviewStationBrowserStandard() {
    val sampleStations = DefaultStations.STATIONS.take(10)
    AdaptivePreviewHost(isSeniorMode = false) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                StationBrowserContent(
                    stations = sampleStations,
                    searchQuery = "",
                    selectedCategory = "All",
                    selectedLanguage = "All",
                    selectedRegion = "All",
                    playbackState = PlaybackState(
                        currentStation = sampleStations.first(),
                        status = PlaybackStatus.PLAYING
                    ),
                    isSeniorMode = false
                )
            }
            MiniPlayerBar(
                playbackState = PlaybackState(
                    currentStation = sampleStations.first(),
                    status = PlaybackStatus.PLAYING
                ),
                onTogglePlayPause = {},
                onNextStation = {},
                onExpandClick = {},
                onOpenZenMode = {}
            )
        }
    }
}

@DeviceAndFontPreviews
@Composable
fun PreviewStationBrowserSeniorMode() {
    val sampleStations = DefaultStations.STATIONS.take(10)
    AdaptivePreviewHost(isSeniorMode = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                StationBrowserContent(
                    stations = sampleStations,
                    searchQuery = "",
                    selectedCategory = "All",
                    selectedLanguage = "All",
                    selectedRegion = "All",
                    playbackState = PlaybackState(
                        currentStation = sampleStations.first(),
                        status = PlaybackStatus.PLAYING
                    ),
                    isSeniorMode = true
                )
            }
            MiniPlayerBar(
                playbackState = PlaybackState(
                    currentStation = sampleStations.first(),
                    status = PlaybackStatus.PLAYING
                ),
                onTogglePlayPause = {},
                onNextStation = {},
                onExpandClick = {},
                onOpenZenMode = {}
            )
        }
    }
}

@DeviceAndFontPreviews
@Composable
fun PreviewStationCardsComparison() {
    val sampleStation = DefaultStations.STATIONS.first().copy(
        name = "All India Radio Vividh Bharati Mumbai National Broadcast"
    )
    AdaptivePreviewHost(isSeniorMode = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            StationCard(
                station = sampleStation,
                isCurrentStation = true,
                playbackStatus = PlaybackStatus.PLAYING,
                onPlayClick = {},
                onFavoriteToggle = {}
            )
            OnlineStationCard(
                station = sampleStation,
                isCurrentStation = false,
                playbackStatus = PlaybackStatus.IDLE,
                isSaved = false,
                onPlayClick = {},
                onSaveClick = {},
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@DeviceAndFontPreviews
@Composable
fun PreviewAboutAndSeniorSettings() {
    AdaptivePreviewHost(isSeniorMode = true) {
        AboutScreen(isSeniorMode = true, onSetSeniorMode = {})
    }
}
