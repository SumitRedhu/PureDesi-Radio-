package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.PlaybackStatus
import com.example.service.RadioPlayerManager

class RadioAppWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_WIDGET_PLAY_PAUSE = "com.puredesi.radio.ACTION_WIDGET_PLAY_PAUSE"
        const val ACTION_WIDGET_NEXT = "com.puredesi.radio.ACTION_WIDGET_NEXT"
        const val ACTION_WIDGET_PREV = "com.puredesi.radio.ACTION_WIDGET_PREV"

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, RadioAppWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (appWidgetIds.isNotEmpty()) {
                val intent = Intent(context, RadioAppWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
                }
                context.sendBroadcast(intent)
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val state = RadioPlayerManager.playbackState.value
        val station = state.currentStation
        val isPlaying = state.status == PlaybackStatus.PLAYING

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_radio_player)

            // Open App on click
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)

            // Station Text
            if (station != null) {
                views.setTextViewText(R.id.widget_station_title, station.name)
                val statusText = when (state.status) {
                    PlaybackStatus.PLAYING -> "● LIVE"
                    PlaybackStatus.BUFFERING -> "Buffering..."
                    PlaybackStatus.PAUSED -> "Paused"
                    PlaybackStatus.ERROR -> "Stream Error"
                    PlaybackStatus.IDLE -> "Idle"
                }
                views.setTextViewText(
                    R.id.widget_station_subtitle,
                    "${station.language} • ${station.frequency} [$statusText]"
                )
            } else {
                views.setTextViewText(R.id.widget_station_title, "Pure Desi Radio")
                views.setTextViewText(R.id.widget_station_subtitle, "Tap to stream live radio")
            }

            // Play / Pause Button PendingIntent
            val playPauseIntent = Intent(context, RadioAppWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_PLAY_PAUSE
            }
            val playPausePendingIntent = PendingIntent.getBroadcast(
                context,
                1,
                playPauseIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_play_pause, playPausePendingIntent)
            views.setImageViewResource(
                R.id.widget_btn_play_pause,
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
            )

            // Next Button PendingIntent
            val nextIntent = Intent(context, RadioAppWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_NEXT
            }
            val nextPendingIntent = PendingIntent.getBroadcast(
                context,
                2,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_next, nextPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_WIDGET_PLAY_PAUSE -> {
                RadioPlayerManager.togglePlayPause()
                updateAllWidgets(context)
            }
            ACTION_WIDGET_NEXT -> {
                RadioPlayerManager.playNext()
                updateAllWidgets(context)
            }
            ACTION_WIDGET_PREV -> {
                RadioPlayerManager.playPrevious()
                updateAllWidgets(context)
            }
        }
    }
}
