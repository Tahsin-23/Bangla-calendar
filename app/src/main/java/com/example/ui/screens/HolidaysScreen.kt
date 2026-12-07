package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.repository.HolidayRepository
import com.example.domain.model.Holiday
import com.example.domain.model.HolidayCategory
import com.example.domain.model.HolidayDateStatus
import com.example.ui.components.HolidayArtBadge
import com.example.ui.components.categoryAccentColor
import com.example.ui.strings.AppStrings
import com.example.ui.strings.BanglaStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.LocalGlassPalette

@Composable
fun HolidaysScreen(
  holidayYear: Int,
  selectedCategory: HolidayCategory?,
  searchQuery: String,
  strings: AppStrings,
  onBackClick: () -> Unit,
  onYearChange: (Int) -> Unit,
  onCategoryChange: (HolidayCategory?) -> Unit,
  onSearchChange: (String) -> Unit,
  onHolidayClick: (Holiday) -> Unit,
  bottomContentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val isBn = strings === BanglaStrings
  var showSearchBar by remember { mutableStateOf(searchQuery.isNotEmpty()) }

  val allYearHolidays = remember(holidayYear) {
    HolidayRepository.getHolidaysForYear(holidayYear)
  }

  val filteredHolidays = remember(allYearHolidays, selectedCategory, searchQuery) {
    allYearHolidays.filter { holiday ->
      val catMatch = selectedCategory == null || holiday.category == selectedCategory
      val query = searchQuery.trim()
      val queryMatch = query.isEmpty() ||
        holiday.titleBn.contains(query, ignoreCase = true) ||
        holiday.titleEn.contains(query, ignoreCase = true)
      catMatch && queryMatch
    }
  }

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
      // Top Bar matching Image 1 Panel 3: Back arrow + Centered Title + Search Icon
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBackClick) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = strings.close,
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }

          Text(
            text = strings.navHolidays,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
          )

          IconButton(
            onClick = { showSearchBar = !showSearchBar },
            modifier = Modifier.testTag("holiday_search_toggle"),
          ) {
            Icon(
              imageVector = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
              contentDescription = strings.searchHolidaysHint,
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }

      // Expandable Search Input
      item {
        AnimatedVisibility(visible = showSearchBar) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchHolidaysHint) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchChange("") }) {
                  Icon(Icons.Rounded.Close, contentDescription = strings.close)
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("holiday_search_input"),
          )
        }
      }

      // 4 Category Filter Pills matching Image 1 Panel 3 (solid purple active pill!)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HolidayFilterChip(
            label = strings.allFilter,
            selected = selectedCategory == null,
            accentColor = glass.accentPrimary,
            onClick = { onCategoryChange(null) },
            modifier = Modifier
              .weight(1f)
              .testTag("holiday_filter_all"),
          )

          HolidayCategory.entries.forEach { cat ->
            val selected = selectedCategory == cat
            val catColor = categoryAccentColor(cat)
            HolidayFilterChip(
              label = strings.categoryLabel(cat),
              selected = selected,
              accentColor = catColor,
              onClick = { onCategoryChange(cat) },
              modifier = Modifier
                .weight(1f)
                .testTag("holiday_filter_${cat.name}"),
            )
          }
        }
      }

      // Year Switcher + Moon-Sighting Note Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            GlassIconButton(
              onClick = { onYearChange(holidayYear - 1) },
              modifier = Modifier.testTag("holiday_prev_year"),
            ) {
              Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous Year", modifier = Modifier.size(18.dp))
            }
            Text(
              text = strings.formatNumber(holidayYear),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = glass.accentPrimary,
            )
            GlassIconButton(
              onClick = { onYearChange(holidayYear + 1) },
              modifier = Modifier.testTag("holiday_next_year"),
            ) {
              Icon(Icons.Rounded.ChevronRight, contentDescription = "Next Year", modifier = Modifier.size(18.dp))
            }
          }

          Surface(
            shape = CircleShape,
            color = glass.warningContainer,
            border = BorderStroke(1.dp, glass.warningAccent.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = glass.warningAccent,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = if (isBn) "ইসলামিক ছুটি চাঁদ নির্ভর" else "Islamic dates vary by moon",
                style = MaterialTheme.typography.labelSmall,
                color = glass.warningAccent,
              )
            }
          }
        }
      }

      // Holidays List matching Image 1 Panel 3 Cards
      items(filteredHolidays, key = { it.id }) { holiday ->
        val isEstimated = holiday.dateStatus == HolidayDateStatus.ESTIMATED_MOON_SIGHTING

        GlassCard(
          onClick = { onHolidayClick(holiday) },
          elevated = false,
          shape = RoundedCornerShape(22.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("holiday_item_${holiday.id}"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            HolidayArtBadge(holiday = holiday)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isBn) holiday.titleBn else holiday.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(2.dp))
              val dateText = strings.formatEnglishDateShort(holiday.date)
              val subtitle = if (isEstimated) {
                if (isBn) "$dateText • আনুমানিক (চাঁদ দেখা)" else "$dateText (Date varies)"
              } else {
                "$dateText • ${if (isBn) holiday.banglaDate.formattedDateBn() else holiday.banglaDate.formattedDateEn()}"
              }
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = strings.holidayDetailsTitle,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HolidayFilterChip(
  label: String,
  selected: Boolean,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  Surface(
    onClick = onClick,
    modifier = modifier.height(38.dp),
    shape = CircleShape,
    color = if (selected) accentColor else glass.glassSurface,
    border = BorderStroke(
      width = 1.dp,
      color = if (selected) accentColor else glass.glassBorderTop,
    ),
    shadowElevation = if (selected) 4.dp else 0.dp,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 6.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
