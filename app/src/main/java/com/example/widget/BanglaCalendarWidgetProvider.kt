package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.HolidayRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.CalDate
import com.example.domain.model.DigitFormatter
import com.example.ui.strings.AppStrings
import kotlinx.coroutines.runBlocking

class BanglaCalendarWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    for (appWidgetId in appWidgetIds) {
      updateAppWidget(context, appWidgetManager, appWidgetId)
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    val action = intent.action
    if (
      action == Intent.ACTION_DATE_CHANGED ||
      action == Intent.ACTION_TIME_CHANGED ||
      action == Intent.ACTION_TIMEZONE_CHANGED ||
      action == Intent.ACTION_BOOT_COMPLETED
    ) {
      updateAllWidgets(context)
    }
  }

  companion object {
    fun updateAllWidgets(context: Context) {
      val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
      val componentName = ComponentName(context, BanglaCalendarWidgetProvider::class.java)
      val widgetIds = appWidgetManager.getAppWidgetIds(componentName)
      for (widgetId in widgetIds) {
        updateAppWidget(context, appWidgetManager, widgetId)
      }
    }

    private fun updateAppWidget(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetId: Int,
    ) {
      val prefs = runBlocking { PreferencesRepository(context).getCurrentPreferences() }
      val strings = AppStrings.forLanguage(prefs.language)
      val today = CalDate.today()
      val banglaToday = BanglaCalendarConverter.toBanglaDate(today)
      val holidaysToday = HolidayRepository.getHolidaysForDate(today)

      val views = RemoteViews(context.packageName, R.layout.widget_bangla_calendar)

      views.setTextViewText(
        R.id.widget_app_title,
        if (prefs.language == AppLanguage.BANGLA) "বাংলা ক্যালেন্ডার" else "Bangla Calendar",
      )

      views.setTextViewText(
        R.id.widget_bangla_day,
        "${DigitFormatter.toBanglaDigits(banglaToday.day)} ${banglaToday.monthNameBn}",
      )

      views.setTextViewText(
        R.id.widget_bangla_month_year,
        "${DigitFormatter.toBanglaDigits(banglaToday.year)} বঙ্গাব্দ",
      )

      val weekdaySeasonText = if (prefs.language == AppLanguage.BANGLA) {
        "${banglaToday.weekdayBn} • ${banglaToday.seasonBn}"
      } else {
        "${banglaToday.weekdayEn} • ${banglaToday.seasonEn}"
      }
      views.setTextViewText(R.id.widget_weekday_season, weekdaySeasonText)

      views.setTextViewText(
        R.id.widget_english_date,
        strings.formatEnglishDateShort(today),
      )

      val holidayBanner = holidaysToday.firstOrNull()?.let {
        if (prefs.language == AppLanguage.BANGLA) it.titleBn else it.titleEn
      }.orEmpty()
      views.setTextViewText(R.id.widget_holiday_label, holidayBanner)

      val launchIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
      val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
      views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

      appWidgetManager.updateAppWidget(appWidgetId, views)
    }
  }
}
