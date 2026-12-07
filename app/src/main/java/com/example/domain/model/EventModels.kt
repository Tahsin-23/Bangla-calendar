package com.example.domain.model

enum class EventCategory {
  BIRTHDAY,
  EXAM,
  ASSIGNMENT,
  DEADLINE,
  MEETING,
  TASK,
  OCCASION,
  CUSTOM,
}

enum class ReminderOffset(val minutesBefore: Int) {
  NONE(-1),
  AT_TIME(0),
  TEN_MINUTES(10),
  THIRTY_MINUTES(30),
  ONE_HOUR(60),
  ONE_DAY(1440);

  companion object {
    fun fromMinutes(minutes: Int): ReminderOffset =
      entries.firstOrNull { it.minutesBefore == minutes } ?: THIRTY_MINUTES
  }
}

enum class AppLanguage {
  BANGLA,
  ENGLISH,
}

enum class ThemeMode {
  LIGHT,
  DARK,
  SYSTEM,
}

data class UserPreferences(
  val language: AppLanguage = AppLanguage.BANGLA,
  val themeMode: ThemeMode = ThemeMode.LIGHT,
  val notificationsEnabled: Boolean = true,
  val defaultReminderMinutes: Int = 30,
)
