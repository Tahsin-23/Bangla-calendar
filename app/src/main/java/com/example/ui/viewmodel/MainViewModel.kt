package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.EventEntity
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.EventRepository
import com.example.data.repository.HolidayRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.BanglaDate
import com.example.domain.model.CalDate
import com.example.domain.model.EventCategory
import com.example.domain.model.Holiday
import com.example.domain.model.HolidayCategory
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.icon.DynamicIconManager
import com.example.icon.DynamicIconScheduler
import com.example.icon.DynamicIconStatus
import com.example.icon.DynamicIconSyncOutcome
import com.example.notifications.EventReminderScheduler
import com.example.widget.BanglaCalendarWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val database = AppDatabase.getInstance(appContext)
  private val eventRepository = EventRepository(database.eventDao())
  private val preferencesRepository = PreferencesRepository(appContext)

  val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferences(),
    )

  val allEvents: StateFlow<List<EventEntity>> = eventRepository.allEvents
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val initialToday = CalDate.today()
  private val initialBanglaToday = BanglaCalendarConverter.toBanglaDate(initialToday)

  private val _today = MutableStateFlow(initialToday)
  val today: StateFlow<CalDate> = _today.asStateFlow()

  private val _selectedDate = MutableStateFlow(initialToday)
  val selectedDate: StateFlow<CalDate> = _selectedDate.asStateFlow()

  private val _banglaYearMonth = MutableStateFlow(initialBanglaToday.year to initialBanglaToday.month)
  val banglaYearMonth: StateFlow<Pair<Int, Int>> = _banglaYearMonth.asStateFlow()

  private val _englishYearMonth = MutableStateFlow(initialToday.year to initialToday.month)
  val englishYearMonth: StateFlow<Pair<Int, Int>> = _englishYearMonth.asStateFlow()

  private val _holidayYear = MutableStateFlow(initialToday.year)
  val holidayYear: StateFlow<Int> = _holidayYear.asStateFlow()

  private val _holidayCategoryFilter = MutableStateFlow<HolidayCategory?>(null)
  val holidayCategoryFilter: StateFlow<HolidayCategory?> = _holidayCategoryFilter.asStateFlow()

  private val _holidaySearchQuery = MutableStateFlow("")
  val holidaySearchQuery: StateFlow<String> = _holidaySearchQuery.asStateFlow()

  private val _dynamicIconStatus = MutableStateFlow(DynamicIconManager.getStatus(appContext))
  val dynamicIconStatus: StateFlow<DynamicIconStatus> = _dynamicIconStatus.asStateFlow()

  fun refreshToday() {
    val current = CalDate.today()
    if (current != _today.value) {
      _today.value = current
      BanglaCalendarWidgetProvider.updateAllWidgets(appContext)
      syncDynamicIcon(forceRefresh = false)
    }
  }

  fun syncDynamicIcon(forceRefresh: Boolean = false, onFinished: ((DynamicIconSyncOutcome) -> Unit)? = null) {
    viewModelScope.launch {
      val outcome = withContext(Dispatchers.IO) {
        DynamicIconScheduler.ensureAllScheduled(appContext)
        DynamicIconManager.syncIcon(appContext, forceRefresh = forceRefresh)
      }
      _dynamicIconStatus.value = DynamicIconManager.getStatus(appContext)
      onFinished?.invoke(outcome)
    }
  }

  fun setDynamicIconEnabled(enabled: Boolean) {
    viewModelScope.launch {
      val updatedStatus = withContext(Dispatchers.IO) {
        DynamicIconScheduler.ensureAllScheduled(appContext)
        DynamicIconManager.setDynamicIconEnabled(appContext, enabled)
      }
      _dynamicIconStatus.value = updatedStatus
    }
  }

  fun selectDate(date: CalDate) {
    _selectedDate.value = date
    val bangla = BanglaCalendarConverter.toBanglaDate(date)
    _banglaYearMonth.value = bangla.year to bangla.month
    _englishYearMonth.value = date.year to date.month
  }

  fun jumpToToday() {
    val now = CalDate.today()
    _today.value = now
    selectDate(now)
  }

  fun previousBanglaMonth() {
    val (y, m) = _banglaYearMonth.value
    _banglaYearMonth.value = BanglaCalendarConverter.previousBanglaMonth(y, m)
  }

  fun nextBanglaMonth() {
    val (y, m) = _banglaYearMonth.value
    _banglaYearMonth.value = BanglaCalendarConverter.nextBanglaMonth(y, m)
  }

  fun setBanglaYearMonth(year: Int, month: Int) {
    _banglaYearMonth.value = year to month
    val firstDayGreg = BanglaCalendarConverter.toGregorianDate(year, month, 1)
    _selectedDate.value = firstDayGreg
    _englishYearMonth.value = firstDayGreg.year to firstDayGreg.month
  }

  fun previousEnglishMonth() {
    val (y, m) = _englishYearMonth.value
    _englishYearMonth.value = BanglaCalendarConverter.previousGregorianMonth(y, m)
  }

  fun nextEnglishMonth() {
    val (y, m) = _englishYearMonth.value
    _englishYearMonth.value = BanglaCalendarConverter.nextGregorianMonth(y, m)
  }

  fun setEnglishYearMonth(year: Int, month: Int) {
    _englishYearMonth.value = year to month
    val firstDay = CalDate(year, month, 1)
    _selectedDate.value = firstDay
    val bangla = BanglaCalendarConverter.toBanglaDate(firstDay)
    _banglaYearMonth.value = bangla.year to bangla.month
  }

  fun setHolidayYear(year: Int) {
    _holidayYear.value = year.coerceIn(1971, 2100)
  }

  fun setHolidayCategoryFilter(category: HolidayCategory?) {
    _holidayCategoryFilter.value = category
  }

  fun setHolidaySearchQuery(query: String) {
    _holidaySearchQuery.value = query
  }

  fun getHolidaysForDate(date: CalDate): List<Holiday> =
    HolidayRepository.getHolidaysForDate(date)

  fun getHolidaysForBanglaGrid(cells: List<BanglaDate?>): Map<CalDate, List<Holiday>> {
    val valid = cells.filterNotNull()
    if (valid.isEmpty()) return emptyMap()
    return HolidayRepository.getHolidaysInRange(valid.first().gregorianDate, valid.last().gregorianDate)
  }

  fun getHolidaysForEnglishMonth(year: Int, month: Int): Map<CalDate, List<Holiday>> =
    HolidayRepository.getHolidaysForMonth(year, month)

  fun saveEvent(
    existingId: Long = 0L,
    title: String,
    description: String,
    date: CalDate,
    hour: Int,
    minute: Int,
    category: EventCategory,
    reminderMinutesBefore: Int,
    reminderEnabled: Boolean,
  ) {
    viewModelScope.launch {
      val cleanTitle = title.trim()
      if (cleanTitle.isEmpty()) return@launch
      val entity = EventEntity(
        id = existingId,
        title = cleanTitle,
        description = description.trim(),
        dateIso = date.toIsoString(),
        hour = hour,
        minute = minute,
        categoryName = category.name,
        reminderMinutesBefore = reminderMinutesBefore,
        reminderEnabled = reminderEnabled && reminderMinutesBefore >= 0,
      )
      val savedId = eventRepository.upsertEvent(entity)
      val savedEntity = entity.copy(id = savedId)
      if (preferences.value.notificationsEnabled && savedEntity.reminderEnabled) {
        EventReminderScheduler.scheduleEventReminder(appContext, savedEntity)
      } else {
        EventReminderScheduler.cancelEventReminder(appContext, savedId)
      }
      selectDate(date)
    }
  }

  fun deleteEvent(event: EventEntity) {
    viewModelScope.launch {
      EventReminderScheduler.cancelEventReminder(appContext, event.id)
      eventRepository.deleteEvent(event)
    }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch {
      preferencesRepository.setLanguage(language)
      BanglaCalendarWidgetProvider.updateAllWidgets(appContext)
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch {
      preferencesRepository.setThemeMode(mode)
      BanglaCalendarWidgetProvider.updateAllWidgets(appContext)
    }
  }

  fun setNotificationsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setNotificationsEnabled(enabled)
      val events = eventRepository.getEventsWithRemindersOnce()
      events.forEach { event ->
        if (enabled && event.reminderEnabled) {
          EventReminderScheduler.scheduleEventReminder(appContext, event)
        } else {
          EventReminderScheduler.cancelEventReminder(appContext, event.id)
        }
      }
    }
  }

  fun setDefaultReminderMinutes(minutes: Int) {
    viewModelScope.launch {
      preferencesRepository.setDefaultReminderMinutes(minutes)
    }
  }
}
