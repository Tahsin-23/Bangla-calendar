package com.example.icon

import android.app.job.JobParameters
import android.app.job.JobService
import com.example.widget.BanglaCalendarWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class DynamicIconJobService : JobService() {

  private var runningJob: Job? = null

  override fun onStartJob(params: JobParameters?): Boolean {
    val appCtx = applicationContext
    runningJob = CoroutineScope(Dispatchers.IO).launch {
      try {
        DynamicIconManager.syncIcon(appCtx, forceRefresh = false)
        BanglaCalendarWidgetProvider.updateAllWidgets(appCtx)
        DynamicIconScheduler.scheduleNextMidnightUpdate(appCtx)
      } finally {
        jobFinished(params, false)
      }
    }
    return true
  }

  override fun onStopJob(params: JobParameters?): Boolean {
    runningJob?.cancel()
    return true
  }
}
