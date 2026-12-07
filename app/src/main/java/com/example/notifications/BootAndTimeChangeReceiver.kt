package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.EventRepository
import com.example.icon.DynamicIconManager
import com.example.icon.DynamicIconScheduler
import com.example.widget.BanglaCalendarWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootAndTimeChangeReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val action = intent.action ?: return
    if (
      action == Intent.ACTION_BOOT_COMPLETED ||
      action == Intent.ACTION_TIME_CHANGED ||
      action == Intent.ACTION_TIMEZONE_CHANGED ||
      action == Intent.ACTION_DATE_CHANGED ||
      action == Intent.ACTION_LOCALE_CHANGED ||
      action == Intent.ACTION_MY_PACKAGE_REPLACED
    ) {
      val appCtx = context.applicationContext
      BanglaCalendarWidgetProvider.updateAllWidgets(appCtx)

      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
        try {
          DynamicIconManager.syncIcon(appCtx, forceRefresh = false)
          DynamicIconScheduler.ensureAllScheduled(appCtx)

          val prefs = PreferencesRepository(appCtx).getCurrentPreferences()
          if (!prefs.notificationsEnabled) return@launch
          val dao = AppDatabase.getInstance(appCtx).eventDao()
          val events = EventRepository(dao).getEventsWithRemindersOnce()
          events.forEach { event ->
            EventReminderScheduler.scheduleEventReminder(appCtx, event)
          }
        } finally {
          pendingResult.finish()
        }
      }
    }
  }
}
