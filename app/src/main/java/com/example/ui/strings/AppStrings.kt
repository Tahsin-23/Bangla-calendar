package com.example.ui.strings

import com.example.domain.model.AppLanguage
import com.example.domain.model.BanglaCalendarNames
import com.example.domain.model.CalDate
import com.example.domain.model.DigitFormatter
import com.example.domain.model.EventCategory
import com.example.domain.model.HolidayCategory
import com.example.domain.model.ReminderOffset
import com.example.domain.model.ThemeMode

data class AppStrings(
  val navBangla: String,
  val navEnglish: String,
  val navHolidays: String,
  val navEvents: String,
  val navSettings: String,
  val appHeaderBangla: String,
  val appHeaderEnglish: String,
  val todayButton: String,
  val todayLabel: String,
  val selectedDateLabel: String,
  val banglaDateLabel: String,
  val englishDateLabel: String,
  val seasonLabel: String,
  val jumpToMonthYear: String,
  val selectMonth: String,
  val selectYear: String,
  val apply: String,
  val cancel: String,
  val close: String,
  val save: String,
  val delete: String,
  val edit: String,
  val addEvent: String,
  val editEvent: String,
  val newEvent: String,
  val switchToEnglishCal: String,
  val switchToBanglaCal: String,
  val holidaysOnThisDate: String,
  val eventsOnThisDate: String,
  val noEventsOnDate: String,
  val noHolidaysOnDate: String,
  val allFilter: String,
  val nationalCategory: String,
  val religiousCategory: String,
  val festivalCategory: String,
  val officialPublicHoliday: String,
  val culturalObservance: String,
  val confirmedDateBadge: String,
  val moonSightingBadge: String,
  val moonSightingNote: String,
  val holidayDetailsTitle: String,
  val todayEventsTab: String,
  val upcomingEventsTab: String,
  val pastEventsTab: String,
  val noTodayEvents: String,
  val noUpcomingEvents: String,
  val noPastEvents: String,
  val eventTitleLabel: String,
  val eventTitleHint: String,
  val eventTitleError: String,
  val eventDescriptionLabel: String,
  val eventDescriptionHint: String,
  val eventDateLabel: String,
  val eventTimeLabel: String,
  val eventCategoryLabel: String,
  val reminderLabel: String,
  val enableReminder: String,
  val settingsTitle: String,
  val languageSection: String,
  val banglaLanguage: String,
  val englishLanguage: String,
  val appearanceSection: String,
  val lightMode: String,
  val darkMode: String,
  val systemMode: String,
  val notificationsSection: String,
  val enableNotificationsTitle: String,
  val enableNotificationsSubtitle: String,
  val defaultReminderTitle: String,
  val notificationPermissionStatus: String,
  val permissionGranted: String,
  val permissionDenied: String,
  val grantPermission: String,
  val exactAlarmStatus: String,
  val exactAlarmAllowed: String,
  val exactAlarmFallback: String,
  val openAlarmSettings: String,
  val offlineReadyTitle: String,
  val offlineReadySubtitle: String,
  val aboutCalendarTitle: String,
  val aboutCalendarDesc: String,
  val leapYearBadge: String,
  val yearLabel: String,
  val searchHolidaysHint: String,
  val stayOrganizedTagline: String,
  val upcomingEventsHeader: String,
  val addToHomeScreen: String,
  val widgetPreviewTitle: String,
  val widgetNotSupportedHint: String,
  val dynamicIconSectionTitle: String,
  val dynamicIconSectionSubtitle: String,
  val dynamicIconStatusActive: String,
  val dynamicIconStatusFallback: String,
  val dynamicIconRefreshButton: String,
  val dynamicIconRefreshedToast: String,
  val dynamicIconFallbackHint: String,
) {
  fun weekdayShortList(): List<String> =
    if (this === BanglaStrings) BanglaCalendarNames.weekdaysShortBn else BanglaCalendarNames.weekdaysShortEn

  fun englishMonthName(month: Int): String =
    if (this === BanglaStrings) BanglaCalendarNames.englishMonthsBn[month - 1]
    else BanglaCalendarNames.englishMonthsEn[month - 1]

  fun banglaMonthName(month: Int): String =
    if (this === BanglaStrings) BanglaCalendarNames.monthsBn[month - 1]
    else BanglaCalendarNames.monthsEn[month - 1]

  fun formatNumber(value: Int): String =
    if (this === BanglaStrings) DigitFormatter.toBanglaDigits(value) else value.toString()

  fun formatEnglishDate(date: CalDate): String {
    val weekday =
      if (this === BanglaStrings) BanglaCalendarNames.weekdaysBn[date.dayOfWeekIndex]
      else BanglaCalendarNames.weekdaysEn[date.dayOfWeekIndex]
    val month = englishMonthName(date.month)
    return "$weekday, ${formatNumber(date.day)} $month ${formatNumber(date.year)}"
  }

  fun formatEnglishDateShort(date: CalDate): String =
    "${formatNumber(date.day)} ${englishMonthName(date.month)} ${formatNumber(date.year)}"

  fun formatTime(hour: Int, minute: Int): String {
    val isPm = hour >= 12
    val hour12 = when {
      hour == 0 -> 12
      hour > 12 -> hour - 12
      else -> hour
    }
    val minStr = minute.toString().padStart(2, '0')
    return if (this === BanglaStrings) {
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

  fun categoryLabel(category: HolidayCategory): String = when (category) {
    HolidayCategory.NATIONAL -> nationalCategory
    HolidayCategory.RELIGIOUS -> religiousCategory
    HolidayCategory.FESTIVAL -> festivalCategory
  }

  fun eventCategoryLabel(category: EventCategory): String =
    if (this === BanglaStrings) {
      when (category) {
        EventCategory.BIRTHDAY -> "জন্মদিন"
        EventCategory.EXAM -> "পরীক্ষা"
        EventCategory.ASSIGNMENT -> "অ্যাসাইনমেন্ট"
        EventCategory.DEADLINE -> "ডেডলাইন"
        EventCategory.MEETING -> "মিটিং"
        EventCategory.TASK -> "ব্যক্তিগত কাজ"
        EventCategory.OCCASION -> "বিশেষ উপলক্ষ"
        EventCategory.CUSTOM -> "কাস্টম"
      }
    } else {
      when (category) {
        EventCategory.BIRTHDAY -> "Birthday"
        EventCategory.EXAM -> "Exam"
        EventCategory.ASSIGNMENT -> "Assignment"
        EventCategory.DEADLINE -> "Deadline"
        EventCategory.MEETING -> "Meeting"
        EventCategory.TASK -> "Personal Task"
        EventCategory.OCCASION -> "Occasion"
        EventCategory.CUSTOM -> "Custom"
      }
    }

  fun reminderOffsetLabel(offset: ReminderOffset): String =
    if (this === BanglaStrings) {
      when (offset) {
        ReminderOffset.NONE -> "রিমাইন্ডার নেই"
        ReminderOffset.AT_TIME -> "নির্ধারিত সময়ে"
        ReminderOffset.TEN_MINUTES -> "১০ মিনিট আগে"
        ReminderOffset.THIRTY_MINUTES -> "৩০ মিনিট আগে"
        ReminderOffset.ONE_HOUR -> "১ ঘণ্টা আগে"
        ReminderOffset.ONE_DAY -> "১ দিন আগে"
      }
    } else {
      when (offset) {
        ReminderOffset.NONE -> "No reminder"
        ReminderOffset.AT_TIME -> "At event time"
        ReminderOffset.TEN_MINUTES -> "10 minutes before"
        ReminderOffset.THIRTY_MINUTES -> "30 minutes before"
        ReminderOffset.ONE_HOUR -> "1 hour before"
        ReminderOffset.ONE_DAY -> "1 day before"
      }
    }

  fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.LIGHT -> lightMode
    ThemeMode.DARK -> darkMode
    ThemeMode.SYSTEM -> systemMode
  }

  companion object {
    fun forLanguage(language: AppLanguage): AppStrings =
      if (language == AppLanguage.BANGLA) BanglaStrings else EnglishStrings
  }
}

val BanglaStrings = AppStrings(
  navBangla = "বাংলা",
  navEnglish = "ইংরেজি",
  navHolidays = "ছুটি",
  navEvents = "ইভেন্ট",
  navSettings = "সেটিংস",
  appHeaderBangla = "বাংলা ক্যালেন্ডার",
  appHeaderEnglish = "ইংরেজি ক্যালেন্ডার",
  todayButton = "আজ",
  todayLabel = "আজকের তারিখ",
  selectedDateLabel = "নির্বাচিত তারিখ",
  banglaDateLabel = "বাংলা তারিখ",
  englishDateLabel = "ইংরেজি তারিখ",
  seasonLabel = "ঋতু",
  jumpToMonthYear = "মাস ও বছর নির্বাচন",
  selectMonth = "মাস",
  selectYear = "বছর",
  apply = "যাও",
  cancel = "বাতিল",
  close = "বন্ধ করুন",
  save = "সংরক্ষণ করুন",
  delete = "মুছে ফেলুন",
  edit = "সম্পাদনা",
  addEvent = "ইভেন্ট যোগ করুন",
  editEvent = "ইভেন্ট সম্পাদনা",
  newEvent = "নতুন ইভেন্ট",
  switchToEnglishCal = "ইংরেজি ক্যালেন্ডার",
  switchToBanglaCal = "বাংলা ক্যালেন্ডার",
  holidaysOnThisDate = "এই দিনের ছুটি ও উৎসব",
  eventsOnThisDate = "এই দিনের ইভেন্ট",
  noEventsOnDate = "এই তারিখে কোনো ব্যক্তিগত ইভেন্ট নেই",
  noHolidaysOnDate = "এই তারিখে কোনো ছুটি বা উৎসব নেই",
  allFilter = "সবগুলো",
  nationalCategory = "জাতীয়",
  religiousCategory = "ধর্মীয়",
  festivalCategory = "উৎসব",
  officialPublicHoliday = "সরকারি ছুটি",
  culturalObservance = "সাংস্কৃতিক / বিশেষ দিবস",
  confirmedDateBadge = "নিশ্চিত তারিখ",
  moonSightingBadge = "চাঁদ দেখার উপর নির্ভরশীল • আনুমানিক",
  moonSightingNote = "ইসলামিক ছুটিগুলো চাঁদ দেখার উপর নির্ভরশীল। চূড়ান্ত সরকারি ঘোষণা অনুযায়ী তারিখ পরিবর্তিত হতে পারে।",
  holidayDetailsTitle = "ছুটি ও উৎসবের বিবরণ",
  todayEventsTab = "আজকের",
  upcomingEventsTab = "আসন্ন",
  pastEventsTab = "অতীত",
  noTodayEvents = "আজ কোনো ব্যক্তিগত ইভেন্ট নির্ধারিত নেই",
  noUpcomingEvents = "আসন্ন কোনো ইভেন্ট নেই। নিচের + বোতামে ট্যাপ করে যোগ করুন।",
  noPastEvents = "কোনো অতীত ইভেন্ট নেই",
  eventTitleLabel = "ইভেন্টের শিরোনাম",
  eventTitleHint = "যেমন: সেমিস্টার পরীক্ষা, জন্মদিন, মিটিং",
  eventTitleError = "অনুগ্রহ করে ইভেন্টের শিরোনাম লিখুন",
  eventDescriptionLabel = "বিবরণ (ঐচ্ছিক)",
  eventDescriptionHint = "নোট, স্থান বা গুরুত্বপূর্ণ তথ্য লিখুন",
  eventDateLabel = "তারিখ",
  eventTimeLabel = "সময়",
  eventCategoryLabel = "ইভেন্টের ধরন",
  reminderLabel = "রিমাইন্ডার",
  enableReminder = "নোটিফিকেশন রিমাইন্ডার চালু রাখুন",
  settingsTitle = "সেটিংস ও পছন্দ",
  languageSection = "অ্যাপের ভাষা",
  banglaLanguage = "বাংলা (ডিফল্ট)",
  englishLanguage = "English",
  appearanceSection = "থিম ও ভিজ্যুয়াল",
  lightMode = "লাইট গ্লাস",
  darkMode = "ডার্ক গ্লাস",
  systemMode = "সিস্টেম",
  notificationsSection = "নোটিফিকেশন ও রিমাইন্ডার",
  enableNotificationsTitle = "ইভেন্ট রিমাইন্ডার",
  enableNotificationsSubtitle = "ইন্টারনেট ছাড়াই স্থানীয় নোটিফিকেশন পান",
  defaultReminderTitle = "ডিফল্ট রিমাইন্ডার সময়",
  notificationPermissionStatus = "নোটিফিকেশন অনুমতি",
  permissionGranted = "অনুমোদিত",
  permissionDenied = "অনুমতি প্রয়োজন",
  grantPermission = "অনুমতি দিন",
  exactAlarmStatus = "সঠিক সময় অ্যালার্ম",
  exactAlarmAllowed = "সক্রিয়",
  exactAlarmFallback = "সাধারণ মোড",
  openAlarmSettings = "অ্যালার্ম সেটিংস",
  offlineReadyTitle = "সম্পূর্ণ অফলাইন সমর্থিত",
  offlineReadySubtitle = "বাংলা ও ইংরেজি ক্যালেন্ডার, ছুটির তালিকা এবং আপনার সব ব্যক্তিগত ইভেন্ট ইন্টারনেট ছাড়াই ডিভাইসে সংরক্ষিত থাকে।",
  aboutCalendarTitle = "বাংলাদেশ বাংলা একাডেমি পঞ্জিকা",
  aboutCalendarDesc = "বাংলাদেশ সরকারের সংশোধিত বাংলা ক্যালেন্ডার (বৈশাখ-আশ্বিন ৩১ দিন, কার্তিক-মাঘ ৩০ দিন, ফাল্গুন ২৯/৩০ দিন ও চৈত্র ৩০ দিন) অনুসরণ করা হয়েছে।",
  leapYearBadge = "অধিবর্ষ",
  yearLabel = "সাল",
  searchHolidaysHint = "ছুটি বা উৎসব খুঁজুন...",
  stayOrganizedTagline = "সুসংগঠিত থাকুন!",
  upcomingEventsHeader = "আসন্ন ইভেন্টসমূহ",
  addToHomeScreen = "হোম স্ক্রিনে যোগ করুন",
  widgetPreviewTitle = "হোম স্ক্রিন উইজেট",
  widgetNotSupportedHint = "আপনার ফোনের হোম স্ক্রিনে চেপে ধরে উইজেট যোগ করুন",
  dynamicIconSectionTitle = "ডায়নামিক অ্যাপ আইকন",
  dynamicIconSectionSubtitle = "অ্যাপ না খুলেই প্রতিদিন আজকের বার ও তারিখ দেখায়",
  dynamicIconStatusActive = "সক্রিয় • দিনপঞ্জি ডায়নামিক",
  dynamicIconStatusFallback = "ফলব্যাক মোড • স্ট্যাটিক আইকন",
  dynamicIconRefreshButton = "আইকন রিফ্রেশ",
  dynamicIconRefreshedToast = "লঞ্চার আইকন ক্যাশ রিফ্রেশ করা হয়েছে",
  dynamicIconFallbackHint = "আপনার লঞ্চার ডায়নামিক আইকন সমর্থন না করলে স্ট্যাটিক ফলব্যাক ব্যবহার করুন",
)

val EnglishStrings = AppStrings(
  navBangla = "Bangla",
  navEnglish = "English",
  navHolidays = "Holidays",
  navEvents = "Events",
  navSettings = "Settings",
  appHeaderBangla = "Bangla Calendar",
  appHeaderEnglish = "English Calendar",
  todayButton = "Today",
  todayLabel = "Today",
  selectedDateLabel = "Selected Date",
  banglaDateLabel = "Bangla Date",
  englishDateLabel = "English Date",
  seasonLabel = "Season",
  jumpToMonthYear = "Jump to Month & Year",
  selectMonth = "Month",
  selectYear = "Year",
  apply = "Go",
  cancel = "Cancel",
  close = "Close",
  save = "Save Event",
  delete = "Delete",
  edit = "Edit",
  addEvent = "Add Event",
  editEvent = "Edit Event",
  newEvent = "New Event",
  switchToEnglishCal = "English View",
  switchToBanglaCal = "Bangla View",
  holidaysOnThisDate = "Holidays & Observances",
  eventsOnThisDate = "Events on This Date",
  noEventsOnDate = "No personal events scheduled for this date",
  noHolidaysOnDate = "No holidays or festivals on this date",
  allFilter = "All",
  nationalCategory = "National",
  religiousCategory = "Religious",
  festivalCategory = "Festivals",
  officialPublicHoliday = "Govt. Public Holiday",
  culturalObservance = "Cultural / Observance",
  confirmedDateBadge = "Confirmed",
  moonSightingBadge = "Estimated • Subject to Moon Sighting",
  moonSightingNote = "Islamic dates depend on moon sighting in Bangladesh and may shift by 1 day upon official announcement.",
  holidayDetailsTitle = "Holiday Details",
  todayEventsTab = "Today",
  upcomingEventsTab = "Upcoming",
  pastEventsTab = "Past",
  noTodayEvents = "No personal events scheduled for today",
  noUpcomingEvents = "No upcoming events yet. Tap + below to schedule one.",
  noPastEvents = "No past events recorded",
  eventTitleLabel = "Event Title",
  eventTitleHint = "e.g., Semester Exam, Birthday, Team Meeting",
  eventTitleError = "Please enter an event title",
  eventDescriptionLabel = "Description (Optional)",
  eventDescriptionHint = "Add notes, location, or details",
  eventDateLabel = "Date",
  eventTimeLabel = "Time",
  eventCategoryLabel = "Event Type",
  reminderLabel = "Reminder",
  enableReminder = "Enable notification reminder",
  settingsTitle = "Settings & Preferences",
  languageSection = "App Language",
  banglaLanguage = "বাংলা (Default)",
  englishLanguage = "English",
  appearanceSection = "Appearance",
  lightMode = "Light Glass",
  darkMode = "Dark Glass",
  systemMode = "System",
  notificationsSection = "Notifications & Reminders",
  enableNotificationsTitle = "Event Reminders",
  enableNotificationsSubtitle = "Receive offline local notifications before events",
  defaultReminderTitle = "Default Reminder Lead Time",
  notificationPermissionStatus = "Notification Permission",
  permissionGranted = "Allowed",
  permissionDenied = "Permission Needed",
  grantPermission = "Allow",
  exactAlarmStatus = "Exact Alarm Timing",
  exactAlarmAllowed = "Active",
  exactAlarmFallback = "Standard",
  openAlarmSettings = "Alarm Settings",
  offlineReadyTitle = "100% Offline Ready",
  offlineReadySubtitle = "Bangla & English calendars, holiday tables, and your saved personal events work offline on your device.",
  aboutCalendarTitle = "Official Bangladesh Calendar Rules",
  aboutCalendarDesc = "Uses Bangladesh's official Bangla Academy revised calendar (Pohela Boishakh on April 14, 31 days for Boishakh–Ashwin, 30 days for Kartik–Magh & Chaitra, and 29/30 days for Falgun).",
  leapYearBadge = "Leap Year",
  yearLabel = "Year",
  searchHolidaysHint = "Search holidays or festivals...",
  stayOrganizedTagline = "Stay organized!",
  upcomingEventsHeader = "Upcoming Events",
  addToHomeScreen = "Add to Home Screen",
  widgetPreviewTitle = "Home Screen Widget",
  widgetNotSupportedHint = "Long-press your home screen and choose Widgets to add",
  dynamicIconSectionTitle = "Dynamic App Icon",
  dynamicIconSectionSubtitle = "Updates daily with weekday & date without opening app",
  dynamicIconStatusActive = "Active • Dinponji Dynamic",
  dynamicIconStatusFallback = "Fallback Mode • Static Icon",
  dynamicIconRefreshButton = "Refresh Icon",
  dynamicIconRefreshedToast = "Launcher icon cache refreshed",
  dynamicIconFallbackHint = "If your launcher does not support dynamic updates, switch off for static fallback",
)
