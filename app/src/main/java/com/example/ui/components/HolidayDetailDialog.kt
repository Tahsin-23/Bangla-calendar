package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.Holiday
import com.example.domain.model.HolidayDateStatus
import com.example.ui.strings.AppStrings
import com.example.ui.strings.BanglaStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalGlassPalette

@Composable
fun HolidayDetailDialog(
  holiday: Holiday,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onJumpToDate: () -> Unit,
) {
  val glass = LocalGlassPalette.current
  val isBn = strings === BanglaStrings
  val accent = categoryAccentColor(holiday.category)
  val container = categoryContainerColor(holiday.category)
  val bangla = holiday.banglaDate

  Dialog(onDismissRequest = onDismiss) {
    GlassCard(
      elevated = true,
      shape = RoundedCornerShape(28.dp),
      contentPadding = PaddingValues(20.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(container)
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = strings.categoryLabel(holiday.category),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = accent,
            )
          }

          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(glass.accentSoft.copy(alpha = 0.7f))
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = if (holiday.isPublicHoliday) strings.officialPublicHoliday else strings.culturalObservance,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Medium,
              color = glass.accentPrimary,
            )
          }
        }

        Text(
          text = if (isBn) holiday.titleBn else holiday.titleEn,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        // Dates box
        GlassCard(
          shape = RoundedCornerShape(16.dp),
          contentPadding = PaddingValues(12.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = glass.accentPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isBn) bangla.formattedDateBn() else bangla.formattedDateEn(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = strings.formatEnglishDate(holiday.date),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(start = 26.dp),
            )
          }
        }

        // Date Confirmation / Moon-sighting Status Banner
        val isEstimated = holiday.dateStatus == HolidayDateStatus.ESTIMATED_MOON_SIGHTING
        GlassCard(
          shape = RoundedCornerShape(16.dp),
          tintColor = if (isEstimated) glass.warningContainer else glass.nationalContainer,
          contentPadding = PaddingValues(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = if (isEstimated) Icons.Rounded.Info else Icons.Rounded.Verified,
              contentDescription = null,
              tint = if (isEstimated) glass.warningAccent else glass.nationalAccent,
              modifier = Modifier.size(18.dp),
            )
            Column {
              Text(
                text = if (isEstimated) strings.moonSightingBadge else strings.confirmedDateBadge,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isEstimated) glass.warningAccent else glass.nationalAccent,
              )
              if (isEstimated) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = strings.moonSightingNote,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        Text(
          text = if (isBn) holiday.descriptionBn else holiday.descriptionEn,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) {
            Text(strings.close)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              onJumpToDate()
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = glass.accentPrimary),
          ) {
            Text(strings.navBangla)
          }
        }
      }
    }
  }
}
