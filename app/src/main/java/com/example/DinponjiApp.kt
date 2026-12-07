package com.example

import android.app.Application
import com.example.icon.DynamicIconScheduler
import com.example.notifications.NotificationHelper

class DinponjiApp : Application() {
  override fun onCreate() {
    super.onCreate()
    NotificationHelper.createNotificationChannel(this)
    DynamicIconScheduler.ensureAllScheduled(this)
  }
}
