package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.EventEntity
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.CalDate
import com.example.domain.model.Holiday
import com.example.ui.components.AppHeaderIconBadge
import com.example.ui.components.CalendarDayCell
import com.example.ui.components.MonthYearPickerDialog
import com.example.ui.components.SelectedDateDetailsSection
import com.example.ui.components.WeekdayHeaderRow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.GlassPill
import com.example.ui.theme.LocalGlassPalette

@Composable
fun EnglishCalendarScreen(
  today: CalDate,
  selectedDate: CalDate,
  englishYearMonth: Pair<Int, Int>,
  allEvents: List<EventEntity>,
  strings: AppStrings,
  getHolidaysForEnglishMonth: (Int, Int) -> Map<CalDate, List<Holiday>>,
  getHolidaysForDate: (CalDate) -> List<Holiday>,
  onSelectDate: (CalDate) -> Unit,
  onJumpToToday: () -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToMonthYear: (Int, Int) -> Unit,
  onSwitchToBanglaCalendar: () -> Unit,
  onHolidayClick: (Holiday) -> Unit,
  onAddEventForDate: (CalDate) -> Unit,
  onEditEvent: (EventEntity) -> Unit,
  onDeleteEvent: (EventEntity) -> Unit,
  bottomContentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val (displayYear, displayMonth) = englishYearMonth

  val monthCells = remember(displayYear, displayMonth) {
    BanglaCalendarConverter.buildGregorianMonthGrid(displayYear, displayMonth)
  }
  val holidaysMap = remember(displayYear, displayMonth) {
    getHolidaysForEnglishMonth(displayYear, displayMonth)
  }
  val eventsByDate = remember(allEvents) { allEvents.groupBy { it.dateIso } }

  val selectedDateHolidays = remember(selectedDate) { getHolidaysForDate(selectedDate) }
  val selectedDateEvents = remember(selectedDate, eventsByDate) {
    eventsByDate[selectedDate.toIsoString()].orEmpty()
  }

  var showMonthYearPicker by remember { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 12.dp,
        bottom = bottomContentPadding.calculateBottomPadding() + 16.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Header matching Image 1 Panel 2
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            AppHeaderIconBadge(size = 42.dp)
            Text(
              text = strings.appHeaderEnglish,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GlassPill(
              onClick = onJumpToToday,
              selected = selectedDate == today,
              modifier = Modifier.testTag("english_today_button"),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
              Text(
                text = strings.todayButton,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = glass.accentPrimary,
              )
            }

            GlassIconButton(
              onClick = { showMonthYearPicker = true },
              modifier = Modifier.testTag("english_tune_picker_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = strings.jumpToMonthYear,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      // Standalone Month Navigation Pill Bar matching Image 1 Panel 2
      item {
        GlassCard(
          elevated = true,
          shape = RoundedCornerShape(28.dp),
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            androidx.compose.material3.IconButton(
              onClick = onPreviousMonth,
              modifier = Modifier.testTag("english_prev_month_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous Month",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }

            GlassPill(
              onClick = { showMonthYearPicker = true },
              modifier = Modifier.testTag("english_month_year_picker_button"),
              contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            ) {
              Text(
                text = "${strings.englishMonthName(displayMonth)} ${strings.formatNumber(displayYear)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            androidx.compose.material3.IconButton(
              onClick = onNextMonth,
              modifier = Modifier.testTag("english_next_month_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Next Month",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Gregorian Monthly Grid Card
      item {
        GlassCard(
          elevated = false,
          shape = RoundedCornerShape(26.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WeekdayHeaderRow(
              strings = strings,
              highlightSunday = true,
            )

            AnimatedContent(
              targetState = monthCells,
              transitionSpec = { fadeIn() togetherWith fadeOut() },
              label = "english_grid_anim",
            ) { cells ->
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                cells.chunked(7).forEach { week ->
                  Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { cell ->
                      val greg = cell?.gregorianDate
                      val cellHolidays = greg?.let { holidaysMap[it].orEmpty() }.orEmpty()
                      val cellEvents = greg?.let { eventsByDate[it.toIsoString()].orEmpty().size } ?: 0
                      CalendarDayCell(
                        banglaDate = cell,
                        isBanglaPrimary = false,
                        isToday = greg == today,
                        isSelected = greg == selectedDate,
                        holidays = cellHolidays,
                        eventCount = cellEvents,
                        strings = strings,
                        onClick = onSelectDate,
                        modifier = Modifier.weight(1f),
                      )
                    }
                  }
                }
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val firstBangla = monthCells.firstOrNull { it != null }
              val lastBangla = monthCells.lastOrNull { it != null }
              if (firstBangla != null && lastBangla != null) {
                val spanText = if (firstBangla.month == lastBangla.month) {
                  "${strings.banglaMonthName(firstBangla.month)} ${strings.formatNumber(firstBangla.year)}"
                } else {
                  "${strings.banglaMonthName(firstBangla.month)} – ${strings.banglaMonthName(lastBangla.month)} ${strings.formatNumber(lastBangla.year)}"
                }
                Text(
                  text = spanText,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              GlassPill(
                onClick = onSwitchToBanglaCalendar,
                modifier = Modifier.testTag("switch_to_bangla_button"),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SwapHoriz,
                  contentDescription = strings.switchToBanglaCal,
                  tint = glass.accentPrimary,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = strings.switchToBanglaCal,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = glass.accentPrimary,
                )
              }
            }
          }
        }
      }

      // Synchronized Selected Date Details (matching Image 1 Panel 2 bottom glass card)
      item {
        SelectedDateDetailsSection(
          selectedDate = selectedDate,
          holidays = selectedDateHolidays,
          events = selectedDateEvents,
          strings = strings,
          onHolidayClick = onHolidayClick,
          onAddEventClick = { onAddEventForDate(selectedDate) },
          onEditEventClick = onEditEvent,
          onDeleteEventClick = onDeleteEvent,
        )
      }
    }
  }

  if (showMonthYearPicker) {
    MonthYearPickerDialog(
      initialYear = displayYear,
      initialMonth = displayMonth,
      isBanglaCalendar = false,
      strings = strings,
      onDismiss = { showMonthYearPicker = false },
      onConfirm = { year, month ->
        onJumpToMonthYear(year, month)
        showMonthYearPicker = false
      },
    )
  }
}
