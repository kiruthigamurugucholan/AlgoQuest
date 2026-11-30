package com.example.myapplication.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.myapplication.data.remote.TokenManager

class BootReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "AlgoQuestReminder"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        Log.i(TAG, "BootReceiver onReceive: Device boot or package replaced action=$action")

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val tokenManager = TokenManager.getInstance(context)
            val isLoggedIn = tokenManager.isLoggedIn()
            if (!isLoggedIn) {
                // If user is logged out, do not restore reminders after restart
                Log.w(TAG, "BootReceiver: User is logged out after reboot. Cancelling all alarms.")
                ReminderScheduler.cancelAllReminders(context)
                return
            }

            // Restore reminders only when:
            // 1. A valid logged-in session exists
            // 2. Reminders are enabled in saved preferences
            Log.i(TAG, "BootReceiver: User is logged in after reboot. Restoring enabled reminders...")
            ReminderScheduler.restoreEnabledReminders(context)
        }
    }
}
