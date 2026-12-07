package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.preferences.PreferencesRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.CalDate
import com.example.domain.model.DigitFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderBroadcastReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val eventId = intent.getLongExtra(EventReminderScheduler.EXTRA_EVENT_ID, 0L)
    val title = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_TITLE) ?: return
    val desc = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_DESC).orEmpty()
    val dateIso = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_DATE_ISO)
    val hour = intent.getIntExtra(EventReminderScheduler.EXTRA_EVENT_HOUR, 9)
    val minute = intent.getIntExtra(EventReminderScheduler.EXTRA_EVENT_MINUTE, 0)

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val prefs = PreferencesRepository(context).getCurrentPreferences()
        if (!prefs.notificationsEnabled) return@launch

        val timeFormatted = formatTime(hour, minute, prefs.language)
        val dateText = dateIso?.let { iso ->
          runCatching {
            val greg = CalDate.fromIsoString(iso)
            val bangla = BanglaCalendarConverter.toBanglaDate(greg)
            if (prefs.language == AppLanguage.BANGLA) {
              bangla.formattedDateBn()
            } else {
              "${greg.day}/${greg.month}/${greg.year} (${bangla.formattedDateEn()})"
            }
          }.getOrNull()
        }

        val body = buildString {
          if (dateText != null) {
            append(dateText)
            append(" • ")
          }
          append(timeFormatted)
          if (desc.isNotBlank()) {
            append(" — ")
            append(desc)
          }
        }

        NotificationHelper.showEventReminderNotification(
          context = context,
          eventId = eventId,
          title = title,
          contentText = body,
        )
      } finally {
        pendingResult.finish()
      }
    }
  }

  private fun formatTime(hour: Int, minute: Int, language: AppLanguage): String {
    val isPm = hour >= 12
    val hour12 = when {
      hour == 0 -> 12
      hour > 12 -> hour - 12
      else -> hour
    }
    val minStr = minute.toString().padStart(2, '0')
    return if (language == AppLanguage.BANGLA) {
      val period = when {
        hour < 5 -> "রাত"
        hour < 12 -> "সকাল"
        hour < 16 -> "দুপুর"
        hour < 18 -> "বিকাল"
        hour < 20 -> "সন্ধ্যা"
        else -> "রাত"
      }
      "$period ${DigitFormatter.toBanglaDigits("$hour12:$minStr")}"
    } else {
      val suffix = if (isPm) "PM" else "AM"
      "$hour12:$minStr $suffix"
    }
  }
}
