package com.example.icon

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import java.util.TimeZone

object DynamicIconScheduler {

  private const val MIDNIGHT_REQUEST_CODE = 7400
  private const val JOB_ID_PERIODIC_SYNC = 7401
  private const val PERIODIC_INTERVAL_MS = 4L * 60L * 60L * 1000L

  fun ensureAllScheduled(context: Context) {
    val appCtx = context.applicationContext
    scheduleNextMidnightUpdate(appCtx)
    ensurePeriodicJobScheduled(appCtx)
  }

  fun scheduleNextMidnightUpdate(context: Context) {
    val appCtx = context.applicationContext
    val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

    val nextMidnight = Calendar.getInstance(TimeZone.getDefault()).apply {
      add(Calendar.DAY_OF_YEAR, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 5)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val intent = Intent(appCtx, DynamicIconMidnightReceiver::class.java).apply {
      action = DynamicIconMidnightReceiver.ACTION_MIDNIGHT_ICON_REFRESH
    }
    val pendingIntent = PendingIntent.getBroadcast(
      appCtx,
      MIDNIGHT_REQUEST_CODE,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
          alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextMidnight,
            pendingIntent,
          )
        } else {
          alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextMidnight,
            pendingIntent,
          )
        }
      } else {
        alarmManager.setExactAndAllowWhileIdle(
          AlarmManager.RTC_WAKEUP,
          nextMidnight,
          pendingIntent,
        )
      }
    } catch (_: SecurityException) {
      alarmManager.setAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        nextMidnight,
        pendingIntent,
      )
    }
  }

  fun ensurePeriodicJobScheduled(context: Context) {
    val appCtx = context.applicationContext
    val scheduler = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
    if (scheduler.getPendingJob(JOB_ID_PERIODIC_SYNC) != null) return

    val componentName = ComponentName(appCtx, DynamicIconJobService::class.java)
    val builder = JobInfo.Builder(JOB_ID_PERIODIC_SYNC, componentName)
      .setPersisted(true)
      .setRequiredNetworkType(JobInfo.NETWORK_TYPE_NONE)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      builder.setPeriodic(PERIODIC_INTERVAL_MS, 30L * 60L * 1000L)
    } else {
      builder.setPeriodic(PERIODIC_INTERVAL_MS)
    }

    runCatching {
      scheduler.schedule(builder.build())
    }
  }
}
