package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.StreamRecorder
import com.example.data.local.AccessibilityPreferences
import com.example.data.model.PlaybackState
import com.example.data.model.Recording
import com.example.data.model.Station
import com.example.data.repository.RadioRepository
import com.example.service.RadioPlaybackService
import com.example.service.RadioPlayerManager
import com.example.data.remote.RadioBrowserApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RadioViewModel(
    private val repository: RadioRepository,
    private val accessibilityPreferences: AccessibilityPreferences? = null
) : ViewModel() {

    private val _fallbackSeniorMode = MutableStateFlow(false)
    val isSeniorMode: StateFlow<Boolean> = accessibilityPreferences?.isSeniorModeFlow
        ?.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        ) ?: _fallbackSeniorMode.asStateFlow()

    fun setSeniorMode(enabled: Boolean) {
        viewModelScope.launch {
            if (accessibilityPreferences != null) {
                accessibilityPreferences.setSeniorMode(enabled)
            } else {
                _fallbackSeniorMode.value = enabled
            }
        }
    }

    fun toggleSeniorMode() {
        setSeniorMode(!isSeniorMode.value)
    }

    // Online Radio-Browser Community Directory (1,000+ Indian stations)
    private val _onlineStations = MutableStateFlow<List<Station>>(emptyList())
    val onlineStations: StateFlow<List<Station>> = _onlineStations.asStateFlow()

    private val _isOnlineLoading = MutableStateFlow(false)
    val isOnlineLoading: StateFlow<Boolean> = _isOnlineLoading.asStateFlow()

    private val _onlineError = MutableStateFlow<String?>(null)
    val onlineError: StateFlow<String?> = _onlineError.asStateFlow()

    private val _onlineQuery = MutableStateFlow("")
    val onlineQuery: StateFlow<String> = _onlineQuery.asStateFlow()

    private val _savedOnlineIds = MutableStateFlow<Set<String>>(emptySet())
    val savedOnlineIds: StateFlow<Set<String>> = _savedOnlineIds.asStateFlow()

    private var onlineSearchJob: Job? = null

    val playbackState: StateFlow<PlaybackState> = RadioPlayerManager.playbackState

    val allStations: StateFlow<List<Station>> = repository.allStations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteStations: StateFlow<List<Station>> = repository.favoriteStations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentStations: StateFlow<List<Station>> = repository.recentStations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allRecordings: StateFlow<List<Recording>> = repository.allRecordings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var recordingMediaPlayer: MediaPlayer? = null
    private val _playingRecordingId = MutableStateFlow<String?>(null)
    val playingRecordingId: StateFlow<String?> = _playingRecordingId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("All")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedRegion = MutableStateFlow("All")
    val selectedRegion: StateFlow<String> = _selectedRegion.asStateFlow()

    private val _selectedOnlineCountryCode = MutableStateFlow("IN")
    val selectedOnlineCountryCode: StateFlow<String> = _selectedOnlineCountryCode.asStateFlow()

    init {
        loadPopularOnlineStations("IN")
    }

    private data class RegionRule(
        val matchesRegion: (String) -> Boolean,
        val matchesStation: (Station) -> Boolean
    )

    private val regionRules = listOf(
        RegionRule(
            matchesRegion = { it.contains("National", ignoreCase = true) || it == "India" },
            matchesStation = { it.country.equals("India", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Punjab", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Punjab", ignoreCase = true) || it.description.contains("Punjab", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Maharashtra", ignoreCase = true) || it.contains("Mumbai", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Maharashtra", ignoreCase = true) || it.stateOrRegion.contains("Mumbai", ignoreCase = true) || it.description.contains("Mumbai", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Delhi", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Delhi", ignoreCase = true) || it.category == "All India Radio" }
        ),
        RegionRule(
            matchesRegion = { it.contains("Tamil", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Tamil", ignoreCase = true) || it.language.equals("Tamil", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Kerala", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Kerala", ignoreCase = true) || it.language.equals("Malayalam", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Karnataka", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Karnataka", ignoreCase = true) || it.language.equals("Kannada", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Bengal", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Bengal", ignoreCase = true) || it.language.equals("Bengali", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Gujarat", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Gujarat", ignoreCase = true) || it.language.equals("Gujarati", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Telangana", ignoreCase = true) || it.contains("Andhra", ignoreCase = true) },
            matchesStation = { it.stateOrRegion.contains("Telangana", ignoreCase = true) || it.stateOrRegion.contains("Andhra", ignoreCase = true) || it.language.equals("Telugu", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("UK", ignoreCase = true) || it.contains("Kingdom", ignoreCase = true) },
            matchesStation = { it.country.contains("Kingdom", ignoreCase = true) || it.stateOrRegion.contains("UK", ignoreCase = true) || it.stateOrRegion.contains("London", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("USA", ignoreCase = true) || it.contains("America", ignoreCase = true) },
            matchesStation = { it.country.contains("United States", ignoreCase = true) || it.country.contains("Canada", ignoreCase = true) || it.stateOrRegion.contains("USA", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("UAE", ignoreCase = true) || it.contains("Gulf", ignoreCase = true) },
            matchesStation = { it.country.contains("Emirates", ignoreCase = true) || it.stateOrRegion.contains("UAE", ignoreCase = true) || it.stateOrRegion.contains("Dubai", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("Australia", ignoreCase = true) },
            matchesStation = { it.country.contains("Australia", ignoreCase = true) || it.stateOrRegion.contains("Melbourne", ignoreCase = true) }
        ),
        RegionRule(
            matchesRegion = { it.contains("South Asia", ignoreCase = true) },
            matchesStation = { it.country.contains("Pakistan", ignoreCase = true) || it.country.contains("Bangladesh", ignoreCase = true) || it.country.contains("Nepal", ignoreCase = true) }
        )
    )

    private fun stationMatchesRegion(station: Station, region: String): Boolean {
        if (region == "All") return true
        val rule = regionRules.firstOrNull { it.matchesRegion(region) }
        return rule?.matchesStation(station)
            ?: (station.stateOrRegion.contains(region, ignoreCase = true) || station.country.contains(region, ignoreCase = true))
    }

    // Filtered stations reactive stream
    val filteredStations: StateFlow<List<Station>> = combine(
        allStations,
        _searchQuery,
        _selectedLanguage,
        _selectedCategory,
        _selectedRegion
    ) { list, query, lang, cat, region ->
        list.filter { station ->
            val matchesQuery = query.isBlank() ||
                    station.name.contains(query, ignoreCase = true) ||
                    station.frequency.contains(query, ignoreCase = true) ||
                    station.description.contains(query, ignoreCase = true) ||
                    station.language.contains(query, ignoreCase = true) ||
                    station.stateOrRegion.contains(query, ignoreCase = true) ||
                    station.country.contains(query, ignoreCase = true)

            val matchesLang = lang == "All" || station.language.equals(lang, ignoreCase = true)
            val matchesCat = cat == "All" || station.category.equals(cat, ignoreCase = true)
            val matchesRegion = stationMatchesRegion(station, region)

            matchesQuery && matchesLang && matchesCat && matchesRegion
        }
    }.onEach { filtered ->
        RadioPlayerManager.updateStationList(filtered.ifEmpty { allStations.value })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onLanguageSelected(language: String) {
        _selectedLanguage.value = language
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun onRegionSelected(region: String) {
        _selectedRegion.value = region
    }

    fun onOnlineCountrySelected(countryCode: String) {
        _selectedOnlineCountryCode.value = countryCode
        loadPopularOnlineStations(countryCode)
    }

    fun loadPopularOnlineStations(countryCode: String = _selectedOnlineCountryCode.value) {
        viewModelScope.launch {
            _isOnlineLoading.value = true
            _onlineError.value = null
            val result = RadioBrowserApi.getPopularStations(countryCode)
            result.onSuccess { stations ->
                _onlineStations.value = stations
                _isOnlineLoading.value = false
            }.onFailure { ex ->
                _onlineError.value = ex.message ?: "Failed loading online directory"
                _isOnlineLoading.value = false
            }
        }
    }

    fun onOnlineQueryChanged(query: String) {
        _onlineQuery.value = query
        onlineSearchJob?.cancel()
        onlineSearchJob = viewModelScope.launch {
            delay(400) // debounce
            if (query.isBlank()) {
                loadPopularOnlineStations(_selectedOnlineCountryCode.value)
            } else {
                searchOnlineStations(query, _selectedOnlineCountryCode.value)
            }
        }
    }

    fun searchOnlineStations(query: String, countryCode: String = _selectedOnlineCountryCode.value) {
        viewModelScope.launch {
            _isOnlineLoading.value = true
            _onlineError.value = null
            val result = RadioBrowserApi.searchStations(query, countryCode)
            result.onSuccess { stations ->
                _onlineStations.value = stations
                _isOnlineLoading.value = false
            }.onFailure { ex ->
                _onlineError.value = ex.message ?: "No stations found online"
                _isOnlineLoading.value = false
            }
        }
    }

    fun searchOnlineByTag(tag: String, countryCode: String = _selectedOnlineCountryCode.value) {
        _onlineQuery.value = tag
        viewModelScope.launch {
            _isOnlineLoading.value = true
            _onlineError.value = null
            val result = RadioBrowserApi.searchByTagOrLanguage(tag, countryCode)
            result.onSuccess { stations ->
                _onlineStations.value = stations
                _isOnlineLoading.value = false
            }.onFailure { ex ->
                _onlineError.value = ex.message ?: "No stations found for tag: $tag"
                _isOnlineLoading.value = false
            }
        }
    }

    fun saveOnlineStation(station: Station, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repository.saveStationToLibrary(station)
            _savedOnlineIds.value = _savedOnlineIds.value + station.id
            onSaved(savedId)
        }
    }

    fun playStation(context: Context, station: Station) {
        RadioPlayerManager.playStation(station)
        val serviceIntent = Intent(context.applicationContext, RadioPlaybackService::class.java).apply {
            action = RadioPlaybackService.ACTION_PLAY_STATION
            putExtra(RadioPlaybackService.EXTRA_STATION_ID, station.id)
            putExtra(RadioPlaybackService.EXTRA_STATION_NAME, station.name)
            putExtra(RadioPlaybackService.EXTRA_STREAM_URL, station.streamUrl)
            putExtra(RadioPlaybackService.EXTRA_LANGUAGE, station.language)
            putExtra(RadioPlaybackService.EXTRA_CATEGORY, station.category)
            putExtra(RadioPlaybackService.EXTRA_FREQUENCY, station.frequency)
            putExtra(RadioPlaybackService.EXTRA_DESCRIPTION, station.description)
        }
        try {
            ContextCompat.startForegroundService(context.applicationContext, serviceIntent)
        } catch (e: Exception) {
            try {
                context.applicationContext.startService(serviceIntent)
            } catch (_: Exception) {}
        }

        viewModelScope.launch {
            repository.recordRecent(station.id)
        }
    }

    fun togglePlayPause() {
        RadioPlayerManager.togglePlayPause()
    }

    fun playNext() {
        RadioPlayerManager.playNext()
    }

    fun playPrevious() {
        RadioPlayerManager.playPrevious()
    }

    fun stopPlayback() {
        RadioPlayerManager.stopPlayback()
    }

    fun toggleFavorite(station: Station) {
        viewModelScope.launch {
            repository.toggleFavorite(station.id, station.isFavorite)
        }
    }

    fun addCustomStation(
        name: String,
        streamUrl: String,
        language: String,
        category: String,
        frequency: String,
        description: String
    ) {
        viewModelScope.launch {
            repository.addCustomStation(name, streamUrl, language, category, frequency, description)
        }
    }

    fun deleteCustomStation(stationId: String) {
        viewModelScope.launch {
            repository.deleteCustomStation(stationId)
        }
    }

    fun clearRecents() {
        viewModelScope.launch {
            repository.clearRecents()
        }
    }

    fun setSleepTimer(minutes: Int) {
        RadioPlayerManager.setSleepTimer(minutes)
    }

    fun cancelSleepTimer() {
        RadioPlayerManager.cancelSleepTimer()
    }

    // Live Broadcast Recorder
    fun startRecording(station: Station, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        StreamRecorder.startRecording(station, onSuccess, onError)
    }

    fun stopRecording(onResult: (Recording?) -> Unit = {}) {
        viewModelScope.launch {
            val result = StreamRecorder.stopRecording()
            onResult(result)
        }
    }

    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            if (_playingRecordingId.value == recording.id) {
                stopRecordingPlayback()
            }
            try {
                java.io.File(recording.filePath).delete()
            } catch (_: Exception) {}
            repository.deleteRecording(recording.id)
        }
    }

    fun shareRecording(context: Context, recording: Recording) {
        try {
            val file = java.io.File(recording.filePath)
            if (!file.exists()) return
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Tarang Radio Broadcast: ${recording.stationName}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share Radio Recording")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            android.util.Log.e("RadioViewModel", "Error sharing recording", e)
        }
    }

    // Recorded Audio Playback
    fun togglePlayRecording(recording: Recording) {
        if (_playingRecordingId.value == recording.id) {
            stopRecordingPlayback()
        } else {
            stopRecordingPlayback()
            // If live stream is currently active, pause it to prevent audio clash
            if (playbackState.value.status == com.example.data.model.PlaybackStatus.PLAYING) {
                RadioPlayerManager.togglePlayPause()
            }
            try {
                recordingMediaPlayer = MediaPlayer().apply {
                    setDataSource(recording.filePath)
                    prepare()
                    setOnCompletionListener {
                        stopRecordingPlayback()
                    }
                    start()
                }
                _playingRecordingId.value = recording.id
            } catch (e: Exception) {
                android.util.Log.e("RadioViewModel", "Error playing recording", e)
                stopRecordingPlayback()
            }
        }
    }

    fun stopRecordingPlayback() {
        try {
            recordingMediaPlayer?.stop()
            recordingMediaPlayer?.release()
        } catch (_: Exception) {}
        recordingMediaPlayer = null
        _playingRecordingId.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopRecordingPlayback()
    }

    class Factory(
        private val repository: RadioRepository,
        private val accessibilityPreferences: AccessibilityPreferences? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(RadioViewModel::class.java)) {
                return RadioViewModel(repository, accessibilityPreferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
