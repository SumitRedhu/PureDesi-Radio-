package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import com.example.data.model.PlaybackStatus
import com.example.data.model.Station
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class RadioPlaybackService : MediaSessionService(), RadioPlayerManager.ServiceCommands, Player.Listener {

    companion object {
        const val TAG = "RadioPlaybackService"
        const val CHANNEL_ID = "puredesi_radio_playback_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_PLAY = "com.puredesi.radio.ACTION_PLAY"
        const val ACTION_PAUSE = "com.puredesi.radio.ACTION_PAUSE"
        const val ACTION_STOP = "com.puredesi.radio.ACTION_STOP"
        const val ACTION_NEXT = "com.puredesi.radio.ACTION_NEXT"
        const val ACTION_PREV = "com.puredesi.radio.ACTION_PREV"
        const val ACTION_PLAY_STATION = "com.puredesi.radio.ACTION_PLAY_STATION"

        const val EXTRA_STATION_ID = "extra_station_id"
        const val EXTRA_STATION_NAME = "extra_station_name"
        const val EXTRA_STREAM_URL = "extra_stream_url"
        const val EXTRA_LANGUAGE = "extra_language"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_FREQUENCY = "extra_frequency"
        const val EXTRA_DESCRIPTION = "extra_description"
    }

    private var exoPlayer: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private var currentStation: Station? = null
    private var currentTrackTitle: String? = null

    // Smart Auto-Reconnect & Network Handover
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5
    private var reconnectJob: Job? = null
    private var isUserPaused = false
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var sleepTimerJob: Job? = null
    private var currentRemainingSeconds = 0

    private inner class StationForwardingPlayer(player: Player) : ForwardingPlayer(player) {
        override fun getAvailableCommands(): Player.Commands {
            return super.getAvailableCommands()
                .buildUpon()
                .addAll(
                    Player.COMMAND_SEEK_TO_NEXT,
                    Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
                    Player.COMMAND_SEEK_TO_PREVIOUS,
                    Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM
                )
                .build()
        }

        override fun isCommandAvailable(command: Int): Boolean {
            return when (command) {
                Player.COMMAND_SEEK_TO_NEXT,
                Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
                Player.COMMAND_SEEK_TO_PREVIOUS,
                Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> true
                else -> super.isCommandAvailable(command)
            }
        }

        override fun seekToNext() {
            RadioPlayerManager.playNext()
        }

        override fun seekToNextMediaItem() {
            RadioPlayerManager.playNext()
        }

        override fun seekToPrevious() {
            RadioPlayerManager.playPrevious()
        }

        override fun seekToPreviousMediaItem() {
            RadioPlayerManager.playPrevious()
        }
    }

    private val analyticsListener = object : AnalyticsListener {
        override fun onAudioSessionIdChanged(
            eventTime: AnalyticsListener.EventTime,
            audioSessionId: Int
        ) {
            if (audioSessionId != C.AUDIO_SESSION_ID_UNSET && audioSessionId != 0) {
                com.example.audio.EqualizerManager.attachAudioSession(audioSessionId)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setNotificationId(NOTIFICATION_ID)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.app_name)
            .build()
            .apply {
                setSmallIcon(R.drawable.ic_notification_radio)
            }
        setMediaNotificationProvider(notificationProvider)
        initializePlayerAndSession()
        setupNetworkMonitoring()
        RadioPlayerManager.serviceListener = this
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.app_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Live radio playback controls"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    private fun startForegroundImmediately(stationName: String?) {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_radio)
            .setContentTitle(stationName?.takeIf { it.isNotBlank() } ?: getString(R.string.app_name))
            .setContentText("Connecting to live broadcast...")
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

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
            Log.e(TAG, "Error promoting RadioPlaybackService to foreground", e)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onUpdateNotification(
        session: MediaSession,
        startInForegroundRequired: Boolean
    ) {
        super.onUpdateNotification(session, true)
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

    private fun initializePlayerAndSession() {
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

            val player = ExoPlayer.Builder(applicationContext)
                .setMediaSourceFactory(mediaSourceFactory)
                .setLoadControl(fastLoadControl)
                .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
                .setWakeMode(C.WAKE_MODE_NETWORK)
                .setHandleAudioBecomingNoisy(true)
                .build()
                .apply {
                    addListener(this@RadioPlaybackService)
                    addAnalyticsListener(analyticsListener)
                }

            exoPlayer = player

            val openAppIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val sessionActivityPendingIntent = PendingIntent.getActivity(
                this,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val forwardingPlayer = StationForwardingPlayer(player)
            val session = MediaSession.Builder(this, forwardingPlayer)
                .setSessionActivity(sessionActivityPendingIntent)
                .build()
            mediaSession = session
            addSession(session)
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing ExoPlayer and MediaSession", e)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        initializePlayerAndSession()
        val action = intent?.action
        if (action == ACTION_PLAY_STATION ||
            action == ACTION_PLAY ||
            action == ACTION_PAUSE ||
            action == ACTION_STOP ||
            action == ACTION_NEXT ||
            action == ACTION_PREV
        ) {
            val stationLabel = intent.getStringExtra(EXTRA_STATION_NAME) ?: currentStation?.name
            startForegroundImmediately(stationLabel)
        }

        when (action) {
            ACTION_PLAY_STATION -> {
                val streamUrl = intent.getStringExtra(EXTRA_STREAM_URL)
                val stationId = intent.getStringExtra(EXTRA_STATION_ID)
                val name = intent.getStringExtra(EXTRA_STATION_NAME) ?: "Radio Station"
                val language = intent.getStringExtra(EXTRA_LANGUAGE) ?: "Unknown"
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

        mediaSession?.let { session ->
            if (action != ACTION_STOP) {
                onUpdateNotification(session, true)
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun play(station: Station) {
        reconnectJob?.cancel()
        reconnectAttempts = 0
        isUserPaused = false
        currentStation = station
        currentTrackTitle = null
        RadioPlayerManager.updateCurrentStation(station)
        RadioPlayerManager.updateStatus(PlaybackStatus.BUFFERING)
        updateWidgets()

        initializePlayerAndSession()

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

                val subtitle = listOf(station.language, station.category)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")

                val metadata = MediaMetadata.Builder()
                    .setTitle(station.name)
                    .setArtist(subtitle.ifBlank { "Pure Desi Radio" })
                    .setStation(station.name)
                    .build()

                val mediaItemBuilder = MediaItem.Builder()
                    .setUri(Uri.parse(station.streamUrl))
                    .setMediaId(station.id)
                    .setMediaMetadata(metadata)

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
                updateWidgets()
            }
        }
    }

    override fun pause() {
        isUserPaused = true
        reconnectJob?.cancel()
        exoPlayer?.playWhenReady = false
        RadioPlayerManager.updateStatus(PlaybackStatus.PAUSED)
        updateWidgets()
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
        updateWidgets()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateWidgets() {
        com.example.widget.RadioAppWidgetProvider.updateAllWidgets(applicationContext)
    }

    private fun updatePlayerStatus() {
        val player = exoPlayer ?: return
        if (currentStation == null) return

        when (player.playbackState) {
            Player.STATE_BUFFERING -> {
                RadioPlayerManager.updateStatus(PlaybackStatus.BUFFERING)
                updateWidgets()
            }
            Player.STATE_READY -> {
                reconnectAttempts = 0
                reconnectJob?.cancel()
                val status = if (player.playWhenReady) PlaybackStatus.PLAYING else PlaybackStatus.PAUSED
                RadioPlayerManager.updateStatus(status)
                updateWidgets()
            }
            Player.STATE_ENDED -> {
                RadioPlayerManager.updateStatus(PlaybackStatus.PAUSED)
                updateWidgets()
            }
            Player.STATE_IDLE -> {
                if (RadioPlayerManager.playbackState.value.status != PlaybackStatus.ERROR) {
                    RadioPlayerManager.updateStatus(PlaybackStatus.IDLE)
                    updateWidgets()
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
        if (currentStation == null) return
        if (isPlaying) {
            reconnectAttempts = 0
            reconnectJob?.cancel()
            RadioPlayerManager.updateStatus(PlaybackStatus.PLAYING)
            updateWidgets()
        } else if (exoPlayer?.playbackState == Player.STATE_READY && exoPlayer?.playWhenReady == false) {
            RadioPlayerManager.updateStatus(PlaybackStatus.PAUSED)
            updateWidgets()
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
            updateWidgets()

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
            updateWidgets()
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
        if (!fullTrack.isNullOrBlank() && fullTrack != currentStation?.name) {
            currentTrackTitle = fullTrack
            RadioPlayerManager.updateTrackMetadata(fullTrack)
            updateWidgets()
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

    override fun onDestroy() {
        RadioPlayerManager.serviceListener = null
        reconnectJob?.cancel()
        try {
            networkCallback?.let { connectivityManager?.unregisterNetworkCallback(it) }
        } catch (_: Exception) {}
        sleepTimerJob?.cancel()
        com.example.audio.EqualizerManager.release()
        try {
            mediaSession?.let { session ->
                removeSession(session)
                session.release()
            }
        } catch (_: Exception) {}
        mediaSession = null
        try {
            exoPlayer?.removeAnalyticsListener(analyticsListener)
            exoPlayer?.removeListener(this)
            exoPlayer?.release()
        } catch (_: Exception) {}
        exoPlayer = null
        updateWidgets()
        super.onDestroy()
    }
}
