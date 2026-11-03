package com.example.service

import com.example.data.model.PlaybackState
import com.example.data.model.PlaybackStatus
import com.example.data.model.Station
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object RadioPlayerManager {
    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private var stationList: List<Station> = emptyList()

    var pendingStation: Station? = null

    var serviceListener: ServiceCommands? = null
        set(value) {
            field = value
            if (value != null && pendingStation != null) {
                val toPlay = pendingStation
                pendingStation = null
                toPlay?.let { value.play(it) }
            }
        }

    interface ServiceCommands {
        fun play(station: Station)
        fun pause()
        fun resume()
        fun stop()
        fun setSleepTimer(minutes: Int)
        fun cancelSleepTimer()
    }

    fun updateStationList(list: List<Station>) {
        stationList = list
    }

    fun updateStatus(status: PlaybackStatus, errorMessage: String? = null) {
        _playbackState.update {
            it.copy(
                status = status,
                errorMessage = errorMessage
            )
        }
    }

    fun updateCurrentStation(station: Station?) {
        _playbackState.update {
            it.copy(currentStation = station)
        }
    }

    fun updateSleepTimer(secondsRemaining: Int?, isActive: Boolean) {
        _playbackState.update {
            it.copy(
                sleepTimerSecondsRemaining = secondsRemaining,
                isSleepTimerActive = isActive
            )
        }
    }

    fun updateTrackMetadata(trackTitle: String?) {
        _playbackState.update {
            it.copy(trackTitle = trackTitle)
        }
    }

    fun updateRecordingState(isRecording: Boolean, durationSeconds: Int) {
        _playbackState.update {
            it.copy(
                isRecording = isRecording,
                recordingDurationSeconds = durationSeconds
            )
        }
    }

    fun playStation(station: Station) {
        _playbackState.update {
            it.copy(
                currentStation = station,
                status = PlaybackStatus.BUFFERING,
                errorMessage = null,
                trackTitle = null
            )
        }
        val listener = serviceListener
        if (listener != null) {
            listener.play(station)
        } else {
            pendingStation = station
        }
    }

    fun togglePlayPause() {
        val current = _playbackState.value
        when (current.status) {
            PlaybackStatus.PLAYING -> {
                serviceListener?.pause()
            }
            PlaybackStatus.PAUSED -> {
                serviceListener?.resume()
            }
            PlaybackStatus.IDLE, PlaybackStatus.ERROR -> {
                current.currentStation?.let {
                    playStation(it)
                }
            }
            PlaybackStatus.BUFFERING -> {
                serviceListener?.pause()
            }
        }
    }

    fun playNext() {
        if (stationList.isEmpty()) return
        val current = _playbackState.value.currentStation
        val currentIndex = if (current != null) stationList.indexOfFirst { it.id == current.id } else -1
        val nextIndex = if (currentIndex != -1) (currentIndex + 1) % stationList.size else 0
        playStation(stationList[nextIndex])
    }

    fun playPrevious() {
        if (stationList.isEmpty()) return
        val current = _playbackState.value.currentStation
        val currentIndex = if (current != null) stationList.indexOfFirst { it.id == current.id } else -1
        val prevIndex = if (currentIndex != -1) {
            if (currentIndex - 1 < 0) stationList.size - 1 else currentIndex - 1
        } else {
            stationList.size - 1
        }
        playStation(stationList[prevIndex])
    }

    fun stopPlayback() {
        serviceListener?.stop()
        _playbackState.update {
            it.copy(status = PlaybackStatus.IDLE)
        }
    }

    fun setSleepTimer(minutes: Int) {
        serviceListener?.setSleepTimer(minutes)
    }

    fun cancelSleepTimer() {
        serviceListener?.cancelSleepTimer()
    }
}
