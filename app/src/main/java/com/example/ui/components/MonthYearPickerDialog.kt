package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.strings.AppStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.GlassPill
import com.example.ui.theme.LocalGlassPalette

@Composable
fun MonthYearPickerDialog(
  initialYear: Int,
  initialMonth: Int,
  isBanglaCalendar: Boolean,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onConfirm: (year: Int, month: Int) -> Unit,
) {
  var selectedYear by remember(initialYear) { mutableIntStateOf(initialYear) }
  var selectedMonth by remember(initialMonth) { mutableIntStateOf(initialMonth) }
  val glass = LocalGlassPalette.current

  val minYear = if (isBanglaCalendar) 1378 else 1971
  val maxYear = if (isBanglaCalendar) 1506 else 2100

  Dialog(onDismissRequest = onDismiss) {
    GlassCard(
      elevated = true,
      shape = RoundedCornerShape(28.dp),
      contentPadding = PaddingValues(20.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = strings.jumpToMonthYear,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        // Year Stepper
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GlassIconButton(
            onClick = { if (selectedYear > minYear) selectedYear-- },
            modifier = Modifier.testTag("picker_prev_year"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ChevronLeft,
              contentDescription = strings.selectYear,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = strings.selectYear,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = strings.formatNumber(selectedYear),
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = glass.accentPrimary,
            )
          }

          GlassIconButton(
            onClick = { if (selectedYear < maxYear) selectedYear++ },
            modifier = Modifier.testTag("picker_next_year"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = strings.selectYear,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        // 4 x 3 Month Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          for (row in 0 until 4) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              for (col in 0 until 3) {
                val monthIndex = row * 3 + col + 1
                val label = if (isBanglaCalendar) {
                  strings.banglaMonthName(monthIndex)
                } else {
                  strings.englishMonthName(monthIndex)
                }
                val isSelected = selectedMonth == monthIndex
                GlassPill(
                  onClick = { selectedMonth = monthIndex },
                  selected = isSelected,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("picker_month_$monthIndex"),
                  contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                  Text(
                    text = label,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(onClick = onDismiss) {
            Text(strings.cancel)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = { onConfirm(selectedYear, selectedMonth) },
            colors = ButtonDefaults.buttonColors(containerColor = glass.accentPrimary),
            modifier = Modifier.testTag("picker_confirm_button"),
          ) {
            Text(strings.apply)
          }
        }
      }
    }
  }
}
