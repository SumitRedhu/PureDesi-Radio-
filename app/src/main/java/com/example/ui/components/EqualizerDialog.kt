package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.EqualizerManager
import com.example.audio.EqualizerPreset
import com.example.data.model.Station
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

/**
 * Unified Studio Equalizer Dialog.
 * Provides the identical high-fidelity acoustic controls, real-time frequency visualizer,
 * smart per-station auto-tune profile, and compact 3-band & 5-band modes whether opened
 * from the Home screen or from an active station stream.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerDialog(
    onDismiss: () -> Unit,
    activeStation: Station? = null,
    isPlaying: Boolean = false
) {
    val eqState by EqualizerManager.equalizerState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    var isPrecision5BandMode by remember { mutableStateOf(false) }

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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(TextMuted.copy(alpha = 0.5f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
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
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Acoustic Equalizer",
                                style = MaterialTheme.typography.titleLarge,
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
                            text = if (activeStation != null) "Live DSP • ${activeStation.name}" else "Global Acoustic DSP • All Stations",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (eqState.isEnabled) EmeraldAccent else TextMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Reset to flat button
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            EqualizerManager.setPreset(EqualizerPreset.FLAT)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("dialog_eq_reset_flat_button")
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
                            .testTag("dialog_eq_power_switch")
                            .padding(horizontal = 4.dp)
                    )

                    // Close Button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("close_equalizer_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real-Time Dynamic Frequency Response Visualization Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateBlack)
                    .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp))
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

            // Smart Auto-Tuned Status Pill / Station Profile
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
                        val title = if (activeStation != null) {
                            if (eqState.isCustomForStation) "Tuned for ${activeStation.name}"
                            else "Smart Auto-Tuned: ${eqState.autoTuneLabel}"
                        } else {
                            if (eqState.isCustomForStation) "Global Custom Tuning Active"
                            else "Smart Acoustic Profile: ${eqState.autoTuneLabel}"
                        }

                        val subtitle = if (activeStation != null) {
                            eqState.autoTuneReason
                        } else {
                            "Hardware DSP applies automatically across all radio stations"
                        }

                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (eqState.isCustomForStation) CyberCyan else EmeraldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = subtitle,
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
                                EqualizerManager.resetStationToAuto(
                                    category = activeStation?.category ?: "",
                                    language = activeStation?.language ?: ""
                                )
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
                            containerColor = SlateElevated,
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
                        modifier = Modifier.testTag("dialog_eq_preset_${preset.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Preset Description Pill
            Text(
                text = eqState.currentPreset.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SlateElevated)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mode Selector Bar: 3-Band Tone vs 5-Band Studio Console
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SlateElevated)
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
                    testTag = "dialog_slider_bass",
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
                    testTag = "dialog_slider_mid",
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
                    testTag = "dialog_slider_treble",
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
