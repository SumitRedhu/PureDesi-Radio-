package com.example.audio

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.Equalizer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class EqualizerPreset(val title: String, val description: String) {
    RETRO_GOLDEN("Retro Golden Voice", "Tames high tape hiss & elevates mid-range vocal clarity."),
    CLASSICAL_RAGA("Classical Raga", "Crisp sitar & flute harmonics with grounded tabla resonance."),
    BASS_BOOSTER("Bass Booster", "Powerful low-end punch for Punjabi beats & club hits."),
    DEVOTIONAL_WARMTH("Devotional Warmth", "Gentle, soothing presence for morning Aartis & Kirtan."),
    FLAT("Flat / Natural", "Balanced original broadcast fidelity."),
    CUSTOM("Custom", "User defined 5-band manual adjustments.")
}

data class EqualizerState(
    val isEnabled: Boolean = true,
    val currentPreset: EqualizerPreset = EqualizerPreset.RETRO_GOLDEN,
    val bandLevels: List<Short> = listOf(100, 200, 400, -100, -400), // millibels
    val minLevel: Short = -1500,
    val maxLevel: Short = 1500,
    val bandCount: Short = 5,
    val centerFrequencies: List<Int> = listOf(60000, 230000, 910000, 3600000, 14000000) // milliHertz
)

object EqualizerManager {
    private const val TAG = "EqualizerManager"
    private const val PREFS_NAME = "tarang_equalizer_prefs"
    private const val KEY_ENABLED = "eq_enabled"
    private const val KEY_PRESET = "eq_preset"

    private var equalizer: Equalizer? = null
    private var prefs: SharedPreferences? = null

    private val _equalizerState = MutableStateFlow(EqualizerState())
    val equalizerState: StateFlow<EqualizerState> = _equalizerState.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isEnabled = prefs?.getBoolean(KEY_ENABLED, true) ?: true
        val savedPresetName = prefs?.getString(KEY_PRESET, EqualizerPreset.RETRO_GOLDEN.name)
        val preset = try {
            EqualizerPreset.valueOf(savedPresetName ?: EqualizerPreset.RETRO_GOLDEN.name)
        } catch (_: Exception) {
            EqualizerPreset.RETRO_GOLDEN
        }

        _equalizerState.update {
            it.copy(
                isEnabled = isEnabled,
                currentPreset = preset,
                bandLevels = getPresetLevels(preset)
            )
        }
    }

    fun attachAudioSession(audioSessionId: Int) {
        if (audioSessionId == 0) return

        try {
            release()
            val eq = Equalizer(0, audioSessionId).apply {
                enabled = _equalizerState.value.isEnabled
            }

            val numBands = eq.numberOfBands
            val range = eq.bandLevelRange
            val minRange = range[0]
            val maxRange = range[1]

            val centerFreqs = mutableListOf<Int>()
            for (i in 0 until numBands) {
                centerFreqs.add(eq.getCenterFreq(i.toShort()))
            }

            equalizer = eq

            _equalizerState.update {
                it.copy(
                    bandCount = numBands,
                    minLevel = minRange,
                    maxLevel = maxRange,
                    centerFrequencies = centerFreqs
                )
            }

            applyCurrentStateToHardware()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to attach Equalizer to session $audioSessionId", e)
        }
    }

    fun setEnabled(enabled: Boolean) {
        _equalizerState.update { it.copy(isEnabled = enabled) }
        prefs?.edit()?.putBoolean(KEY_ENABLED, enabled)?.apply()
        try {
            equalizer?.enabled = enabled
        } catch (e: Exception) {
            Log.e(TAG, "Error toggling equalizer enabled", e)
        }
    }

    fun setPreset(preset: EqualizerPreset) {
        val levels = getPresetLevels(preset)
        _equalizerState.update {
            it.copy(
                currentPreset = preset,
                bandLevels = levels
            )
        }
        prefs?.edit()?.putString(KEY_PRESET, preset.name)?.apply()
        applyCurrentStateToHardware()
    }

    fun setBandLevel(bandIndex: Int, level: Short) {
        val currentLevels = _equalizerState.value.bandLevels.toMutableList()
        if (bandIndex in currentLevels.indices) {
            currentLevels[bandIndex] = level
            _equalizerState.update {
                it.copy(
                    currentPreset = EqualizerPreset.CUSTOM,
                    bandLevels = currentLevels
                )
            }
            prefs?.edit()?.putString(KEY_PRESET, EqualizerPreset.CUSTOM.name)?.apply()
            try {
                equalizer?.setBandLevel(bandIndex.toShort(), level)
            } catch (e: Exception) {
                Log.e(TAG, "Error setting band $bandIndex to $level", e)
            }
        }
    }

    private fun applyCurrentStateToHardware() {
        val eq = equalizer ?: return
        val state = _equalizerState.value
        try {
            eq.enabled = state.isEnabled
            val bandsToSet = minOf(eq.numberOfBands.toInt(), state.bandLevels.size)
            for (i in 0 until bandsToSet) {
                val clamped = state.bandLevels[i].coerceIn(state.minLevel, state.maxLevel)
                eq.setBandLevel(i.toShort(), clamped)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error applying state to hardware equalizer", e)
        }
    }

    private fun getPresetLevels(preset: EqualizerPreset): List<Short> {
        return when (preset) {
            EqualizerPreset.RETRO_GOLDEN -> listOf(100, 250, 450, -100, -350)
            EqualizerPreset.CLASSICAL_RAGA -> listOf(300, -100, 200, 400, 300)
            EqualizerPreset.BASS_BOOSTER -> listOf(500, 350, 50, 0, 100)
            EqualizerPreset.DEVOTIONAL_WARMTH -> listOf(250, 150, 300, 150, -50)
            EqualizerPreset.FLAT -> listOf(0, 0, 0, 0, 0)
            EqualizerPreset.CUSTOM -> _equalizerState.value.bandLevels
        }
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Exception) {}
        equalizer = null
    }
}
