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

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean(KEY_ENABLED, false)
        val hour = prefs.getInt(KEY_HOUR, 6)
        val minute = prefs.getInt(KEY_MINUTE, 30)
        val stationId = prefs.getString(KEY_STATION_ID, "bollywood_gaane_purane") ?: "bollywood_gaane_purane"
        val stationName = prefs.getString(KEY_STATION_NAME, "Bollywood Gaane Purane") ?: "Bollywood Gaane Purane"
        val streamUrl = prefs.getString(KEY_STREAM_URL, "") ?: ""

        _alarmState.update {
            AlarmState(
                isEnabled = isEnabled,
                hour = hour,
                minute = minute,
                stationId = stationId,
                stationName = stationName,
                streamUrl = streamUrl,
                needsExactAlarmPermission = isEnabled && !canScheduleExactAlarms(context)
            )
        }
    }

    /** Re-checks the exact alarm permission and updates [AlarmState] accordingly. */
    fun refreshExactAlarmPermission(context: Context) {
        _alarmState.update {
            it.copy(needsExactAlarmPermission = it.isEnabled && !canScheduleExactAlarms(context))
        }
    }

    private fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    /**
     * Returns an intent that opens the system dialog requesting the
     * SCHEDULE_EXACT_ALARM permission (Android 12+), or null when not applicable.
     */
    fun exactAlarmSettingsIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return Intent(
            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            Uri.parse("package:${context.packageName}")
        )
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

        // Persist the FULL station (including streamUrl) so the alarm can be
        // restored exactly as configured after a device reboot.
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        try {
            scheduleAlarm(alarmManager, calendar.timeInMillis, pendingIntent)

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
                    needsExactAlarmPermission = !canScheduleExactAlarms(context)
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm", e)
        }
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canScheduleExact) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            // SCHEDULE_EXACT_ALARM was not granted: calling setExactAndAllowWhileIdle()
            // would throw SecurityException. Fall back to an inexact alarm so the
            // wake-up radio still fires (possibly a few minutes late) instead of
            // crashing or not firing at all.
            Log.w(TAG, "SCHEDULE_EXACT_ALARM not granted; using inexact alarm")
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /**
     * Restores the persisted alarm after a device reboot. Alarms do not survive
     * reboots on their own; BootReceiver invokes this from ACTION_BOOT_COMPLETED.
     */
    fun rescheduleAfterReboot(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, false)) return

        val stationId = prefs.getString(KEY_STATION_ID, null)
        val stationName = prefs.getString(KEY_STATION_NAME, null)
        val streamUrl = prefs.getString(KEY_STREAM_URL, null)

        if (stationId.isNullOrBlank() || stationName.isNullOrBlank() || streamUrl.isNullOrBlank()) {
            Log.w(TAG, "Alarm restore skipped: incomplete persisted station data")
            return
        }

        val station = Station(
            id = stationId,
            name = stationName,
            streamUrl = streamUrl,
            language = prefs.getString(KEY_LANGUAGE, "Hindi") ?: "Hindi",
            category = prefs.getString(KEY_CATEGORY, "Radio") ?: "Radio",
            frequency = prefs.getString(KEY_FREQUENCY, "Live") ?: "Live",
            description = prefs.getString(KEY_DESCRIPTION, "") ?: ""
        )

        val hour = prefs.getInt(KEY_HOUR, 6)
        val minute = prefs.getInt(KEY_MINUTE, 30)

        Log.i(TAG, "Restoring alarm after reboot for ${station.name} at $hour:$minute")
        setAlarm(context, hour, minute, station)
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

        _alarmState.update { it.copy(isEnabled = false, needsExactAlarmPermission = false) }
    }
}
