package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.EventEntity
import com.example.domain.model.CalDate
import com.example.ui.components.AppHeaderIconBadge
import com.example.ui.components.EventListItemCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassPill
import com.example.ui.theme.LocalGlassPalette

private enum class EventsTab {
  TODAY,
  UPCOMING,
  PAST,
}

@Composable
fun EventsScreen(
  today: CalDate,
  allEvents: List<EventEntity>,
  strings: AppStrings,
  onAddEventClick: () -> Unit,
  onEditEventClick: (EventEntity) -> Unit,
  onDeleteEventClick: (EventEntity) -> Unit,
  bottomContentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  var selectedTab by remember { mutableStateOf(EventsTab.UPCOMING) }

  val todayEvents = remember(allEvents, today) {
    allEvents.filter { it.date == today }
  }
  val upcomingEvents = remember(allEvents, today) {
    allEvents.filter { it.date >= today }
  }
  val pastEvents = remember(allEvents, today) {
    allEvents.filter { it.date < today }.reversed()
  }

  val displayedEvents = when (selectedTab) {
    EventsTab.TODAY -> todayEvents
    EventsTab.UPCOMING -> upcomingEvents
    EventsTab.PAST -> pastEvents
  }

  val emptyMessage = when (selectedTab) {
    EventsTab.TODAY -> strings.noTodayEvents
    EventsTab.UPCOMING -> strings.noUpcomingEvents
    EventsTab.PAST -> strings.noPastEvents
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
        bottom = bottomContentPadding.calculateBottomPadding() + 88.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Bar: App Icon + Events title
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Start,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AppHeaderIconBadge(size = 42.dp)
            Text(
              text = strings.navEvents,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }

      // Section Header + Segmented Filter Pills
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = strings.upcomingEventsHeader,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GlassPill(
              onClick = { selectedTab = EventsTab.TODAY },
              selected = selectedTab == EventsTab.TODAY,
              modifier = Modifier
                .weight(1f)
                .testTag("events_tab_today"),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
              Text(
                text = "${strings.todayEventsTab} (${strings.formatNumber(todayEvents.size)})",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = if (selectedTab == EventsTab.TODAY) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
              )
            }
            GlassPill(
              onClick = { selectedTab = EventsTab.UPCOMING },
              selected = selectedTab == EventsTab.UPCOMING,
              modifier = Modifier
                .weight(1f)
                .testTag("events_tab_upcoming"),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
              Text(
                text = "${strings.upcomingEventsTab} (${strings.formatNumber(upcomingEvents.size)})",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = if (selectedTab == EventsTab.UPCOMING) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
              )
            }
            GlassPill(
              onClick = { selectedTab = EventsTab.PAST },
              selected = selectedTab == EventsTab.PAST,
              modifier = Modifier
                .weight(1f)
                .testTag("events_tab_past"),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
              Text(
                text = "${strings.pastEventsTab} (${strings.formatNumber(pastEvents.size)})",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = if (selectedTab == EventsTab.PAST) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (displayedEvents.isEmpty()) {
        item {
          GlassCard(
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(28.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EventNote,
                contentDescription = null,
                tint = glass.accentPrimary,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(displayedEvents, key = { it.id }) { event ->
          EventListItemCard(
            event = event,
            strings = strings,
            onEdit = { onEditEventClick(event) },
            onDelete = { onDeleteEventClick(event) },
          )
        }
      }
    }

    // Bottom-right floating glass '+' button matching "নিচের + বোতামে ট্যাপ করে যোগ করুন"
    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(
          end = 20.dp,
          bottom = bottomContentPadding.calculateBottomPadding() + 14.dp,
        )
        .size(56.dp)
        .shadow(
          elevation = 10.dp,
          shape = CircleShape,
          ambientColor = glass.accentPrimary,
          spotColor = glass.accentPrimary,
        )
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = if (glass.isDark) {
              listOf(Color(0xFF8B6CF7), glass.accentPrimary)
            } else {
              listOf(Color(0xFF7B52F8), glass.accentPrimary)
            }
          )
        )
        .border(
          BorderStroke(
            width = 1.4.dp,
            color = Color.White.copy(alpha = if (glass.isDark) 0.72f else 0.90f),
          ),
          shape = CircleShape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(color = Color.White),
          role = Role.Button,
          onClick = onAddEventClick,
        )
        .testTag("events_fab_add"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = strings.addEvent,
        tint = Color.White,
        modifier = Modifier.size(26.dp),
      )
    }
  }
}
