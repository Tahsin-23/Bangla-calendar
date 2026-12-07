package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val DEFAULT_REMINDER_MINUTES = intPreferencesKey("default_reminder_minutes")
  }

  val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
    val language = prefs[Keys.LANGUAGE]?.let {
      runCatching { AppLanguage.valueOf(it) }.getOrNull()
    } ?: AppLanguage.BANGLA

    val themeMode = prefs[Keys.THEME_MODE]?.let {
      runCatching { ThemeMode.valueOf(it) }.getOrNull()
    } ?: ThemeMode.LIGHT

    UserPreferences(
      language = language,
      themeMode = themeMode,
      notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
      defaultReminderMinutes = prefs[Keys.DEFAULT_REMINDER_MINUTES] ?: 30,
    )
  }

  suspend fun getCurrentPreferences(): UserPreferences = preferencesFlow.first()

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setThemeMode(themeMode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
  }

  suspend fun setDefaultReminderMinutes(minutes: Int) {
    context.dataStore.edit { it[Keys.DEFAULT_REMINDER_MINUTES] = minutes }
  }
}
