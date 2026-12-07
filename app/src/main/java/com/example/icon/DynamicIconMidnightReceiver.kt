package com.example.icon

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.widget.BanglaCalendarWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DynamicIconMidnightReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    val pendingResult = goAsync()
    val appCtx = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        DynamicIconManager.syncIcon(appCtx, forceRefresh = false)
        BanglaCalendarWidgetProvider.updateAllWidgets(appCtx)
        DynamicIconScheduler.scheduleNextMidnightUpdate(appCtx)
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    const val ACTION_MIDNIGHT_ICON_REFRESH = "com.example.action.MIDNIGHT_ICON_REFRESH"
  }
}
