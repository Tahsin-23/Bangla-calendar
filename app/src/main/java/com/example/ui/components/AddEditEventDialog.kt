package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.EventEntity
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.CalDate
import com.example.domain.model.EventCategory
import com.example.domain.model.ReminderOffset
import com.example.ui.strings.AppStrings
import com.example.ui.strings.BanglaStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.GlassPill
import com.example.ui.theme.LocalGlassPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEventDialog(
  initialEvent: EventEntity?,
  initialDate: CalDate,
  defaultReminderMinutes: Int,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onSave: (
    existingId: Long,
    title: String,
    description: String,
    date: CalDate,
    hour: Int,
    minute: Int,
    category: EventCategory,
    reminderMinutesBefore: Int,
    reminderEnabled: Boolean,
  ) -> Unit,
) {
  val glass = LocalGlassPalette.current
  val isBn = strings === BanglaStrings

  var title by remember { mutableStateOf(initialEvent?.title ?: "") }
  var description by remember { mutableStateOf(initialEvent?.description ?: "") }
  var selectedDate by remember { mutableStateOf(initialEvent?.date ?: initialDate) }
  var hour by remember { mutableIntStateOf(initialEvent?.hour ?: 9) }
  var minute by remember { mutableIntStateOf(initialEvent?.minute ?: 0) }
  var category by remember { mutableStateOf(initialEvent?.category ?: EventCategory.TASK) }
  var reminderEnabled by remember { mutableStateOf(initialEvent?.reminderEnabled ?: true) }
  var reminderOffset by remember {
    mutableStateOf(
      initialEvent?.reminderOffset ?: ReminderOffset.fromMinutes(defaultReminderMinutes)
    )
  }
  var showTitleError by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }

  val banglaDate = BanglaCalendarConverter.toBanglaDate(selectedDate)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    GlassCard(
      elevated = true,
      shape = RoundedCornerShape(28.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .heightIn(max = 680.dp),
      contentPadding = PaddingValues(20.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = if (initialEvent != null) strings.editEvent else strings.newEvent,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            if (it.isNotBlank()) showTitleError = false
          },
          label = { Text(strings.eventTitleLabel) },
          placeholder = { Text(strings.eventTitleHint) },
          isError = showTitleError,
          supportingText = if (showTitleError) {
            { Text(strings.eventTitleError) }
          } else null,
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("event_title_input"),
        )

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text(strings.eventDescriptionLabel) },
          placeholder = { Text(strings.eventDescriptionHint) },
          minLines = 2,
          maxLines = 3,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("event_description_input"),
        )

        // Date & Time Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GlassCard(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .weight(1.3f)
              .testTag("event_date_button"),
            contentPadding = PaddingValues(12.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = strings.eventDateLabel,
                tint = glass.accentPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = strings.eventDateLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = if (isBn) banglaDate.formattedDateBn() else strings.formatEnglishDateShort(selectedDate),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = if (isBn) strings.formatEnglishDateShort(selectedDate) else banglaDate.formattedDateEn(),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          GlassCard(
            onClick = { showTimePicker = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .weight(0.9f)
              .testTag("event_time_button"),
            contentPadding = PaddingValues(12.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = strings.eventTimeLabel,
                tint = glass.accentPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = strings.eventTimeLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = strings.formatTime(hour, minute),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        // Category Selection
        Text(
          text = strings.eventCategoryLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EventCategory.entries.forEach { item ->
            val selected = category == item
            val catColor = eventCategoryAccentColor(item)
            GlassPill(
              onClick = { category = item },
              selected = selected,
              accentColor = catColor,
              modifier = Modifier.testTag("event_cat_${item.name}"),
            ) {
              Text(
                text = strings.eventCategoryLabel(item),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) catColor else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
            }
          }
        }

        // Reminder Toggle & Offset
        GlassCard(
          shape = RoundedCornerShape(18.dp),
          contentPadding = PaddingValues(12.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.NotificationsActive,
                  contentDescription = null,
                  tint = glass.accentPrimary,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = strings.enableReminder,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Switch(
                checked = reminderEnabled,
                onCheckedChange = { checked ->
                  reminderEnabled = checked
                  if (checked) {
                    if (reminderOffset == ReminderOffset.NONE) {
                      reminderOffset = ReminderOffset.THIRTY_MINUTES
                    }
                    onRequestNotificationPermission()
                  }
                },
              )
            }

            if (reminderEnabled) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ReminderOffset.entries.filter { it != ReminderOffset.NONE }.forEach { offset ->
                  val selected = reminderOffset == offset
                  GlassPill(
                    onClick = { reminderOffset = offset },
                    selected = selected,
                  ) {
                    Text(
                      text = strings.reminderOffsetLabel(offset),
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) {
            Text(strings.cancel)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (title.trim().isEmpty()) {
                showTitleError = true
                return@Button
              }
              if (reminderEnabled) {
                onRequestNotificationPermission()
              }
              onSave(
                initialEvent?.id ?: 0L,
                title,
                description,
                selectedDate,
                hour,
                minute,
                category,
                if (reminderEnabled) reminderOffset.minutesBefore else -1,
                reminderEnabled,
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = glass.accentPrimary),
            modifier = Modifier.testTag("save_event_button"),
          ) {
            Text(strings.save)
          }
        }
      }
    }
  }

  if (showTimePicker) {
    val timeState = rememberTimePickerState(
      initialHour = hour,
      initialMinute = minute,
      is24Hour = false,
    )
    Dialog(onDismissRequest = { showTimePicker = false }) {
      GlassCard(
        elevated = true,
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(20.dp),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = strings.eventTimeLabel,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          TimePicker(state = timeState)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(onClick = { showTimePicker = false }) {
              Text(strings.cancel)
            }
            Button(
              onClick = {
                hour = timeState.hour
                minute = timeState.minute
                showTimePicker = false
              },
              colors = ButtonDefaults.buttonColors(containerColor = glass.accentPrimary),
            ) {
              Text(strings.apply)
            }
          }
        }
      }
    }
  }

  if (showDatePicker) {
    InlineGlassDatePickerDialog(
      initialDate = selectedDate,
      strings = strings,
      onDismiss = { showDatePicker = false },
      onConfirm = { picked ->
        selectedDate = picked
        showDatePicker = false
      },
    )
  }
}

@Composable
private fun InlineGlassDatePickerDialog(
  initialDate: CalDate,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onConfirm: (CalDate) -> Unit,
) {
  val glass = LocalGlassPalette.current
  val isBn = strings === BanglaStrings
  var year by remember { mutableIntStateOf(initialDate.year) }
  var month by remember { mutableIntStateOf(initialDate.month) }
  var picked by remember { mutableStateOf(initialDate) }

  val cells = remember(year, month) {
    BanglaCalendarConverter.buildGregorianMonthGrid(year, month)
  }
  val pickedBangla = BanglaCalendarConverter.toBanglaDate(picked)

  Dialog(onDismissRequest = onDismiss) {
    GlassCard(
      elevated = true,
      shape = RoundedCornerShape(28.dp),
      contentPadding = PaddingValues(16.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = strings.formatEnglishDate(picked),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = if (isBn) pickedBangla.formattedDateBn() else pickedBangla.formattedDateEn(),
          style = MaterialTheme.typography.bodyMedium,
          color = glass.accentPrimary,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GlassIconButton(
            onClick = {
              val prev = BanglaCalendarConverter.previousGregorianMonth(year, month)
              year = prev.first
              month = prev.second
            },
          ) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
          }
          Text(
            text = "${strings.englishMonthName(month)} ${strings.formatNumber(year)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          GlassIconButton(
            onClick = {
              val next = BanglaCalendarConverter.nextGregorianMonth(year, month)
              year = next.first
              month = next.second
            },
          ) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
          }
        }

        WeekdayHeaderRow(strings = strings)

        val rows = cells.chunked(7)
        rows.forEach { week ->
          Row(modifier = Modifier.fillMaxWidth()) {
            week.forEach { cell ->
              CalendarDayCell(
                banglaDate = cell,
                isBanglaPrimary = false,
                isToday = cell?.gregorianDate == CalDate.today(),
                isSelected = cell?.gregorianDate == picked,
                holidays = emptyList(),
                eventCount = 0,
                strings = strings,
                onClick = { picked = it },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) { Text(strings.cancel) }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = { onConfirm(picked) },
            colors = ButtonDefaults.buttonColors(containerColor = glass.accentPrimary),
          ) {
            Text(strings.apply)
          }
        }
      }
    }
  }
}
