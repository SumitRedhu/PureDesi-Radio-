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
    val centerFrequencies: List<Int> = listOf(60000, 230000, 910000, 3600000, 14000000), // milliHertz
    val activeStationId: String? = null,
    val activeStationName: String? = null,
    val autoTuneLabel: String = "Retro Golden Voice",
    val autoTuneReason: String = "Balanced for Indian broadcast radio",
    val isCustomForStation: Boolean = false,
    val rememberPerStation: Boolean = true
)

object EqualizerManager {
    private const val TAG = "EqualizerManager"
    private const val PREFS_NAME = "tarang_equalizer_prefs"
    private const val KEY_ENABLED = "eq_enabled"
    private const val KEY_PRESET = "eq_preset"
    private const val KEY_REMEMBER_PER_STATION = "eq_remember_per_station"

    private var equalizer: Equalizer? = null
    private var prefs: SharedPreferences? = null

    private val _equalizerState = MutableStateFlow(EqualizerState())
    val equalizerState: StateFlow<EqualizerState> = _equalizerState.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isEnabled = prefs?.getBoolean(KEY_ENABLED, true) ?: true
        val savedPresetName = prefs?.getString(KEY_PRESET, EqualizerPreset.RETRO_GOLDEN.name)
        val rememberPerStation = prefs?.getBoolean(KEY_REMEMBER_PER_STATION, true) ?: true
        val preset = try {
            EqualizerPreset.valueOf(savedPresetName ?: EqualizerPreset.RETRO_GOLDEN.name)
        } catch (_: Exception) {
            EqualizerPreset.RETRO_GOLDEN
        }

        _equalizerState.update {
            it.copy(
                isEnabled = isEnabled,
                currentPreset = preset,
                bandLevels = getPresetLevels(preset),
                rememberPerStation = rememberPerStation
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

    /**
     * Applies station-linked smart preset or restores user custom settings for this specific station.
     */
    fun applyStationProfile(
        stationId: String,
        stationName: String,
        category: String,
        language: String
    ) {
        val sp = prefs
        val rememberEnabled = _equalizerState.value.rememberPerStation

        if (sp != null && rememberEnabled) {
            val customKey = "station_eq_${stationId}_custom"
            if (sp.getBoolean(customKey, false)) {
                val savedPresetName = sp.getString("station_eq_${stationId}_preset", EqualizerPreset.CUSTOM.name)
                val preset = try {
                    EqualizerPreset.valueOf(savedPresetName ?: EqualizerPreset.CUSTOM.name)
                } catch (_: Exception) {
                    EqualizerPreset.CUSTOM
                }

                val levels = mutableListOf<Short>()
                for (i in 0 until 5) {
                    val lvl = sp.getInt("station_eq_${stationId}_band_$i", 0).toShort()
                    levels.add(lvl)
                }

                _equalizerState.update {
                    it.copy(
                        activeStationId = stationId,
                        activeStationName = stationName,
                        currentPreset = preset,
                        bandLevels = if (preset == EqualizerPreset.CUSTOM) levels else getPresetLevels(preset),
                        autoTuneLabel = "Custom for $stationName",
                        autoTuneReason = "Saved acoustic tuning for $stationName",
                        isCustomForStation = true
                    )
                }
                applyCurrentStateToHardware()
                return
            }
        }

        // Intelligently auto-detect optimal preset from genre/language
        val (autoPreset, reason) = detectPresetForStation(category, language, stationName)
        val levels = getPresetLevels(autoPreset)

        _equalizerState.update {
            it.copy(
                activeStationId = stationId,
                activeStationName = stationName,
                currentPreset = autoPreset,
                bandLevels = levels,
                autoTuneLabel = autoPreset.title,
                autoTuneReason = reason,
                isCustomForStation = false
            )
        }
        applyCurrentStateToHardware()
    }

    /**
     * Reset current station to intelligent auto-tuning
     */
    fun resetStationToAuto(category: String, language: String) {
        val stationId = _equalizerState.value.activeStationId ?: return
        val stationName = _equalizerState.value.activeStationName ?: "Station"
        prefs?.edit()?.remove("station_eq_${stationId}_custom")?.apply()

        val (autoPreset, reason) = detectPresetForStation(category, language, stationName)
        val levels = getPresetLevels(autoPreset)

        _equalizerState.update {
            it.copy(
                currentPreset = autoPreset,
                bandLevels = levels,
                autoTuneLabel = autoPreset.title,
                autoTuneReason = reason,
                isCustomForStation = false
            )
        }
        applyCurrentStateToHardware()
    }

    private fun detectPresetForStation(category: String, language: String, stationName: String): Pair<EqualizerPreset, String> {
        val text = "$category $language $stationName".lowercase()
        return when {
            text.contains("punjabi") || text.contains("bhangra") || text.contains("club") || text.contains("party") || text.contains("bass") ->
                Pair(EqualizerPreset.BASS_BOOSTER, "Auto-tuned for heavy Punjabi bass & lively beats")

            text.contains("devotional") || text.contains("bhakti") || text.contains("gurbani") || text.contains("aarti") || text.contains("kirtan") || text.contains("shabad") ->
                Pair(EqualizerPreset.DEVOTIONAL_WARMTH, "Warm acoustic depth for chants & morning prayers")

            text.contains("classical") || text.contains("carnatic") || text.contains("raga") || text.contains("ghazal") || text.contains("sitar") || text.contains("sufi") ->
                Pair(EqualizerPreset.CLASSICAL_RAGA, "Crisp sitar & flute harmonics with grounded tabla resonance")

            text.contains("retro") || text.contains("vividh") || text.contains("air") || text.contains("vintage") || text.contains("oldies") || text.contains("90s") || text.contains("gold") ->
                Pair(EqualizerPreset.RETRO_GOLDEN, "Tames tape broadcast hiss & clarifies vintage vocals")

            else ->
                Pair(EqualizerPreset.RETRO_GOLDEN, "Elevates mid-range vocal clarity for radio broadcast")
        }
    }

    fun setRememberPerStation(enabled: Boolean) {
        _equalizerState.update { it.copy(rememberPerStation = enabled) }
        prefs?.edit()?.putBoolean(KEY_REMEMBER_PER_STATION, enabled)?.apply()
    }

    private fun saveForCurrentStationIfEnabled() {
        val stationId = _equalizerState.value.activeStationId ?: return
        val sp = prefs ?: return
        if (!_equalizerState.value.rememberPerStation) return

        val editor = sp.edit()
        editor.putBoolean("station_eq_${stationId}_custom", true)
        editor.putString("station_eq_${stationId}_preset", _equalizerState.value.currentPreset.name)
        val levels = _equalizerState.value.bandLevels
        for (i in levels.indices) {
            editor.putInt("station_eq_${stationId}_band_$i", levels[i].toInt())
        }
        editor.apply()

        val name = _equalizerState.value.activeStationName ?: "Station"
        _equalizerState.update {
            it.copy(
                isCustomForStation = true,
                autoTuneLabel = "Custom for $name",
                autoTuneReason = "Saved automatically for this station"
            )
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
        saveForCurrentStationIfEnabled()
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
            saveForCurrentStationIfEnabled()
            try {
                equalizer?.setBandLevel(bandIndex.toShort(), level)
            } catch (e: Exception) {
                Log.e(TAG, "Error setting band $bandIndex to $level", e)
            }
        }
    }

    fun setBassLevel(level: Short) {
        val currentLevels = _equalizerState.value.bandLevels.toMutableList()
        if (currentLevels.size >= 2) {
            currentLevels[0] = level
            val mid = if (currentLevels.size > 2) currentLevels[2] else 0
            currentLevels[1] = ((level.toInt() * 0.75f + mid.toInt() * 0.25f).toInt().toShort())
            _equalizerState.update {
                it.copy(
                    currentPreset = EqualizerPreset.CUSTOM,
                    bandLevels = currentLevels
                )
            }
            prefs?.edit()?.putString(KEY_PRESET, EqualizerPreset.CUSTOM.name)?.apply()
            saveForCurrentStationIfEnabled()
            applyCurrentStateToHardware()
        }
    }

    fun setMidLevel(level: Short) {
        val currentLevels = _equalizerState.value.bandLevels.toMutableList()
        if (currentLevels.size >= 3) {
            currentLevels[2] = level
            _equalizerState.update {
                it.copy(
                    currentPreset = EqualizerPreset.CUSTOM,
                    bandLevels = currentLevels
                )
            }
            prefs?.edit()?.putString(KEY_PRESET, EqualizerPreset.CUSTOM.name)?.apply()
            saveForCurrentStationIfEnabled()
            applyCurrentStateToHardware()
        }
    }

    fun setTrebleLevel(level: Short) {
        val currentLevels = _equalizerState.value.bandLevels.toMutableList()
        if (currentLevels.size >= 5) {
            currentLevels[4] = level
            val mid = currentLevels[2]
            currentLevels[3] = ((level.toInt() * 0.75f + mid.toInt() * 0.25f).toInt().toShort())
            _equalizerState.update {
                it.copy(
                    currentPreset = EqualizerPreset.CUSTOM,
                    bandLevels = currentLevels
                )
            }
            prefs?.edit()?.putString(KEY_PRESET, EqualizerPreset.CUSTOM.name)?.apply()
            saveForCurrentStationIfEnabled()
            applyCurrentStateToHardware()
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
