package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
    val stationName: String = "Bollywood Gaane Purane",
    val streamUrl: String = "",
    val needsExactAlarmPermission: Boolean = false
)

object AlarmManagerHelper {
    private const val TAG = "AlarmManagerHelper"
    private const val PREFS_NAME = "tarang_alarm_prefs"
    private const val KEY_ENABLED = "alarm_enabled"
    private const val KEY_HOUR = "alarm_hour"
    private const val KEY_MINUTE = "alarm_minute"
    private const val KEY_STATION_ID = "alarm_station_id"
    private const val KEY_STATION_NAME = "alarm_station_name"
    private const val KEY_STREAM_URL = "alarm_stream_url"
    private const val KEY_LANGUAGE = "alarm_language"
    private const val KEY_CATEGORY = "alarm_category"
    private const val KEY_FREQUENCY = "alarm_frequency"
    private const val KEY_DESCRIPTION = "alarm_description"
    private const val ALARM_REQUEST_CODE = 4040

    private val _alarmState = MutableStateFlow(AlarmState())
    val alarmState: StateFlow<AlarmState> = _alarmState.asStateFlow()

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun refreshExactAlarmPermission(context: Context) {
        val needsPermission = !canScheduleExactAlarms(context)
        _alarmState.update { it.copy(needsExactAlarmPermission = needsPermission) }
    }

    fun exactAlarmSettingsIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    }

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean(KEY_ENABLED, false)
        val hour = prefs.getInt(KEY_HOUR, 6)
        val minute = prefs.getInt(KEY_MINUTE, 30)
        val stationId = prefs.getString(KEY_STATION_ID, "bollywood_gaane_purane") ?: "bollywood_gaane_purane"
        val stationName = prefs.getString(KEY_STATION_NAME, "Bollywood Gaane Purane") ?: "Bollywood Gaane Purane"
        val streamUrl = prefs.getString(KEY_STREAM_URL, "") ?: ""
        val needsPermission = !canScheduleExactAlarms(context)

        _alarmState.update {
            AlarmState(
                isEnabled = isEnabled,
                hour = hour,
                minute = minute,
                stationId = stationId,
                stationName = stationName,
                streamUrl = streamUrl,
                needsExactAlarmPermission = needsPermission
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

        val canExact = canScheduleExactAlarms(context)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (canExact) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    Log.w(TAG, "Exact alarm permission not granted; falling back to inexact idle-allowed alarm")
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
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
                .putString(KEY_STREAM_URL, station.streamUrl)
                .putString(KEY_LANGUAGE, station.language)
                .putString(KEY_CATEGORY, station.category)
                .putString(KEY_FREQUENCY, station.frequency)
                .putString(KEY_DESCRIPTION, station.description)
                .apply()

            _alarmState.update {
                AlarmState(
                    isEnabled = true,
                    hour = hour,
                    minute = minute,
                    stationId = station.id,
                    stationName = station.name,
                    streamUrl = station.streamUrl,
                    needsExactAlarmPermission = !canExact
                )
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException scheduling exact alarm; falling back to inexact alarm", e)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } catch (fallbackEx: Exception) {
                Log.e(TAG, "Failed fallback alarm scheduling", fallbackEx)
            }
            _alarmState.update { it.copy(needsExactAlarmPermission = true) }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm", e)
        }
    }

    fun rescheduleAfterReboot(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, false)) return false

        val stationId = prefs.getString(KEY_STATION_ID, null) ?: return false
        val streamUrl = prefs.getString(KEY_STREAM_URL, null) ?: return false
        if (stationId.isBlank() || streamUrl.isBlank()) return false

        val hour = prefs.getInt(KEY_HOUR, 6)
        val minute = prefs.getInt(KEY_MINUTE, 30)
        val station = Station(
            id = stationId,
            name = prefs.getString(KEY_STATION_NAME, "Morning Radio") ?: "Morning Radio",
            streamUrl = streamUrl,
            language = prefs.getString(KEY_LANGUAGE, "Unknown") ?: "Unknown",
            category = prefs.getString(KEY_CATEGORY, "Radio") ?: "Radio",
            frequency = prefs.getString(KEY_FREQUENCY, "Live Alarm") ?: "Live Alarm",
            description = prefs.getString(KEY_DESCRIPTION, "") ?: ""
        )

        setAlarm(context, hour, minute, station)
        return true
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

        _alarmState.update {
            it.copy(
                isEnabled = false,
                needsExactAlarmPermission = !canScheduleExactAlarms(context)
            )
        }
    }
}
