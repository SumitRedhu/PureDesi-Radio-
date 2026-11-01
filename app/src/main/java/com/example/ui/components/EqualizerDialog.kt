package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.EqualizerManager
import com.example.audio.EqualizerPreset
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EqualizerDialog(onDismiss: () -> Unit) {
    val eqState by EqualizerManager.equalizerState.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("equalizer_dialog"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SlateCardBorder))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header with Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SlateElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "5-Band Equalizer",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = eqState.isEnabled,
                            onCheckedChange = { EqualizerManager.setEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SlateBlack,
                                checkedTrackColor = EmeraldAccent,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = SlateElevated
                            ),
                            modifier = Modifier.testTag("eq_power_switch")
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Presets Horizontal Row
                Text(
                    text = "ACOUSTIC PRESETS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EqualizerPreset.values().forEach { preset ->
                        val isSelected = eqState.currentPreset == preset
                        FilterChip(
                            selected = isSelected,
                            onClick = { EqualizerManager.setPreset(preset) },
                            label = { Text(preset.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SlateElevated,
                                selectedContainerColor = if (preset == EqualizerPreset.RETRO_GOLDEN) EmeraldAccent else CyberCyan,
                                labelColor = TextSecondary,
                                selectedLabelColor = SlateBlack
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = SlateCardBorder,
                                selectedBorderColor = EmeraldAccent,
                                enabled = true,
                                selected = isSelected
                            ),
                            modifier = Modifier.testTag("eq_preset_${preset.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Preset Description Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateElevated),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SlateCardBorder.copy(alpha = 0.5f)))
                ) {
                    Text(
                        text = eqState.currentPreset.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 5 Frequency Band Sliders
                Text(
                    text = "FREQUENCY BANDS (dB)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                val defaultLabels = listOf("60 Hz\nBass", "230 Hz\nWarmth", "910 Hz\nVocal", "3.6 kHz\nPresence", "14 kHz\nTreble")
                val bands = eqState.bandLevels
                val minL = eqState.minLevel.toFloat()
                val maxL = eqState.maxLevel.toFloat()

                bands.forEachIndexed { index, level ->
                    val label = if (index < defaultLabels.size) defaultLabels[index] else "Band ${index + 1}"
                    val db = (level / 100.0) // convert millibels to decibels

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.width(72.dp),
                            lineHeight = 14.sp
                        )

                        Slider(
                            value = level.toFloat(),
                            onValueChange = { newFloat ->
                                EqualizerManager.setBandLevel(index, newFloat.toInt().toShort())
                            },
                            valueRange = minL..maxL,
                            enabled = eqState.isEnabled,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eq_slider_band_$index"),
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldAccent,
                                activeTrackColor = EmeraldAccent,
                                inactiveTrackColor = SlateElevated,
                                disabledThumbColor = TextMuted,
                                disabledActiveTrackColor = SlateElevated
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = String.format("%+.1f dB", db),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (db > 0) EmeraldAccent else if (db < 0) CyberCyan else TextMuted,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(62.dp)
                        )
                    }
                }
            }
        }
    }
}
