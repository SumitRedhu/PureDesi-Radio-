package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.DefaultStations
import com.example.data.model.PlaybackState
import com.example.data.model.PlaybackStatus
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.StationCard
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.StationBrowserContent
import com.example.ui.theme.LocalAdaptiveUiConfig
import com.example.ui.theme.TarangTheme
import com.example.ui.theme.WindowWidthClass
import com.example.ui.theme.computeAdaptiveUiConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdaptiveAccessibilityUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Composable
    private fun TestAdaptiveContainer(
        widthDp: Dp,
        heightDp: Dp,
        systemFontScale: Float,
        isSeniorMode: Boolean = false,
        content: @Composable () -> Unit
    ) {
        val baseDensity = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = baseDensity.density,
                fontScale = systemFontScale
            )
        ) {
            TarangTheme(isSeniorMode = isSeniorMode) {
                Box(modifier = Modifier.size(width = widthDp, height = heightDp)) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val effectiveDensity = LocalDensity.current
                        val adaptiveConfig = computeAdaptiveUiConfig(
                            maxWidth = maxWidth,
                            maxHeight = maxHeight,
                            fontScale = effectiveDensity.fontScale,
                            isSeniorMode = isSeniorMode
                        )
                        CompositionLocalProvider(LocalAdaptiveUiConfig provides adaptiveConfig) {
                            content()
                        }
                    }
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun compactPhone320dp_stationCardEnforces48dpTouchTargetsAndDisplaysLongName() {
        val longStation = DefaultStations.STATIONS.first().copy(
            id = "long_station_1",
            name = "All India Radio Vividh Bharati National Hindi Service Mumbai"
        )

        composeRule.setContent {
            TestAdaptiveContainer(
                widthDp = 320.dp,
                heightDp = 568.dp,
                systemFontScale = 1.0f,
                isSeniorMode = false
            ) {
                StationCard(
                    station = longStation,
                    isCurrentStation = true,
                    playbackStatus = PlaybackStatus.PLAYING,
                    onPlayClick = {},
                    onFavoriteToggle = {}
                )
            }
        }

        composeRule.onNodeWithTag("station_card_long_station_1").assertIsDisplayed()
        composeRule.onNodeWithTag("play_button_long_station_1")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("fav_button_long_station_1")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    @Config(qualifiers = "w400dp-h720dp")
    fun phone360dpAt200PercentFontScale_collapsesSearchOnScrollAndKeepsStationsVisible() {
        val sampleStations = DefaultStations.STATIONS.take(12)
        var measuredEffectiveScale = 0f

        composeRule.setContent {
            TestAdaptiveContainer(
                widthDp = 360.dp,
                heightDp = 640.dp,
                systemFontScale = 2.0f,
                isSeniorMode = false
            ) {
                measuredEffectiveScale = LocalDensity.current.fontScale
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
        }

        // Verify TarangTheme no longer caps Android's 200% font scale to 1.2x
        assertEquals(2.0f, measuredEffectiveScale, 0.01f)

        // Header and search bar start visible and meet >= 48dp touch height
        composeRule.onNodeWithTag("collapsible_search_header").assertIsDisplayed()
        composeRule.onNodeWithTag("open_filter_sheet_button")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)

        // First station card is visible right underneath the header
        composeRule.onNodeWithTag("station_card_${sampleStations.first().id}").assertIsDisplayed()

        // Scroll past the collapsible header to station index 4 (item 0 is header)
        composeRule.onNodeWithTag("stations_list").performScrollToIndex(4)
        composeRule.waitForIdle()

        // Jump-to-Search icon appears in the slim top bar once header scrolls away
        composeRule.onNodeWithTag("scroll_to_search_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)

        // Scrolled station card is clearly displayed on screen
        composeRule.onNodeWithTag("station_card_${sampleStations[3].id}").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w680dp-h440dp-land")
    fun landscapePhone640x360At150PercentFontScale_displaysStationsWithoutClipping() {
        val sampleStations = DefaultStations.STATIONS.take(10)
        var capturedWide = false
        var capturedCompactHeight = false

        composeRule.setContent {
            TestAdaptiveContainer(
                widthDp = 640.dp,
                heightDp = 360.dp,
                systemFontScale = 1.5f,
                isSeniorMode = false
            ) {
                val adaptive = LocalAdaptiveUiConfig.current
                capturedWide = adaptive.isWideScreen
                capturedCompactHeight = adaptive.isCompactHeight
                StationBrowserContent(
                    stations = sampleStations,
                    searchQuery = "",
                    selectedCategory = "All",
                    selectedLanguage = "All",
                    selectedRegion = "All",
                    playbackState = PlaybackState(),
                    isSeniorMode = false
                )
            }
        }

        assertTrue("Landscape 640dp should use wide-screen mode", capturedWide)
        assertTrue("Landscape 360dp height should be compact height", capturedCompactHeight)

        // Scroll slightly to focus purely on station grid in landscape
        composeRule.onNodeWithTag("stations_list").performScrollToIndex(2)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("station_card_${sampleStations[1].id}").assertIsDisplayed()
        composeRule.onNodeWithTag("scroll_to_search_button").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w400dp-h720dp")
    fun seniorModeEnabled_boostsFontScaleEnforces54dpTargetsAndDecluttersMiniPlayer() {
        val sampleStation = DefaultStations.STATIONS.first()
        var effectiveScale = 0f

        composeRule.setContent {
            TestAdaptiveContainer(
                widthDp = 360.dp,
                heightDp = 640.dp,
                systemFontScale = 1.0f,
                isSeniorMode = true
            ) {
                effectiveScale = LocalDensity.current.fontScale
                Column {
                    StationCard(
                        station = sampleStation,
                        isCurrentStation = true,
                        playbackStatus = PlaybackStatus.PLAYING,
                        onPlayClick = {},
                        onFavoriteToggle = {}
                    )
                    MiniPlayerBar(
                        playbackState = PlaybackState(
                            currentStation = sampleStation,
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

        assertTrue("Senior Mode must lift text scale to at least 1.35f", effectiveScale >= 1.35f)

        composeRule.onNodeWithTag("play_button_${sampleStation.id}")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(54.dp)
            .assertHeightIsAtLeast(54.dp)

        composeRule.onNodeWithTag("fav_button_${sampleStation.id}")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(54.dp)
            .assertHeightIsAtLeast(54.dp)

        composeRule.onNodeWithTag("mini_play_pause_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(52.dp)
            .assertHeightIsAtLeast(52.dp)

        composeRule.onNodeWithTag("mini_next_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(52.dp)
            .assertHeightIsAtLeast(52.dp)

        // Secondary decorative shortcut is cleanly hidden in Senior Mode
        composeRule.onNodeWithTag("mini_zen_mode_button").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w880dp-h980dp")
    fun tablet840dp_usesExpandedWidthClassAndRendersStationBrowser() {
        val sampleStations = DefaultStations.STATIONS.take(10)
        var detectedClass = WindowWidthClass.COMPACT

        composeRule.setContent {
            TestAdaptiveContainer(
                widthDp = 840.dp,
                heightDp = 900.dp,
                systemFontScale = 1.2f,
                isSeniorMode = false
            ) {
                detectedClass = LocalAdaptiveUiConfig.current.widthClass
                StationBrowserContent(
                    stations = sampleStations,
                    searchQuery = "",
                    selectedCategory = "All",
                    selectedLanguage = "All",
                    selectedRegion = "All",
                    playbackState = PlaybackState(),
                    isSeniorMode = false
                )
            }
        }

        assertEquals(WindowWidthClass.EXPANDED, detectedClass)
        composeRule.onNodeWithTag("station_card_${sampleStations[0].id}").assertIsDisplayed()
        composeRule.onNodeWithTag("station_card_${sampleStations[1].id}").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w400dp-h720dp")
    fun aboutScreen_seniorModeSwitchTogglesCleanly() {
        var latestSeniorMode = false

        composeRule.setContent {
            var seniorState by remember { mutableStateOf(false) }
            TestAdaptiveContainer(
                widthDp = 360.dp,
                heightDp = 640.dp,
                systemFontScale = 1.0f,
                isSeniorMode = seniorState
            ) {
                AboutScreen(
                    isSeniorMode = seniorState,
                    onSetSeniorMode = { enabled ->
                        seniorState = enabled
                        latestSeniorMode = enabled
                    }
                )
            }
        }

        composeRule.onNodeWithTag("senior_mode_settings_card").assertIsDisplayed()
        composeRule.onNodeWithTag("adaptive_profile_status").assertIsDisplayed()
        composeRule.onNodeWithTag("senior_mode_switch")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        assertTrue("Clicking senior_mode_switch should enable Senior Mode", latestSeniorMode)
    }
}
