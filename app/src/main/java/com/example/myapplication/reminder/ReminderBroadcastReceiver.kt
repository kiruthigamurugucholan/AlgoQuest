package com.example.myapplication.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.myapplication.data.remote.TokenManager

class ReminderBroadcastReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "AlgoQuestReminder"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        Log.i(TAG, "ReminderBroadcastReceiver onReceive: Alarm event triggered! action=$action")

        val tokenManager = TokenManager.getInstance(context)
        val isLoggedIn = tokenManager.isLoggedIn()
        if (!isLoggedIn) {
            Log.w(TAG, "ReminderBroadcastReceiver: Suppressing notification because user is logged out. Cancelling all alarms.")
            ReminderScheduler.cancelAllReminders(context)
            return
        }

        val prefs = ReminderPreferences.getInstance(context)

        when (action) {
            ReminderScheduler.ACTION_STREAK_REMINDER -> {
                val streakEnabled = prefs.isStreakReminderEnabled()
                Log.d(TAG, "ReminderBroadcastReceiver: Handling ACTION_STREAK_REMINDER (streakEnabled=$streakEnabled)")
                if (streakEnabled) {
                    val result = ReminderScheduler.showStreakNotification(context)
                    Log.i(TAG, "ReminderBroadcastReceiver: Streak notification result=$result")
                    // Reschedule streak reminder for the next day
                    ReminderScheduler.scheduleStreakReminder(context)
                } else {
                    Log.d(TAG, "ReminderBroadcastReceiver: Streak reminder is disabled in preferences. Cancelling.")
                    ReminderScheduler.cancelStreakReminder(context)
                }
            }
            ReminderScheduler.ACTION_DAILY_REMINDER, null -> {
                val dailyEnabled = prefs.isReminderEnabled()
                Log.d(TAG, "ReminderBroadcastReceiver: Handling ACTION_DAILY_REMINDER (dailyEnabled=$dailyEnabled)")
                if (dailyEnabled) {
                    ReminderScheduler.showReminderNotification(context)
                    // Reschedule daily reminder for the next day
                    ReminderScheduler.scheduleDailyReminder(context)
                } else {
                    Log.d(TAG, "ReminderBroadcastReceiver: Daily reminder is disabled in preferences. Cancelling.")
                    ReminderScheduler.cancelDailyReminder(context)
                }
            }
            else -> {
                Log.w(TAG, "ReminderBroadcastReceiver: Received unknown action: $action")
            }
        }
    }
}
