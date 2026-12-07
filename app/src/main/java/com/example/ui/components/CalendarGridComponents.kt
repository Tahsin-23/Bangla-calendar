package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.EventEntity
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.BanglaDate
import com.example.domain.model.CalDate
import com.example.domain.model.DigitFormatter
import com.example.domain.model.EventCategory
import com.example.domain.model.Holiday
import com.example.domain.model.HolidayCategory
import com.example.domain.model.HolidayDateStatus
import com.example.ui.strings.AppStrings
import com.example.ui.strings.BanglaStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassPill
import com.example.ui.theme.LocalGlassPalette

@Composable
fun WeekdayHeaderRow(
  strings: AppStrings,
  highlightSunday: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val weekdays = strings.weekdayShortList()

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    weekdays.forEachIndexed { index, label ->
      val color = when {
        highlightSunday && index == 0 -> glass.accentPrimary
        index == 5 || index == 6 -> glass.weekendAccent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
      }
      Text(
        text = label,
        modifier = Modifier
          .weight(1f)
          .padding(vertical = 6.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = color,
      )
    }
  }
}

@Composable
fun CalendarDayCell(
  banglaDate: BanglaDate?,
  isBanglaPrimary: Boolean,
  isToday: Boolean,
  isSelected: Boolean,
  holidays: List<Holiday>,
  eventCount: Int,
  strings: AppStrings,
  onClick: (CalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (banglaDate == null) {
    Box(
      modifier = modifier
        .height(48.dp)
        .padding(2.dp)
    )
    return
  }

  val glass = LocalGlassPalette.current
  val greg = banglaDate.gregorianDate
  val isWeekend = banglaDate.dayOfWeekIndex == 5 || banglaDate.dayOfWeekIndex == 6
  val isSunday = banglaDate.dayOfWeekIndex == 0
  val hasPublicHoliday = holidays.any { it.isPublicHoliday }

  val primaryText = if (isBanglaPrimary) {
    DigitFormatter.toBanglaDigits(banglaDate.day)
  } else {
    greg.day.toString()
  }

  val circleBgColor by animateColorAsState(
    targetValue = when {
      isSelected -> glass.accentPrimary
      isToday -> glass.accentPrimary.copy(alpha = if (glass.isDark) 0.34f else 0.18f)
      else -> Color.Transparent
    },
    animationSpec = spring(),
    label = "cell_circle_bg",
  )

  val textColor = when {
    isSelected -> Color.White
    isToday -> glass.accentPrimary
    hasPublicHoliday -> glass.festivalAccent
    !isBanglaPrimary && isSunday -> glass.accentPrimary
    isWeekend -> glass.weekendAccent
    else -> MaterialTheme.colorScheme.onSurface
  }

  Box(
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable { onClick(greg) }
      .testTag("day_cell_${greg.toIsoString()}"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .then(
            if (isSelected) {
              Modifier.shadow(4.dp, CircleShape, ambientColor = glass.accentPrimary)
            } else {
              Modifier
            }
          )
          .clip(CircleShape)
          .background(circleBgColor)
          .then(
            if (isToday && !isSelected) {
              Modifier.border(1.5.dp, glass.accentPrimary, CircleShape)
            } else {
              Modifier
            }
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = primaryText,
          style = MaterialTheme.typography.titleMedium.copy(
            fontSize = if (isBanglaPrimary) 16.sp else 15.sp,
            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
          ),
          color = textColor,
        )
      }

      if (holidays.isNotEmpty() || eventCount > 0) {
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(3.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          holidays.take(2).forEach { holiday ->
            Box(
              modifier = Modifier
                .size(4.5.dp)
                .clip(CircleShape)
                .background(categoryAccentColor(holiday.category))
            )
          }
          if (eventCount > 0) {
            Box(
              modifier = Modifier
                .size(4.5.dp)
                .clip(CircleShape)
                .background(glass.accentPrimary)
            )
          }
        }
      }
    }
  }
}

@Composable
fun categoryAccentColor(category: HolidayCategory): Color {
  val glass = LocalGlassPalette.current
  return when (category) {
    HolidayCategory.NATIONAL -> glass.nationalAccent
    HolidayCategory.RELIGIOUS -> glass.religiousAccent
    HolidayCategory.FESTIVAL -> glass.festivalAccent
  }
}

@Composable
fun categoryContainerColor(category: HolidayCategory): Color {
  val glass = LocalGlassPalette.current
  return when (category) {
    HolidayCategory.NATIONAL -> glass.nationalContainer
    HolidayCategory.RELIGIOUS -> glass.religiousContainer
    HolidayCategory.FESTIVAL -> glass.festivalContainer
  }
}

@Composable
fun eventCategoryAccentColor(category: EventCategory): Color {
  val glass = LocalGlassPalette.current
  return when (category) {
    EventCategory.BIRTHDAY -> glass.festivalAccent
    EventCategory.EXAM -> glass.warningAccent
    EventCategory.ASSIGNMENT -> glass.nationalAccent
    EventCategory.DEADLINE -> glass.warningAccent
    EventCategory.MEETING -> glass.religiousAccent
    EventCategory.TASK -> glass.nationalAccent
    EventCategory.OCCASION -> glass.festivalAccent
    EventCategory.CUSTOM -> glass.accentPrimary
  }
}

@Composable
fun SelectedDateDetailsSection(
  selectedDate: CalDate,
  holidays: List<Holiday>,
  events: List<EventEntity>,
  strings: AppStrings,
  onHolidayClick: (Holiday) -> Unit,
  onAddEventClick: () -> Unit,
  onEditEventClick: (EventEntity) -> Unit,
  onDeleteEventClick: (EventEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val bangla = BanglaCalendarConverter.toBanglaDate(selectedDate)
  val isBn = strings === BanglaStrings

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Synchronized Compact Glass Date Summary Card (matching Image 1 panel 2 bottom card)
    GlassCard(
      elevated = true,
      shape = RoundedCornerShape(22.dp),
      contentPadding = PaddingValues(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(glass.accentSoft),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              tint = glass.accentPrimary,
              modifier = Modifier.size(22.dp),
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Text(
              text = if (isBn) bangla.formattedDateBn() else strings.formatEnglishDateShort(selectedDate),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (isBn) {
                "${strings.formatEnglishDate(selectedDate)} • ${bangla.seasonBn}"
              } else {
                "${bangla.weekdayEn} • ${bangla.formattedDateEn()}"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        GlassPill(
          onClick = onAddEventClick,
          selected = true,
          modifier = Modifier.testTag("selected_date_add_event_button"),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = strings.addEvent,
            tint = glass.accentPrimary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = strings.addEvent,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = glass.accentPrimary,
          )
        }
      }
    }

    // Holidays on selected date
    if (holidays.isNotEmpty()) {
      Text(
        text = strings.holidaysOnThisDate,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
      holidays.forEach { holiday ->
        val accent = categoryAccentColor(holiday.category)
        GlassCard(
          onClick = { onHolidayClick(holiday) },
          shape = RoundedCornerShape(20.dp),
          contentPadding = PaddingValues(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            HolidayArtBadge(holiday = holiday)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isBn) holiday.titleBn else holiday.titleEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = strings.categoryLabel(holiday.category),
                  style = MaterialTheme.typography.labelSmall,
                  color = accent,
                  fontWeight = FontWeight.SemiBold,
                )
                if (holiday.dateStatus == HolidayDateStatus.ESTIMATED_MOON_SIGHTING) {
                  Text(
                    text = "• ${strings.moonSightingBadge}",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.warningAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Events on selected date
    Text(
      text = strings.eventsOnThisDate,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    if (events.isEmpty()) {
      GlassCard(
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Event,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = strings.noEventsOnDate,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      events.forEach { event ->
        EventListItemCard(
          event = event,
          strings = strings,
          onEdit = { onEditEventClick(event) },
          onDelete = { onDeleteEventClick(event) },
        )
      }
    }
  }
}

@Composable
fun EventListItemCard(
  event: EventEntity,
  strings: AppStrings,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val bangla = BanglaCalendarConverter.toBanglaDate(event.date)
  val isBn = strings === BanglaStrings

  GlassCard(
    onClick = onEdit,
    shape = RoundedCornerShape(22.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("event_card_${event.id}"),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      EventArtBadge(category = event.category)

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = event.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${if (isBn) bangla.formattedDateBn() else strings.formatEnglishDateShort(event.date)} • ${strings.formatTime(event.hour, event.minute)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (event.reminderEnabled && event.reminderMinutesBefore >= 0) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              tint = glass.accentPrimary,
              modifier = Modifier.size(13.dp),
            )
          }
        }
        if (event.description.isNotBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = event.description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      IconButton(
        onClick = onEdit,
        modifier = Modifier.testTag("edit_event_${event.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Edit,
          contentDescription = strings.edit,
          tint = glass.accentPrimary,
          modifier = Modifier.size(19.dp),
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_event_${event.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = strings.delete,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(19.dp),
        )
      }
    }
  }
}
