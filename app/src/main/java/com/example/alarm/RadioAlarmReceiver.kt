package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.service.RadioPlaybackService

class RadioAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_STATION_ID = "extra_station_id"
        const val EXTRA_STATION_NAME = "extra_station_name"
        const val EXTRA_STREAM_URL = "extra_stream_url"
        const val EXTRA_LANGUAGE = "extra_language"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_FREQUENCY = "extra_frequency"
        const val EXTRA_DESCRIPTION = "extra_description"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val streamUrl = intent.getStringExtra(EXTRA_STREAM_URL)
        val stationId = intent.getStringExtra(EXTRA_STATION_ID)
        val name = intent.getStringExtra(EXTRA_STATION_NAME) ?: "Morning Radio"
        val language = intent.getStringExtra(EXTRA_LANGUAGE) ?: "Hindi"
        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: "Radio"
        val frequency = intent.getStringExtra(EXTRA_FREQUENCY) ?: "Live Alarm"
        val description = intent.getStringExtra(EXTRA_DESCRIPTION) ?: "Live Radio Wake-up Alarm"

        if (!streamUrl.isNullOrBlank() && !stationId.isNullOrBlank()) {
            val serviceIntent = Intent(context, RadioPlaybackService::class.java).apply {
                action = RadioPlaybackService.ACTION_PLAY_STATION
                putExtra(RadioPlaybackService.EXTRA_STATION_ID, stationId)
                putExtra(RadioPlaybackService.EXTRA_STATION_NAME, name)
                putExtra(RadioPlaybackService.EXTRA_STREAM_URL, streamUrl)
                putExtra(RadioPlaybackService.EXTRA_LANGUAGE, language)
                putExtra(RadioPlaybackService.EXTRA_CATEGORY, category)
                putExtra(RadioPlaybackService.EXTRA_FREQUENCY, frequency)
                putExtra(RadioPlaybackService.EXTRA_DESCRIPTION, description)
            }

            try {
                ContextCompat.startForegroundService(context, serviceIntent)
            } catch (_: Exception) {
                try {
                    context.startService(serviceIntent)
                } catch (_: Exception) {}
            }
        }
    }
}
