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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object StreamRecorder {
    private const val TAG = "StreamRecorder"
    private val HLS_REGEX = Regex("\\.m3u8?($|\\?|#)", RegexOption.IGNORE_CASE)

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

    fun isHlsStream(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return false
        return HLS_REGEX.containsMatchIn(trimmed)
    }

    fun startRecording(
        station: Station,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (isRecording) {
            onError("Recording is already active")
            return
        }

        if (isHlsStream(station.streamUrl)) {
            onError("Recording is not supported for HLS streams")
            return
        }

        val context = appContext ?: run {
            onError("Recorder not initialized")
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
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) PureDesiRadio/1.2")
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
                currentOutputStream = null
                try {
                    inputStream?.close()
                } catch (_: Exception) {}
                try {
                    currentConnection?.disconnect()
                } catch (_: Exception) {}
                currentConnection = null

                if (!stopRequested) {
                    withContext(NonCancellable) {
                        tickerJob?.cancel()
                        tickerJob = null
                        persistCompletedRecording()
                    }
                }
            }
        }
    }

    suspend fun stopRecording(): Recording? {
        stopRequested = true

        tickerJob?.cancel()
        tickerJob = null

        val activeJob = recordingJob
        recordingJob = null
        activeJob?.cancel()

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

    private suspend fun persistCompletedRecording(): Recording? {
        val station = activeStation
        val file = currentFile
        activeStation = null
        currentFile = null

        val elapsedMillis = System.currentTimeMillis() - recordStartTime
        val durationSec = (elapsedMillis / 1000).coerceAtLeast(1)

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
}
