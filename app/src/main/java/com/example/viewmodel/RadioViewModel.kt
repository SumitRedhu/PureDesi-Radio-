package com.example.viewmodel

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.PlaybackState
import com.example.data.model.Station
import com.example.data.repository.RadioRepository
import com.example.service.RadioPlaybackService
import com.example.service.RadioPlayerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RadioViewModel(private val repository: RadioRepository) : ViewModel() {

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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("All")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Filtered stations reactive stream
    val filteredStations: StateFlow<List<Station>> = combine(
        allStations,
        _searchQuery,
        _selectedLanguage,
        _selectedCategory
    ) { list, query, lang, cat ->
        RadioPlayerManager.updateStationList(list)
        list.filter { station ->
            val matchesQuery = query.isBlank() ||
                    station.name.contains(query, ignoreCase = true) ||
                    station.frequency.contains(query, ignoreCase = true) ||
                    station.description.contains(query, ignoreCase = true) ||
                    station.language.contains(query, ignoreCase = true)

            val matchesLang = lang == "All" || station.language.equals(lang, ignoreCase = true)
            val matchesCat = cat == "All" || station.category.equals(cat, ignoreCase = true)

            matchesQuery && matchesLang && matchesCat
        }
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
