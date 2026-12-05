package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WorkoutReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val pendingResult = goAsync()
    val appContext = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val settings = UserPreferencesRepository(appContext).reminderSettingsFlow.first()
        if (settings.enabled) {
          ReminderScheduler.showWorkoutNotification(appContext, isTest = false)
          ReminderScheduler.scheduleDailyReminder(
            context = appContext,
            hour = settings.hour,
            minute = settings.minute,
            forceNextDay = true,
          )
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
