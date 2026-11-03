package com.example.data.model

data class Station(
    val id: String,
    val name: String,
    val streamUrl: String,
    val language: String,
    val category: String,
    val frequency: String,
    val description: String,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val stateOrRegion: String = "National",
    val country: String = "India"
)

enum class PlaybackStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR
}

data class PlaybackState(
    val currentStation: Station? = null,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val errorMessage: String? = null,
    val sleepTimerSecondsRemaining: Int? = null,
    val isSleepTimerActive: Boolean = false,
    val trackTitle: String? = null,
    val isRecording: Boolean = false,
    val recordingDurationSeconds: Int = 0
)

data class Recording(
    val id: String,
    val stationId: String,
    val stationName: String,
    val filePath: String,
    val durationSeconds: Long,
    val fileSizeBytes: Long,
    val recordedAt: Long = System.currentTimeMillis()
)

