package com.example.audio

import android.content.Context
import android.os.Environment
import android.util.Log
import com.example.data.model.Recording
import com.example.data.model.Station
import com.example.data.repository.RadioRepository
import com.example.service.RadioPlayerManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object StreamRecorder {
    private const val TAG = "StreamRecorder"

    // The recorder owns its lifecycle: it must keep writing even when the ViewModel
    // is cleared, and must still persist a finished file if the recording job ends
    // for any reason other than an explicit user stop.
    private val recorderScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var recordingJob: Job? = null
    private var tickerJob: Job? = null
    private var currentConnection: HttpURLConnection? = null
    private var currentOutputStream: FileOutputStream? = null
    private var currentFile: File? = null

    private var activeStation: Station? = null
    private var recordStartTime = 0L
    private var appContext: Context? = null
    private var repository: RadioRepository? = null

    @Volatile
    private var stopRequested = false

    val isRecording: Boolean
        get() = recordingJob?.isActive == true

    fun init(context: Context, radioRepository: RadioRepository) {
        appContext = context.applicationContext
        repository = radioRepository
    }

    fun isHlsStream(streamUrl: String): Boolean =
        streamUrl.contains(".m3u8", ignoreCase = true) || streamUrl.contains(".m3u", ignoreCase = true)

    fun startRecording(
        station: Station,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (isRecording) {
            onError("Recording is already active")
            return
        }

        val context = appContext ?: run {
            onError("Recorder not initialized")
            return
        }

        // HLS playlists are segmented MPEG-TS streams; dumping the manifest bytes to a
        // file produces an unplayable recording, so refuse instead of saving junk.
        if (isHlsStream(station.streamUrl)) {
            onError("Recording is not supported for HLS streams")
            return
        }

        stopRequested = false
        activeStation = station
        recordStartTime = System.currentTimeMillis()

        val recordingsDir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_RECORDINGS) ?: context.filesDir,
            "recordings"
        )
        if (!recordingsDir.exists()) {
            recordingsDir.mkdirs()
        }

        val safeName = station.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(24)
        val fileExtension = if (station.streamUrl.contains(".mp3", ignoreCase = true)) "mp3" else "aac"
        val targetFile = File(recordingsDir, "PureDesi_${safeName}_${System.currentTimeMillis()}.$fileExtension")
        currentFile = targetFile

        RadioPlayerManager.updateRecordingState(isRecording = true, durationSeconds = 0)
        onSuccess()

        tickerJob = recorderScope.launch {
            var seconds = 0
            while (isActive) {
                delay(1000)
                seconds++
                RadioPlayerManager.updateRecordingState(isRecording = true, durationSeconds = seconds)
            }
        }

        recordingJob = recorderScope.launch {
            var inputStream: InputStream? = null
            var outputStream: FileOutputStream? = null
            try {
                val url = URL(station.streamUrl)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 15000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) TarangRadio/1.0")
                    setRequestProperty("Accept", "*/*")
                    instanceFollowRedirects = true
                }
                currentConnection = connection
                connection.connect()

                val responseCode = connection.responseCode
                if (responseCode !in 200..299 && responseCode != 302 && responseCode != 301) {
                    throw IllegalStateException("HTTP response code $responseCode")
                }

                inputStream = connection.inputStream
                outputStream = FileOutputStream(targetFile)
                currentOutputStream = outputStream

                val buffer = ByteArray(8192)
                var bytesRead = 0
                while (isActive && inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                }
                outputStream.flush()
            } catch (e: Exception) {
                if (e !is CancellationException) {
                    Log.e(TAG, "Error recording stream", e)
                }
            } finally {
                try {
                    outputStream?.flush()
                    outputStream?.close()
                } catch (_: Exception) {}
                try {
                    inputStream?.close()
                } catch (_: Exception) {}
                try {
                    currentConnection?.disconnect()
                } catch (_: Exception) {}
                currentOutputStream = null
                currentConnection = null

                // If the job ended for any reason other than an explicit user stop
                // (process cancellation, server closed the stream, IO error), the
                // recording would otherwise be orphaned on disk with no database
                // entry. Finalize and persist it here while we still can.
                if (!stopRequested) {
                    persistCompletedRecording()
                }
            }
        }
    }

    /**
     * Finalizes the current file and persists it to the recordings database.
     * Returns the saved Recording, or null when nothing usable was captured.
     */
    private suspend fun persistCompletedRecording(): Recording? {
        val station = activeStation
        val file = currentFile
        val durationSec = ((System.currentTimeMillis() - recordStartTime) / 1000).coerceAtLeast(1)

        activeStation = null
        currentFile = null
        RadioPlayerManager.updateRecordingState(isRecording = false, durationSeconds = 0)

        return if (station != null && file != null && file.exists() && file.length() > 512) {
            val recording = Recording(
                id = UUID.randomUUID().toString(),
                stationId = station.id,
                stationName = station.name,
                filePath = file.absolutePath,
                durationSeconds = durationSec,
                fileSizeBytes = file.length()
            )
            repository?.saveRecording(recording)
            recording
        } else {
            file?.delete()
            null
        }
    }

    suspend fun stopRecording(): Recording? {
        tickerJob?.cancel()
        tickerJob = null

        // Mark the stop as user-requested so the recording job's finally block
        // does not try to persist the file concurrently with this path.
        stopRequested = true

        recordingJob?.cancel()
        recordingJob = null

        try {
            currentOutputStream?.flush()
            currentOutputStream?.close()
        } catch (_: Exception) {}
        currentOutputStream = null

        try {
            currentConnection?.disconnect()
        } catch (_: Exception) {}
        currentConnection = null

        return persistCompletedRecording()
    }
}
