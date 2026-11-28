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

class RadioViewModel(private val repository: RadioRepository) : ViewModel() {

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

            val matchesRegion = when {
                region == "All" -> true
                region.contains("National", ignoreCase = true) || region == "India" ->
                    station.country.equals("India", ignoreCase = true)
                region.contains("Punjab", ignoreCase = true) ->
                    station.stateOrRegion.contains("Punjab", ignoreCase = true) || station.description.contains("Punjab", ignoreCase = true)
                region.contains("Maharashtra", ignoreCase = true) || region.contains("Mumbai", ignoreCase = true) ->
                    station.stateOrRegion.contains("Maharashtra", ignoreCase = true) || station.stateOrRegion.contains("Mumbai", ignoreCase = true) || station.description.contains("Mumbai", ignoreCase = true)
                region.contains("Delhi", ignoreCase = true) ->
                    station.stateOrRegion.contains("Delhi", ignoreCase = true) || station.category == "All India Radio"
                region.contains("Tamil", ignoreCase = true) ->
                    station.stateOrRegion.contains("Tamil", ignoreCase = true) || station.language.equals("Tamil", ignoreCase = true)
                region.contains("Kerala", ignoreCase = true) ->
                    station.stateOrRegion.contains("Kerala", ignoreCase = true) || station.language.equals("Malayalam", ignoreCase = true)
                region.contains("Karnataka", ignoreCase = true) ->
                    station.stateOrRegion.contains("Karnataka", ignoreCase = true) || station.language.equals("Kannada", ignoreCase = true)
                region.contains("Bengal", ignoreCase = true) ->
                    station.stateOrRegion.contains("Bengal", ignoreCase = true) || station.language.equals("Bengali", ignoreCase = true)
                region.contains("Gujarat", ignoreCase = true) ->
                    station.stateOrRegion.contains("Gujarat", ignoreCase = true) || station.language.equals("Gujarati", ignoreCase = true)
                region.contains("Telangana", ignoreCase = true) || region.contains("Andhra", ignoreCase = true) ->
                    station.stateOrRegion.contains("Telangana", ignoreCase = true) || station.stateOrRegion.contains("Andhra", ignoreCase = true) || station.language.equals("Telugu", ignoreCase = true)
                region.contains("UK", ignoreCase = true) || region.contains("Kingdom", ignoreCase = true) ->
                    station.country.contains("Kingdom", ignoreCase = true) || station.stateOrRegion.contains("UK", ignoreCase = true) || station.stateOrRegion.contains("London", ignoreCase = true)
                region.contains("USA", ignoreCase = true) || region.contains("America", ignoreCase = true) ->
                    station.country.contains("United States", ignoreCase = true) || station.country.contains("Canada", ignoreCase = true) || station.stateOrRegion.contains("USA", ignoreCase = true)
                region.contains("UAE", ignoreCase = true) || region.contains("Gulf", ignoreCase = true) ->
                    station.country.contains("Emirates", ignoreCase = true) || station.stateOrRegion.contains("UAE", ignoreCase = true) || station.stateOrRegion.contains("Dubai", ignoreCase = true)
                region.contains("Australia", ignoreCase = true) ->
                    station.country.contains("Australia", ignoreCase = true) || station.stateOrRegion.contains("Melbourne", ignoreCase = true)
                region.contains("South Asia", ignoreCase = true) ->
                    station.country.contains("Pakistan", ignoreCase = true) || station.country.contains("Bangladesh", ignoreCase = true) || station.country.contains("Nepal", ignoreCase = true)
                else ->
                    station.stateOrRegion.contains(region, ignoreCase = true) || station.country.contains(region, ignoreCase = true)
            }

            matchesQuery && matchesLang && matchesCat && matchesRegion
        }
    }.onEach { list ->
        // Side effects belong outside the combine transform: it may be re-run or
        // skipped (e.g. conflation) by the flow machinery, leaving the player's
        // station list stale.
        RadioPlayerManager.updateStationList(list)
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

    class Factory(private val repository: RadioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(RadioViewModel::class.java)) {
                return RadioViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
