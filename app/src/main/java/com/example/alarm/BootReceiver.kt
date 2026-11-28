package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Re-registers the radio wake-up alarm after a device reboot. Alarms are
 * cleared when the device restarts, so without this receiver a saved alarm
 * would silently stop working after the next reboot.
 */
class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        try {
            AlarmManagerHelper.rescheduleAfterReboot(context)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore alarm after reboot", e)
        }
    }
}
