package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.media3.common.AnalyticsListener
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.MainActivity
import com.example.R
import com.example.data.model.PlaybackStatus
import com.example.data.model.Station
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class RadioPlaybackService : Service(), RadioPlayerManager.ServiceCommands, Player.Listener {

    companion object {
        const val TAG = "RadioPlaybackService"
        const val CHANNEL_ID = "tarang_radio_playback_channel"
        const val NOTIFICATION_ID = 101

        const val ACTION_PLAY = "com.example.tarang.ACTION_PLAY"
        const val ACTION_PAUSE = "com.example.tarang.ACTION_PAUSE"
        const val ACTION_STOP = "com.example.tarang.ACTION_STOP"
        const val ACTION_NEXT = "com.example.tarang.ACTION_NEXT"
        const val ACTION_PREV = "com.example.tarang.ACTION_PREV"
        const val ACTION_PLAY_STATION = "com.example.tarang.ACTION_PLAY_STATION"

        const val EXTRA_STATION_ID = "extra_station_id"
        const val EXTRA_STATION_NAME = "extra_station_name"
        const val EXTRA_STREAM_URL = "extra_stream_url"
        const val EXTRA_LANGUAGE = "extra_language"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_FREQUENCY = "extra_frequency"
        const val EXTRA_DESCRIPTION = "extra_description"
    }

    private var exoPlayer: ExoPlayer? = null
    private var currentStation: Station? = null
    private var currentTrackTitle: String? = null

    // Smart Auto-Reconnect & Network Handover
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5
    private var reconnectJob: Job? = null
    private var isUserPaused = false
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var sleepTimerJob: Job? = null
    private var currentRemainingSeconds = 0

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        try {
            startServiceAsForeground(buildInitialNotification())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start initial foreground notification", e)
        }

        initializePlayer()
        setupNetworkMonitoring()
        RadioPlayerManager.serviceListener = this
    }

    private fun setupNetworkMonitoring() {
        try {
            connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    super.onAvailable(network)
                    Log.d(TAG, "Network restored via NetworkCallback")
                    if (!isUserPaused && currentStation != null) {
                        val currentStatus = RadioPlayerManager.playbackState.value.status
                        if (currentStatus == PlaybackStatus.ERROR || reconnectAttempts > 0) {
                            serviceScope.launch {
                                Log.i(TAG, "Internet restored: Auto-reconnecting to station...")
                                reconnectAttempts = 0
                                currentStation?.let { play(it) }
                            }
                        }
                    }
                }
            }
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            networkCallback?.let { connectivityManager?.registerNetworkCallback(request, it) }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to register network callback", e)
        }
    }

    private fun initializePlayer() {
        if (exoPlayer != null) return

        try {
            val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                .setConnectTimeoutMs(15000)
                .setReadTimeoutMs(20000)
                .setAllowCrossProtocolRedirects(true)
                .setKeepPostFor302Redirects(true)

            val mediaSourceFactory = DefaultMediaSourceFactory(httpDataSourceFactory)

            val fastLoadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    /* minBufferMs = */ 3000,
                    /* maxBufferMs = */ 15000,
                    /* bufferForPlaybackMs = */ 800,
                    /* bufferForPlaybackAfterRebufferMs = */ 1500
                )
                .build()

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build()

            exoPlayer = ExoPlayer.Builder(applicationContext)
                .setMediaSourceFactory(mediaSourceFactory)
                .setLoadControl(fastLoadControl)
                .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
                .setWakeMode(C.WAKE_MODE_NETWORK)
                .setHandleAudioBecomingNoisy(true)
                .build()
                .apply {
                    addListener(this@RadioPlaybackService)
                    // The audio session id is only allocated once playback starts; attach the
                    // equalizer when ExoPlayer reports it rather than immediately after build,
                    // when audioSessionId is still 0 and attachAudioSession() is a no-op.
                    addAnalyticsListener(object : AnalyticsListener {
                        override fun onAudioSessionIdChanged(
                            eventTime: AnalyticsListener.EventTime,
                            audioSessionId: Int
                        ) {
                            com.example.audio.EqualizerManager.attachAudioSession(audioSessionId)
                        }
                    })
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing ExoPlayer", e)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_STATION -> {
                val streamUrl = intent.getStringExtra(EXTRA_STREAM_URL)
                val stationId = intent.getStringExtra(EXTRA_STATION_ID)
                val name = intent.getStringExtra(EXTRA_STATION_NAME) ?: "Radio Station"
                val language = intent.getStringExtra(EXTRA_LANGUAGE) ?: "Hindi"
                val category = intent.getStringExtra(EXTRA_CATEGORY) ?: "Radio"
                val frequency = intent.getStringExtra(EXTRA_FREQUENCY) ?: "Live"
                val description = intent.getStringExtra(EXTRA_DESCRIPTION) ?: ""

                if (!streamUrl.isNullOrBlank() && !stationId.isNullOrBlank()) {
                    val station = Station(
                        id = stationId,
                        name = name,
                        streamUrl = streamUrl,
                        language = language,
                        category = category,
                        frequency = frequency,
                        description = description
                    )
                    play(station)
                }
            }
            ACTION_PLAY -> resume()
            ACTION_PAUSE -> pause()
            ACTION_STOP -> stop()
            ACTION_NEXT -> RadioPlayerManager.playNext()
            ACTION_PREV -> RadioPlayerManager.playPrevious()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pure Desi Radio Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live radio streaming playback controls"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun play(station: Station) {
        reconnectJob?.cancel()
        reconnectAttempts = 0
        isUserPaused = false
        currentStation = station
        currentTrackTitle = null
        RadioPlayerManager.updateCurrentStation(station)
        RadioPlayerManager.updateStatus(PlaybackStatus.BUFFERING)

        updateNotification(station, PlaybackStatus.BUFFERING)

        initializePlayer()

        // Apply station-linked smart preset or restore user custom EQ
        com.example.audio.EqualizerManager.applyStationProfile(
            stationId = station.id,
            stationName = station.name,
            category = station.category,
            language = station.language
        )

        exoPlayer?.let { player ->
            try {
                player.stop()
                player.clearMediaItems()

                val mediaItemBuilder = MediaItem.Builder()
                    .setUri(Uri.parse(station.streamUrl))
                    .setMediaId(station.id)

                if (station.streamUrl.contains(".m3u8", ignoreCase = true)) {
                    mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                }

                player.setMediaItem(mediaItemBuilder.build())
                player.prepare()
                player.playWhenReady = true
            } catch (e: Exception) {
                Log.e(TAG, "Exception opening stream ${station.streamUrl}", e)
                RadioPlayerManager.updateStatus(
                    PlaybackStatus.ERROR,
                    e.localizedMessage ?: "Failed to open stream"
                )
                updateNotification(station, PlaybackStatus.ERROR)
            }
        }
    }

    override fun pause() {
        isUserPaused = true
        reconnectJob?.cancel()
        exoPlayer?.playWhenReady = false
        RadioPlayerManager.updateStatus(PlaybackStatus.PAUSED)
        currentStation?.let { updateNotification(it, PlaybackStatus.PAUSED) }
    }

    override fun resume() {
        isUserPaused = false
        reconnectAttempts = 0
        exoPlayer?.let { player ->
            player.playWhenReady = true
            if (player.playbackState == Player.STATE_IDLE) {
                currentStation?.let { play(it) }
            } else {
                updatePlayerStatus()
            }
        } ?: run {
            currentStation?.let { play(it) }
        }
    }

    override fun stop() {
        isUserPaused = true
        reconnectJob?.cancel()
        cancelSleepTimer()
        try {
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
        } catch (_: Exception) {}
        RadioPlayerManager.updateStatus(PlaybackStatus.IDLE)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updatePlayerStatus() {
        val player = exoPlayer ?: return
        val station = currentStation ?: return

        when (player.playbackState) {
            Player.STATE_BUFFERING -> {
                RadioPlayerManager.updateStatus(PlaybackStatus.BUFFERING)
                updateNotification(station, PlaybackStatus.BUFFERING)
            }
            Player.STATE_READY -> {
                reconnectAttempts = 0
                reconnectJob?.cancel()
                val status = if (player.playWhenReady) PlaybackStatus.PLAYING else PlaybackStatus.PAUSED
                RadioPlayerManager.updateStatus(status)
                updateNotification(station, status)
            }
            Player.STATE_ENDED -> {
                RadioPlayerManager.updateStatus(PlaybackStatus.PAUSED)
                updateNotification(station, PlaybackStatus.PAUSED)
            }
            Player.STATE_IDLE -> {
                if (RadioPlayerManager.playbackState.value.status != PlaybackStatus.ERROR) {
                    RadioPlayerManager.updateStatus(PlaybackStatus.IDLE)
                }
            }
        }
    }

    // Media3 Player.Listener callbacks
    override fun onPlaybackStateChanged(playbackState: Int) {
        updatePlayerStatus()
    }

    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
        updatePlayerStatus()
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        val station = currentStation ?: return
        if (isPlaying) {
            reconnectAttempts = 0
            reconnectJob?.cancel()
            RadioPlayerManager.updateStatus(PlaybackStatus.PLAYING)
            updateNotification(station, PlaybackStatus.PLAYING)
        } else if (exoPlayer?.playbackState == Player.STATE_READY && exoPlayer?.playWhenReady == false) {
            RadioPlayerManager.updateStatus(PlaybackStatus.PAUSED)
            updateNotification(station, PlaybackStatus.PAUSED)
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        val station = currentStation
        Log.e(TAG, "Player error on station ${station?.name}: ${error.errorCodeName}", error)

        if (isUserPaused || station == null) return

        val isBadHttpStatus = error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ||
                error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND

        // If not a permanent 404/file not found, retry automatically with exponential backoff
        if (!isBadHttpStatus && reconnectAttempts < maxReconnectAttempts) {
            reconnectAttempts++
            val delayMs = (1000L * (1 shl (reconnectAttempts - 1))).coerceAtMost(8000L)
            val reconnectMsg = "Connection lost. Reconnecting in ${delayMs / 1000}s (Attempt $reconnectAttempts/$maxReconnectAttempts)..."
            Log.w(TAG, reconnectMsg)

            RadioPlayerManager.updateStatus(PlaybackStatus.BUFFERING, reconnectMsg)
            updateNotification(station, PlaybackStatus.BUFFERING)

            reconnectJob?.cancel()
            reconnectJob = serviceScope.launch {
                delay(delayMs)
                if (!isUserPaused && currentStation?.id == station.id) {
                    Log.i(TAG, "Executing auto-reconnect attempt $reconnectAttempts for ${station.name}")
                    play(station)
                }
            }
        } else {
            reconnectAttempts = 0
            val errorMsg = if (isBadHttpStatus) {
                "Stream feed is currently offline. Please pick another channel."
            } else {
                "Connection lost after multiple retries. Tap to reconnect."
            }
            RadioPlayerManager.updateStatus(PlaybackStatus.ERROR, errorMsg)
            updateNotification(station, PlaybackStatus.ERROR)
        }
    }

    override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
        val title = mediaMetadata.title?.toString()
            ?: mediaMetadata.displayTitle?.toString()
        val artist = mediaMetadata.artist?.toString()
        val fullTrack = when {
            !title.isNullOrBlank() && !artist.isNullOrBlank() -> "$artist - $title"
            !title.isNullOrBlank() -> title
            !artist.isNullOrBlank() -> artist
            else -> null
        }
        if (!fullTrack.isNullOrBlank()) {
            currentTrackTitle = fullTrack
            RadioPlayerManager.updateTrackMetadata(fullTrack)
            currentStation?.let {
                updateNotification(it, RadioPlayerManager.playbackState.value.status)
            }
        }
    }

    // Sleep Timer
    override fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            cancelSleepTimer()
            return
        }

        currentRemainingSeconds = minutes * 60
        RadioPlayerManager.updateSleepTimer(currentRemainingSeconds, true)

        sleepTimerJob = serviceScope.launch {
            while (isActive && currentRemainingSeconds > 0) {
                delay(1000)
                currentRemainingSeconds -= 1
                RadioPlayerManager.updateSleepTimer(currentRemainingSeconds, true)

                // Smooth fade-out in last 5 seconds
                if (currentRemainingSeconds in 1..5) {
                    val volumeRatio = currentRemainingSeconds / 5.0f
                    exoPlayer?.volume = volumeRatio
                }
            }

            if (isActive && currentRemainingSeconds <= 0) {
                exoPlayer?.volume = 0f
                pause()
                RadioPlayerManager.updateSleepTimer(null, false)
                exoPlayer?.volume = 1.0f
            }
        }
    }

    override fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        currentRemainingSeconds = 0
        RadioPlayerManager.updateSleepTimer(null, false)
        exoPlayer?.volume = 1.0f
    }

    private fun startServiceAsForeground(notification: Notification) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting foreground service", e)
        }
    }

    private fun updateNotification(station: Station, status: PlaybackStatus) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        try {
            manager?.notify(NOTIFICATION_ID, buildNotification(station, status))
        } catch (e: Exception) {
            Log.e(TAG, "Error notifying notification update", e)
        }
        com.example.widget.RadioAppWidgetProvider.updateAllWidgets(applicationContext)
    }

    private fun buildInitialNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_radio)
            .setContentTitle("Pure Desi Radio")
            .setContentText("Ready to stream live Indian radio")
            .setContentIntent(contentPendingIntent)
            .setOngoing(false)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    private fun buildNotification(station: Station, status: PlaybackStatus): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevIntent = Intent(this, RadioPlaybackService::class.java).apply { action = ACTION_PREV }
        val prevPending = PendingIntent.getService(
            this, 1, prevIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isPlaying = status == PlaybackStatus.PLAYING
        val playPauseAction = if (isPlaying) ACTION_PAUSE else ACTION_PLAY
        val playPauseIntent = Intent(this, RadioPlaybackService::class.java).apply { action = playPauseAction }
        val playPausePending = PendingIntent.getService(
            this, 2, playPauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextIntent = Intent(this, RadioPlaybackService::class.java).apply { action = ACTION_NEXT }
        val nextPending = PendingIntent.getService(
            this, 3, nextIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, RadioPlaybackService::class.java).apply { action = ACTION_STOP }
        val stopPending = PendingIntent.getService(
            this, 4, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val statusText = when (status) {
            PlaybackStatus.PLAYING -> "● LIVE"
            PlaybackStatus.BUFFERING -> "Buffering..."
            PlaybackStatus.PAUSED -> "Paused"
            PlaybackStatus.ERROR -> "Stream Error"
            PlaybackStatus.IDLE -> "Idle"
        }

        val contentText = if (!currentTrackTitle.isNullOrBlank()) {
            "♪ $currentTrackTitle"
        } else {
            "${station.language} • ${station.frequency} [$statusText]"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_radio)
            .setContentTitle(station.name)
            .setContentText(contentText)
            .setSubText(station.category)
            .setContentIntent(contentPendingIntent)
            .setOngoing(isPlaying || status == PlaybackStatus.BUFFERING)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, "Previous", prevPending)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                playPausePending
            )
            .addAction(android.R.drawable.ic_media_next, "Next", nextPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPending)
            .build()
    }

    override fun onDestroy() {
        RadioPlayerManager.serviceListener = null
        reconnectJob?.cancel()
        try {
            networkCallback?.let { connectivityManager?.unregisterNetworkCallback(it) }
        } catch (_: Exception) {}
        sleepTimerJob?.cancel()
        com.example.audio.EqualizerManager.release()
        try {
            exoPlayer?.removeListener(this)
            exoPlayer?.release()
        } catch (_: Exception) {}
        exoPlayer = null
        com.example.widget.RadioAppWidgetProvider.updateAllWidgets(applicationContext)
        super.onDestroy()
    }
}
