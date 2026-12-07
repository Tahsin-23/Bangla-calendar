package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.entity.EventEntity

object EventReminderScheduler {

  const val EXTRA_EVENT_ID = "reminder_event_id"
  const val EXTRA_EVENT_TITLE = "reminder_event_title"
  const val EXTRA_EVENT_DESC = "reminder_event_desc"
  const val EXTRA_EVENT_DATE_ISO = "reminder_event_date_iso"
  const val EXTRA_EVENT_HOUR = "reminder_event_hour"
  const val EXTRA_EVENT_MINUTE = "reminder_event_minute"

  fun scheduleEventReminder(context: Context, event: EventEntity) {
    cancelEventReminder(context, event.id)
    val triggerAtMillis = event.triggerTimestampMillis() ?: return
    if (triggerAtMillis <= System.currentTimeMillis()) return

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(context, event)

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
          alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent,
          )
        } else {
          alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent,
          )
        }
      } else {
        alarmManager.setExactAndAllowWhileIdle(
          AlarmManager.RTC_WAKEUP,
          triggerAtMillis,
          pendingIntent,
        )
      }
    } catch (_: SecurityException) {
      alarmManager.setAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent,
      )
    }
  }

  fun cancelEventReminder(context: Context, eventId: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, ReminderBroadcastReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
      context,
      eventId.toInt(),
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
    )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  fun canScheduleExactAlarms(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  private fun buildPendingIntent(context: Context, event: EventEntity): PendingIntent {
    val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
      putExtra(EXTRA_EVENT_ID, event.id)
      putExtra(EXTRA_EVENT_TITLE, event.title)
      putExtra(EXTRA_EVENT_DESC, event.description)
      putExtra(EXTRA_EVENT_DATE_ISO, event.dateIso)
      putExtra(EXTRA_EVENT_HOUR, event.hour)
      putExtra(EXTRA_EVENT_MINUTE, event.minute)
    }
    return PendingIntent.getBroadcast(
      context,
      event.id.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
