package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.model.Station
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar

data class AlarmState(
    val isEnabled: Boolean = false,
    val hour: Int = 6,
    val minute: Int = 30,
    val stationId: String = "bollywood_gaane_purane",
    val stationName: String = "Bollywood Gaane Purane"
)

object AlarmManagerHelper {
    private const val TAG = "AlarmManagerHelper"
    private const val PREFS_NAME = "tarang_alarm_prefs"
    private const val KEY_ENABLED = "alarm_enabled"
    private const val KEY_HOUR = "alarm_hour"
    private const val KEY_MINUTE = "alarm_minute"
    private const val KEY_STATION_ID = "alarm_station_id"
    private const val KEY_STATION_NAME = "alarm_station_name"
    private const val ALARM_REQUEST_CODE = 4040

    private val _alarmState = MutableStateFlow(AlarmState())
    val alarmState: StateFlow<AlarmState> = _alarmState.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean(KEY_ENABLED, false)
        val hour = prefs.getInt(KEY_HOUR, 6)
        val minute = prefs.getInt(KEY_MINUTE, 30)
        val stationId = prefs.getString(KEY_STATION_ID, "bollywood_gaane_purane") ?: "bollywood_gaane_purane"
        val stationName = prefs.getString(KEY_STATION_NAME, "Bollywood Gaane Purane") ?: "Bollywood Gaane Purane"

        _alarmState.update {
            AlarmState(
                isEnabled = isEnabled,
                hour = hour,
                minute = minute,
                stationId = stationId,
                stationName = stationName
            )
        }
    }

    fun setAlarm(context: Context, hour: Int, minute: Int, station: Station) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, RadioAlarmReceiver::class.java).apply {
            putExtra(RadioAlarmReceiver.EXTRA_STATION_ID, station.id)
            putExtra(RadioAlarmReceiver.EXTRA_STATION_NAME, station.name)
            putExtra(RadioAlarmReceiver.EXTRA_STREAM_URL, station.streamUrl)
            putExtra(RadioAlarmReceiver.EXTRA_LANGUAGE, station.language)
            putExtra(RadioAlarmReceiver.EXTRA_CATEGORY, station.category)
            putExtra(RadioAlarmReceiver.EXTRA_FREQUENCY, station.frequency)
            putExtra(RadioAlarmReceiver.EXTRA_DESCRIPTION, station.description)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean(KEY_ENABLED, true)
                .putInt(KEY_HOUR, hour)
                .putInt(KEY_MINUTE, minute)
                .putString(KEY_STATION_ID, station.id)
                .putString(KEY_STATION_NAME, station.name)
                .apply()

            _alarmState.update {
                AlarmState(
                    isEnabled = true,
                    hour = hour,
                    minute = minute,
                    stationId = station.id,
                    stationName = station.name
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm", e)
        }
    }

    fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RadioAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, false).apply()

        _alarmState.update { it.copy(isEnabled = false) }
    }
}
