package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.entity.EventEntity
import com.example.domain.model.CalDate
import com.example.domain.model.Holiday
import com.example.domain.model.HolidayCategory
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.notifications.NotificationHelper
import com.example.ui.components.AddEditEventDialog
import com.example.ui.components.CurvedNavItem
import com.example.ui.components.CurvedNotchedGlassNavBar
import com.example.ui.components.HolidayDetailDialog
import com.example.ui.screens.BanglaCalendarScreen
import com.example.ui.screens.EnglishCalendarScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.HolidaysScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BanglaCalendarTheme
import com.example.ui.theme.GlassAtmosphereBackground
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.MainViewModel
import com.example.widget.BanglaCalendarWidgetProvider

const val ROUTE_BANGLA_CALENDAR = "bangla_calendar"
const val ROUTE_ENGLISH_CALENDAR = "english_calendar"
const val ROUTE_HOLIDAYS = "holidays"
const val ROUTE_EVENTS = "events"
const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    NotificationHelper.createNotificationChannel(this)
    BanglaCalendarWidgetProvider.updateAllWidgets(this)

    val openEventsInitially = intent?.getBooleanExtra(NotificationHelper.EXTRA_OPEN_EVENTS, false) == true

    setContent {
      val preferences by viewModel.preferences.collectAsStateWithLifecycle()
      val strings = remember(preferences.language) { AppStrings.forLanguage(preferences.language) }

      BanglaCalendarTheme(
        themeMode = preferences.themeMode,
        language = preferences.language,
      ) {
        MainAppShell(
          viewModel = viewModel,
          strings = strings,
          openEventsInitially = openEventsInitially,
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
  }
}

@Composable
fun MainAppShell(
  viewModel: MainViewModel,
  strings: AppStrings,
  openEventsInitially: Boolean = false,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val navController = rememberNavController()

  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val today by viewModel.today.collectAsStateWithLifecycle()
  val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
  val banglaYearMonth by viewModel.banglaYearMonth.collectAsStateWithLifecycle()
  val englishYearMonth by viewModel.englishYearMonth.collectAsStateWithLifecycle()
  val holidayYear by viewModel.holidayYear.collectAsStateWithLifecycle()
  val holidayCategoryFilter by viewModel.holidayCategoryFilter.collectAsStateWithLifecycle()
  val holidaySearchQuery by viewModel.holidaySearchQuery.collectAsStateWithLifecycle()
  val allEvents by viewModel.allEvents.collectAsStateWithLifecycle()
  val dynamicIconStatus by viewModel.dynamicIconStatus.collectAsStateWithLifecycle()

  var activeHolidayDialog by remember { mutableStateOf<Holiday?>(null) }
  var showEventEditor by remember { mutableStateOf(false) }
  var editingEvent by remember { mutableStateOf<EventEntity?>(null) }
  var eventDraftDate by remember { mutableStateOf(selectedDate) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
    onResult = { },
  )

  val requestNotificationPermissionIfNeeded: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !NotificationHelper.hasNotificationPermission(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  LaunchedEffect(Unit) {
    kotlinx.coroutines.delay(650L)
    viewModel.syncDynamicIcon(forceRefresh = false)
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshToday()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(openEventsInitially) {
    if (openEventsInitially) {
      navController.navigate(ROUTE_EVENTS) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  val navItems = remember(strings) {
    listOf(
      CurvedNavItem(
        route = ROUTE_BANGLA_CALENDAR,
        label = strings.navBangla,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_bangla",
      ),
      CurvedNavItem(
        route = ROUTE_ENGLISH_CALENDAR,
        label = strings.navEnglish,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_english",
      ),
      CurvedNavItem(
        route = ROUTE_HOLIDAYS,
        label = strings.navHolidays,
        selectedIcon = Icons.Rounded.Star,
        unselectedIcon = Icons.Outlined.StarOutline,
        testTag = "nav_holidays",
      ),
      CurvedNavItem(
        route = ROUTE_EVENTS,
        label = strings.navEvents,
        selectedIcon = Icons.Rounded.EventNote,
        unselectedIcon = Icons.Outlined.EventNote,
        testTag = "nav_events",
      ),
      CurvedNavItem(
        route = ROUTE_SETTINGS,
        label = strings.navSettings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
      ),
    )
  }

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_BANGLA_CALENDAR

  val navigateToRoute: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val isCurrentlyDark = LocalGlassPalette.current.isDark
  val toggleLightDarkMode: () -> Unit = {
    viewModel.setThemeMode(if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
  }

  GlassAtmosphereBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 700.dp

      if (useNavigationRail) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        ) {
          GlassSideNavRail(
            items = navItems,
            currentRoute = currentRoute,
            onNavigate = navigateToRoute,
          )
          Box(modifier = Modifier.weight(1f)) {
            CalendarNavHost(
              navController = navController,
              viewModel = viewModel,
              strings = strings,
              today = today,
              selectedDate = selectedDate,
              banglaYearMonth = banglaYearMonth,
              englishYearMonth = englishYearMonth,
              holidayYear = holidayYear,
              holidayCategoryFilter = holidayCategoryFilter,
              holidaySearchQuery = holidaySearchQuery,
              allEvents = allEvents,
              preferences = preferences,
              dynamicIconStatus = dynamicIconStatus,
              bottomContentPadding = PaddingValues(bottom = 12.dp),
              onSwitchRoute = navigateToRoute,
              onToggleDarkMode = toggleLightDarkMode,
              onHolidayClick = { activeHolidayDialog = it },
              onOpenAddEvent = { date ->
                editingEvent = null
                eventDraftDate = date
                showEventEditor = true
              },
              onOpenEditEvent = { event ->
                editingEvent = event
                eventDraftDate = event.date
                showEventEditor = true
              },
              onRequestNotificationPermission = requestNotificationPermissionIfNeeded,
              onToggleDynamicIcon = viewModel::setDynamicIconEnabled,
              onRefreshDynamicIcon = { viewModel.syncDynamicIcon(forceRefresh = true) },
            )
          }
        }
      } else {
        Scaffold(
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          bottomBar = {
            CurvedNotchedGlassNavBar(
              items = navItems,
              currentRoute = currentRoute,
              onNavigate = navigateToRoute,
            )
          },
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .statusBarsPadding()
          ) {
            CalendarNavHost(
              navController = navController,
              viewModel = viewModel,
              strings = strings,
              today = today,
              selectedDate = selectedDate,
              banglaYearMonth = banglaYearMonth,
              englishYearMonth = englishYearMonth,
              holidayYear = holidayYear,
              holidayCategoryFilter = holidayCategoryFilter,
              holidaySearchQuery = holidaySearchQuery,
              allEvents = allEvents,
              preferences = preferences,
              dynamicIconStatus = dynamicIconStatus,
              bottomContentPadding = innerPadding,
              onSwitchRoute = navigateToRoute,
              onToggleDarkMode = toggleLightDarkMode,
              onHolidayClick = { activeHolidayDialog = it },
              onOpenAddEvent = { date ->
                editingEvent = null
                eventDraftDate = date
                showEventEditor = true
              },
              onOpenEditEvent = { event ->
                editingEvent = event
                eventDraftDate = event.date
                showEventEditor = true
              },
              onRequestNotificationPermission = requestNotificationPermissionIfNeeded,
              onToggleDynamicIcon = viewModel::setDynamicIconEnabled,
              onRefreshDynamicIcon = { viewModel.syncDynamicIcon(forceRefresh = true) },
            )
          }
        }
      }
    }
  }

  activeHolidayDialog?.let { holiday ->
    HolidayDetailDialog(
      holiday = holiday,
      strings = strings,
      onDismiss = { activeHolidayDialog = null },
      onJumpToDate = {
        viewModel.selectDate(holiday.date)
        navigateToRoute(ROUTE_BANGLA_CALENDAR)
      },
    )
  }

  if (showEventEditor) {
    AddEditEventDialog(
      initialEvent = editingEvent,
      initialDate = eventDraftDate,
      defaultReminderMinutes = preferences.defaultReminderMinutes,
      strings = strings,
      onDismiss = { showEventEditor = false },
      onRequestNotificationPermission = requestNotificationPermissionIfNeeded,
      onSave = { existingId, title, desc, date, hour, minute, category, reminderMin, reminderEnabled ->
        viewModel.saveEvent(
          existingId = existingId,
          title = title,
          description = desc,
          date = date,
          hour = hour,
          minute = minute,
          category = category,
          reminderMinutesBefore = reminderMin,
          reminderEnabled = reminderEnabled,
        )
        showEventEditor = false
      },
    )
  }
}

@Composable
private fun CalendarNavHost(
  navController: androidx.navigation.NavHostController,
  viewModel: MainViewModel,
  strings: AppStrings,
  today: CalDate,
  selectedDate: CalDate,
  banglaYearMonth: Pair<Int, Int>,
  englishYearMonth: Pair<Int, Int>,
  holidayYear: Int,
  holidayCategoryFilter: HolidayCategory?,
  holidaySearchQuery: String,
  allEvents: List<EventEntity>,
  preferences: UserPreferences,
  dynamicIconStatus: com.example.icon.DynamicIconStatus,
  bottomContentPadding: PaddingValues,
  onSwitchRoute: (String) -> Unit,
  onToggleDarkMode: () -> Unit,
  onHolidayClick: (Holiday) -> Unit,
  onOpenAddEvent: (CalDate) -> Unit,
  onOpenEditEvent: (EventEntity) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onToggleDynamicIcon: (Boolean) -> Unit,
  onRefreshDynamicIcon: () -> Unit,
) {
  NavHost(
    navController = navController,
    startDestination = ROUTE_BANGLA_CALENDAR,
  ) {
    composable(ROUTE_BANGLA_CALENDAR) {
      BanglaCalendarScreen(
        today = today,
        selectedDate = selectedDate,
        banglaYearMonth = banglaYearMonth,
        allEvents = allEvents,
        strings = strings,
        getHolidaysForGrid = viewModel::getHolidaysForBanglaGrid,
        getHolidaysForDate = viewModel::getHolidaysForDate,
        onSelectDate = viewModel::selectDate,
        onJumpToToday = viewModel::jumpToToday,
        onPreviousMonth = viewModel::previousBanglaMonth,
        onNextMonth = viewModel::nextBanglaMonth,
        onJumpToMonthYear = viewModel::setBanglaYearMonth,
        onSwitchToEnglishCalendar = { onSwitchRoute(ROUTE_ENGLISH_CALENDAR) },
        onToggleDarkMode = onToggleDarkMode,
        onHolidayClick = onHolidayClick,
        onAddEventForDate = onOpenAddEvent,
        onEditEvent = onOpenEditEvent,
        onDeleteEvent = viewModel::deleteEvent,
        bottomContentPadding = bottomContentPadding,
      )
    }

    composable(ROUTE_ENGLISH_CALENDAR) {
      EnglishCalendarScreen(
        today = today,
        selectedDate = selectedDate,
        englishYearMonth = englishYearMonth,
        allEvents = allEvents,
        strings = strings,
        getHolidaysForEnglishMonth = viewModel::getHolidaysForEnglishMonth,
        getHolidaysForDate = viewModel::getHolidaysForDate,
        onSelectDate = viewModel::selectDate,
        onJumpToToday = viewModel::jumpToToday,
        onPreviousMonth = viewModel::previousEnglishMonth,
        onNextMonth = viewModel::nextEnglishMonth,
        onJumpToMonthYear = viewModel::setEnglishYearMonth,
        onSwitchToBanglaCalendar = { onSwitchRoute(ROUTE_BANGLA_CALENDAR) },
        onHolidayClick = onHolidayClick,
        onAddEventForDate = onOpenAddEvent,
        onEditEvent = onOpenEditEvent,
        onDeleteEvent = viewModel::deleteEvent,
        bottomContentPadding = bottomContentPadding,
      )
    }

    composable(ROUTE_HOLIDAYS) {
      HolidaysScreen(
        holidayYear = holidayYear,
        selectedCategory = holidayCategoryFilter,
        searchQuery = holidaySearchQuery,
        strings = strings,
        onBackClick = { onSwitchRoute(ROUTE_BANGLA_CALENDAR) },
        onYearChange = viewModel::setHolidayYear,
        onCategoryChange = viewModel::setHolidayCategoryFilter,
        onSearchChange = viewModel::setHolidaySearchQuery,
        onHolidayClick = onHolidayClick,
        bottomContentPadding = bottomContentPadding,
      )
    }

    composable(ROUTE_EVENTS) {
      EventsScreen(
        today = today,
        allEvents = allEvents,
        strings = strings,
        onAddEventClick = { onOpenAddEvent(selectedDate) },
        onEditEventClick = onOpenEditEvent,
        onDeleteEventClick = viewModel::deleteEvent,
        bottomContentPadding = bottomContentPadding,
      )
    }

    composable(ROUTE_SETTINGS) {
      SettingsScreen(
        preferences = preferences,
        dynamicIconStatus = dynamicIconStatus,
        strings = strings,
        onBackClick = { onSwitchRoute(ROUTE_BANGLA_CALENDAR) },
        onLanguageChange = viewModel::setLanguage,
        onThemeModeChange = viewModel::setThemeMode,
        onNotificationsEnabledChange = viewModel::setNotificationsEnabled,
        onDefaultReminderMinutesChange = viewModel::setDefaultReminderMinutes,
        onRequestNotificationPermission = onRequestNotificationPermission,
        onToggleDynamicIcon = onToggleDynamicIcon,
        onRefreshDynamicIcon = onRefreshDynamicIcon,
        bottomContentPadding = bottomContentPadding,
      )
    }
  }
}

@Composable
private fun GlassSideNavRail(
  items: List<CurvedNavItem>,
  currentRoute: String,
  onNavigate: (String) -> Unit,
) {
  val glass = LocalGlassPalette.current
  Surface(
    shape = RoundedCornerShape(28.dp),
    color = glass.glassSurfaceStrong,
    border = BorderStroke(1.dp, glass.glassBorderTop),
    shadowElevation = 8.dp,
    modifier = Modifier
      .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
      .fillMaxHeight(),
  ) {
    NavigationRail(
      containerColor = Color.Transparent,
      modifier = Modifier.width(84.dp),
    ) {
      Spacer(modifier = Modifier.height(12.dp))
      items.forEach { item ->
        val selected = currentRoute == item.route
        NavigationRailItem(
          selected = selected,
          onClick = { onNavigate(item.route) },
          icon = {
            Icon(
              imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
              contentDescription = item.label,
            )
          },
          label = {
            Text(
              text = item.label,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          colors = NavigationRailItemDefaults.colors(
            selectedIconColor = glass.accentPrimary,
            selectedTextColor = glass.accentPrimary,
            indicatorColor = glass.accentSoft,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
          modifier = Modifier.testTag(item.testTag),
        )
      }
    }
  }
}
