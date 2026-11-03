package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.EqualizerManager
import com.example.audio.EqualizerPreset
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import java.util.Locale
import kotlin.math.sin

/**
 * Interactive Equalizer visualization and tone controls using Material3 Sliders,
 * integrated directly into the playback screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackEqualizerSection(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    onOpenStudioConsole: (() -> Unit)? = null
) {
    val eqState by EqualizerManager.equalizerState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var isPrecision5BandMode by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(true) }

    // Derive Bass, Mid, Treble levels in dB from bandLevels
    val bandLevels = eqState.bandLevels
    val bassDb = if (bandLevels.size >= 2) {
        ((bandLevels[0] + bandLevels[1]) / 2f) / 100f
    } else 0f

    val midDb = if (bandLevels.size >= 3) {
        bandLevels[2] / 100f
    } else 0f

    val trebleDb = if (bandLevels.size >= 5) {
        ((bandLevels[3] + bandLevels[4]) / 2f) / 100f
    } else 0f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("playback_equalizer_section"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateElevated),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (eqState.isEnabled) EmeraldAccent.copy(alpha = 0.45f) else SlateCardBorder
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (eqState.isEnabled) EmeraldAccent.copy(alpha = 0.18f) else SlateBlack
                            )
                            .border(
                                1.dp,
                                if (eqState.isEnabled) EmeraldAccent.copy(alpha = 0.5f) else SlateCardBorder,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Equalizer",
                            tint = if (eqState.isEnabled) EmeraldAccent else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Acoustic Equalizer",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (eqState.isEnabled) EmeraldAccent.copy(alpha = 0.15f) else SlateBlack
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (eqState.isEnabled) eqState.currentPreset.title else "Bypassed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (eqState.isEnabled) EmeraldAccent else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = if (eqState.isEnabled) "Real-time hardware DSP tuning" else "Original stream fidelity",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onOpenStudioConsole != null) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenStudioConsole()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("open_studio_console_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Open Studio Console",
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Reset to flat button
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            EqualizerManager.setPreset(EqualizerPreset.FLAT)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("eq_reset_flat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset EQ to Flat",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Master DSP On/Off Switch
                    Switch(
                        checked = eqState.isEnabled,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            EqualizerManager.setEnabled(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SlateBlack,
                            checkedTrackColor = EmeraldAccent,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = SlateBlack
                        ),
                        modifier = Modifier
                            .testTag("inline_eq_power_switch")
                            .padding(horizontal = 4.dp)
                    )

                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Real-Time Dynamic Frequency Response Visualization Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SlateBlack)
                            .border(1.dp, SlateCardBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        RealTimeFrequencyVisualizer(
                            bandLevels = eqState.bandLevels,
                            minLevel = eqState.minLevel.toFloat(),
                            maxLevel = eqState.maxLevel.toFloat(),
                            isEnabled = eqState.isEnabled,
                            isPlaying = isPlaying
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Smart Auto-Tuned Status Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (eqState.isCustomForStation) CyberCyan.copy(alpha = 0.12f)
                                else EmeraldAccent.copy(alpha = 0.12f)
                            )
                            .border(
                                1.dp,
                                if (eqState.isCustomForStation) CyberCyan.copy(alpha = 0.35f)
                                else EmeraldAccent.copy(alpha = 0.35f),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (eqState.isCustomForStation) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (eqState.isCustomForStation) CyberCyan else EmeraldAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (eqState.isCustomForStation) "Per-Station Custom Tuning Active" else "Smart Auto-Tuned: ${eqState.autoTuneLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (eqState.isCustomForStation) CyberCyan else EmeraldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = eqState.autoTuneReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (eqState.isCustomForStation) {
                            Text(
                                text = "Reset Auto",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        EqualizerManager.resetStationToAuto(category = "", language = "")
                                    }
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Quick Chips Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EqualizerPreset.values().forEach { preset ->
                            val isSelected = eqState.currentPreset == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    EqualizerManager.setPreset(preset)
                                },
                                label = {
                                    Text(
                                        text = preset.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = SlateSurface,
                                    selectedContainerColor = if (preset == EqualizerPreset.RETRO_GOLDEN) EmeraldAccent else CyberCyan,
                                    labelColor = TextSecondary,
                                    selectedLabelColor = SlateBlack
                                ),
                                shape = RoundedCornerShape(8.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = SlateCardBorder,
                                    selectedBorderColor = if (preset == EqualizerPreset.RETRO_GOLDEN) EmeraldAccent else CyberCyan,
                                    enabled = true,
                                    selected = isSelected
                                ),
                                modifier = Modifier.testTag("inline_eq_preset_${preset.name}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode Selector Bar: 3-Band Tone (Bass/Mid/Treble) vs 5-Band Studio Precision
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SlateSurface)
                            .border(1.dp, SlateCardBorder, RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!isPrecision5BandMode) EmeraldAccent.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isPrecision5BandMode = false
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "3-BAND TONE (BASS / MID / TREBLE)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!isPrecision5BandMode) EmeraldAccent else TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isPrecision5BandMode) CyberCyan.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isPrecision5BandMode = true
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "5-BAND STUDIO CONSOLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPrecision5BandMode) CyberCyan else TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Sliders Section
                    if (!isPrecision5BandMode) {
                        // 3-Band Material 3 Sliders: Bass / Mid / Treble
                        FrequencyBandSlider(
                            title = "BASS",
                            subtitle = "60 Hz - 230 Hz • Low End & Tabla Punch",
                            icon = Icons.Default.Speaker,
                            levelDb = bassDb,
                            accentColor = EmeraldAccent,
                            isEnabled = eqState.isEnabled,
                            testTag = "slider_bass",
                            onLevelChange = { newDb ->
                                val millibels = (newDb * 100).toInt().toShort()
                                EqualizerManager.setBassLevel(millibels)
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        FrequencyBandSlider(
                            title = "MID / VOCALS",
                            subtitle = "910 Hz • Voice Clarity & Sitar Resonance",
                            icon = Icons.Default.Mic,
                            levelDb = midDb,
                            accentColor = CyberCyan,
                            isEnabled = eqState.isEnabled,
                            testTag = "slider_mid",
                            onLevelChange = { newDb ->
                                val millibels = (newDb * 100).toInt().toShort()
                                EqualizerManager.setMidLevel(millibels)
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        FrequencyBandSlider(
                            title = "TREBLE",
                            subtitle = "3.6 kHz - 14 kHz • Harmonics, Flute & Air",
                            icon = Icons.Default.Waves,
                            levelDb = trebleDb,
                            accentColor = WarningAmber,
                            isEnabled = eqState.isEnabled,
                            testTag = "slider_treble",
                            onLevelChange = { newDb ->
                                val millibels = (newDb * 100).toInt().toShort()
                                EqualizerManager.setTrebleLevel(millibels)
                            }
                        )
                    } else {
                        // 5-Band Studio Mixer Console (Compact Side-by-Side Vertical Faders)
                        StudioFiveBandRack(
                            bandLevels = eqState.bandLevels,
                            minLevel = eqState.minLevel.toFloat(),
                            maxLevel = eqState.maxLevel.toFloat(),
                            isEnabled = eqState.isEnabled,
                            onBandChange = { index, millibels ->
                                EqualizerManager.setBandLevel(index, millibels)
                            }
                        )
                    }
                }
            }
        }
    }
}

internal data class FiveBandMeta(
    val freq: String,
    val name: String,
    val color: Color
)

/**
 * Compact 5-Band Studio Mixer Rack.
 * Displays 5 vertical faders side-by-side inside a single sleek studio rack card (~145dp total height),
 * fitting completely on screen without overextending or requiring vertical scrolling.
 */
@Composable
internal fun StudioFiveBandRack(
    bandLevels: List<Short>,
    minLevel: Float,
    maxLevel: Float,
    isEnabled: Boolean,
    onBandChange: (Int, Short) -> Unit,
    modifier: Modifier = Modifier
) {
    val fiveBandMeta = listOf(
        FiveBandMeta("60 Hz", "SUB-BASS", EmeraldAccent),
        FiveBandMeta("230 Hz", "WARMTH", EmeraldAccent),
        FiveBandMeta("910 Hz", "VOCAL", CyberCyan),
        FiveBandMeta("3.6 kHz", "PRESENCE", WarningAmber),
        FiveBandMeta("14 kHz", "TREBLE", WarningAmber)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_five_band_rack"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(SlateCardBorder)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STUDIO MIXER CONSOLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 0.8.sp,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "TAP / DRAG FADERS",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isEnabled) CyberCyan else TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bandLevels.forEachIndexed { index, level ->
                    val meta = fiveBandMeta.getOrElse(index) {
                        FiveBandMeta("B${index + 1}", "BAND", EmeraldAccent)
                    }
                    StudioVerticalFader(
                        bandIndex = index,
                        level = level,
                        minLevel = minLevel,
                        maxLevel = maxLevel,
                        freq = meta.freq,
                        name = meta.name,
                        accentColor = meta.color,
                        isEnabled = isEnabled,
                        onLevelChange = { newLevel ->
                            onBandChange(index, newLevel.toInt().toShort())
                        }
                    )
                }
            }
        }
    }
}

/**
 * Individual vertical channel strip fader with smooth tap & drag support,
 * center 0 dB notch line, live dB badge, and tactile haptic feedback.
 */
@Composable
internal fun StudioVerticalFader(
    bandIndex: Int,
    level: Short,
    minLevel: Float,
    maxLevel: Float,
    freq: String,
    name: String,
    accentColor: Color,
    isEnabled: Boolean,
    onLevelChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val db = level / 100.0
    val range = (maxLevel - minLevel).coerceAtLeast(1f)
    val fraction = ((level - minLevel) / range).coerceIn(0f, 1f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(52.dp)
    ) {
        // dB Readout Badge
        Text(
            text = String.format(Locale.ROOT, "%+.1f", db),
            style = MaterialTheme.typography.labelSmall,
            color = when {
                !isEnabled -> TextMuted
                db > 0 -> accentColor
                db < 0 -> CyberCyan
                else -> TextSecondary
            },
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Vertical Slider Channel Track
        BoxWithConstraints(
            modifier = Modifier
                .width(32.dp)
                .height(96.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SlateBlack)
                .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp))
                .pointerInput(isEnabled) {
                    if (!isEnabled) return@pointerInput
                    detectTapGestures { offset ->
                        val trackHeightPx = size.height.toFloat()
                        val newFraction = (1f - (offset.y / trackHeightPx)).coerceIn(0f, 1f)
                        val newLevel = minLevel + newFraction * range
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLevelChange(newLevel)
                    }
                }
                .pointerInput(isEnabled) {
                    if (!isEnabled) return@pointerInput
                    detectVerticalDragGestures { change, dragAmount ->
                        change.consume()
                        val trackHeightPx = size.height.toFloat()
                        val deltaFraction = -dragAmount / trackHeightPx
                        val newLevel = (level + deltaFraction * range).coerceIn(minLevel, maxLevel)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLevelChange(newLevel)
                    }
                }
                .testTag("eq_fader_$bandIndex"),
            contentAlignment = Alignment.BottomCenter
        ) {
            val totalHeight = maxHeight
            val thumbY = totalHeight * (1f - fraction)

            // Center Zero-dB Reference Notch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .height(1.dp)
                    .background(Color(0xFF333E48))
            )

            // Active Track Fill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight * fraction)
                    .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    .background(
                        if (isEnabled) {
                            Brush.verticalGradient(
                                listOf(accentColor.copy(alpha = 0.45f), accentColor.copy(alpha = 0.12f))
                            )
                        } else {
                            Brush.verticalGradient(listOf(Color.Gray.copy(alpha = 0.2f), Color.Transparent))
                        }
                    )
            )

            // Draggable Knob / Thumb
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (thumbY - 12.dp).coerceAtLeast(0.dp))
                    .size(width = 28.dp, height = 22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isEnabled) SlateElevated else SlateBlack)
                    .border(
                        1.5.dp,
                        if (isEnabled) accentColor else Color.Gray,
                        RoundedCornerShape(7.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Grip Line on Knob
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(if (isEnabled) accentColor else Color.Gray)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Frequency Label
        Text(
            text = freq,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            fontSize = 11.sp
        )

        // Band Role Name
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 8.5.sp,
            letterSpacing = 0.6.sp
        )
    }
}

/**
 * Individual Material 3 Slider for a frequency band with custom color styling,
 * real-time dB numerical badge, and tactile haptics.
 */
@Composable
internal fun FrequencyBandSlider(
    title: String,
    subtitle: String,
    icon: ImageVector,
    levelDb: Float,
    accentColor: Color,
    isEnabled: Boolean,
    testTag: String,
    onLevelChange: (Float) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SlateSurface)
            .border(1.dp, SlateCardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isEnabled) accentColor else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isEnabled) TextPrimary else TextMuted,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            // Real-time dB Readout Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (isEnabled) accentColor.copy(alpha = 0.16f) else SlateBlack
                    )
                    .border(
                        1.dp,
                        if (isEnabled) accentColor.copy(alpha = 0.35f) else SlateCardBorder,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = String.format(Locale.ROOT, "%+.1f dB", levelDb),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isEnabled) accentColor else TextMuted,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Material 3 Slider with -15 dB to +15 dB Range
        Slider(
            value = levelDb.coerceIn(-15f, 15f),
            onValueChange = { newVal ->
                if (isEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onLevelChange(newVal)
                }
            },
            valueRange = -15f..15f,
            steps = 29, // 1 dB discrete stops
            enabled = isEnabled,
            colors = SliderDefaults.colors(
                thumbColor = if (isEnabled) accentColor else TextMuted,
                activeTrackColor = if (isEnabled) accentColor else SlateCardBorder,
                inactiveTrackColor = SlateBlack,
                disabledThumbColor = TextMuted,
                disabledActiveTrackColor = SlateCardBorder,
                disabledInactiveTrackColor = SlateBlack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

/**
 * Real-time reactive audio frequency response canvas.
 * Draws an organic frequency spectrum and smooth bezier curve reacting in real-time
 * to slider adjustments and audio stream playback.
 */
@Composable
internal fun RealTimeFrequencyVisualizer(
    bandLevels: List<Short>,
    minLevel: Float,
    maxLevel: Float,
    isEnabled: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "EQVibration")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val midY = h / 2f

        // Draw Reference Grid Lines
        val gridLineColor = Color(0xFF1E242C)
        drawLine(gridLineColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
        drawLine(Color(0xFF2C3742), Offset(0f, midY), Offset(w, midY), strokeWidth = 1.5f) // 0 dB line
        drawLine(gridLineColor, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)

        if (bandLevels.isEmpty()) return@Canvas

        val range = (maxLevel - minLevel).coerceAtLeast(1f)

        // 1. Draw spectrum bars whose height matches the frequency response curve in real-time
        val barCount = 25
        val barSpacing = w / barCount
        val barWidth = (barSpacing * 0.55f).coerceAtLeast(2f)

        for (i in 0 until barCount) {
            val fracX = i.toFloat() / (barCount - 1)
            // Interpolate target level from bandLevels based on fractional position
            val floatIndex = fracX * (bandLevels.size - 1)
            val leftIdx = floatIndex.toInt().coerceIn(0, bandLevels.size - 1)
            val rightIdx = (leftIdx + 1).coerceIn(0, bandLevels.size - 1)
            val subFrac = floatIndex - leftIdx
            val interpolatedLevel = bandLevels[leftIdx] * (1f - subFrac) + bandLevels[rightIdx] * subFrac

            val normalizedGain = if (isEnabled) {
                ((interpolatedLevel - minLevel) / range).coerceIn(0.05f, 0.95f)
            } else 0.5f

            // Add dynamic organic micro-flutter when audio is actively playing
            val dynamicFlutter = if (isPlaying && isEnabled) {
                val wave = sin(phase + fracX * 6.0).toFloat() * 0.12f * normalizedGain
                (wave).coerceIn(-0.1f, 0.1f)
            } else 0f

            val finalRatio = (normalizedGain + dynamicFlutter).coerceIn(0.08f, 0.98f)
            val barHeight = h * finalRatio
            val x = i * barSpacing + (barSpacing - barWidth) / 2f
            val y = h - barHeight

            val barColor = if (isEnabled) {
                when {
                    fracX < 0.35f -> EmeraldAccent.copy(alpha = 0.55f)
                    fracX < 0.7f -> CyberCyan.copy(alpha = 0.55f)
                    else -> WarningAmber.copy(alpha = 0.55f)
                }
            } else {
                Color.DarkGray.copy(alpha = 0.25f)
            }

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }

        // 2. Draw Smooth Bezier Spline on top
        val points = mutableListOf<Offset>()
        bandLevels.forEachIndexed { index, level ->
            val normalizedX = (index + 0.5f) / bandLevels.size * w
            val ratio = if (isEnabled) (level - minLevel) / range else 0.5f
            val y = h - (ratio * h)
            points.add(Offset(normalizedX, y))
        }

        val curvePath = Path().apply {
            moveTo(0f, points.first().y)
            lineTo(points.first().x, points.first().y)

            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val controlX = (p0.x + p1.x) / 2f
                cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
            }
            lineTo(w, points.last().y)
        }

        // Glowing Gradient Stroke
        val strokeGradient = Brush.horizontalGradient(
            colors = if (isEnabled) {
                listOf(EmeraldAccent, CyberCyan, WarningAmber)
            } else {
                listOf(Color.Gray, Color.DarkGray)
            }
        )

        drawPath(
            path = curvePath,
            brush = strokeGradient,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw frequency node points
        points.forEach { point ->
            drawCircle(
                color = if (isEnabled) SlateBlack else Color.DarkGray,
                radius = 4.dp.toPx(),
                center = point
            )
            drawCircle(
                color = if (isEnabled) EmeraldAccent else Color.Gray,
                radius = 2.5.dp.toPx(),
                center = point
            )
        }
    }
}
