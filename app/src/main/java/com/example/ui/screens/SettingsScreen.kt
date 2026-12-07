package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppLanguage
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.BanglaCalendarNames
import com.example.domain.model.CalDate
import com.example.domain.model.DigitFormatter
import com.example.domain.model.ReminderOffset
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.icon.DynamicIconStatus
import com.example.notifications.EventReminderScheduler
import com.example.notifications.NotificationHelper
import com.example.ui.components.AppHeaderIconBadge
import com.example.ui.strings.AppStrings
import com.example.ui.strings.BanglaStrings
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassPill
import com.example.ui.theme.LocalGlassPalette
import com.example.widget.BanglaCalendarWidgetProvider

@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  dynamicIconStatus: DynamicIconStatus,
  strings: AppStrings,
  onBackClick: () -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onThemeModeChange: (ThemeMode) -> Unit,
  onNotificationsEnabledChange: (Boolean) -> Unit,
  onDefaultReminderMinutesChange: (Int) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onToggleDynamicIcon: (Boolean) -> Unit,
  onRefreshDynamicIcon: () -> Unit,
  bottomContentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val glass = LocalGlassPalette.current
  val isBn = strings === BanglaStrings
  val hasNotifPermission = NotificationHelper.hasNotificationPermission(context)
  val canScheduleExact = EventReminderScheduler.canScheduleExactAlarms(context)
  val today = remember { CalDate.today() }
  val todayBangla = remember(today) { BanglaCalendarConverter.toBanglaDate(today) }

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
      // Top Bar matching Image 1 Panel 5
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
            text = strings.navSettings,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.size(48.dp))
        }
      }

      // App Summary Glass Banner Card matching Image 1 Panel 5 top card
      item {
        GlassCard(
          elevated = true,
          shape = RoundedCornerShape(24.dp),
          contentPadding = PaddingValues(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(
                    listOf(
                      glass.accentPrimary.copy(alpha = 0.25f),
                      glass.orbPeriwinkle,
                    )
                  )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (isBn) "বং" else "BC",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = glass.accentPrimary,
              )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
              Text(
                text = if (isBn) "বাংলা ক্যালেন্ডার" else "Bangla Calendar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.stayOrganizedTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Developed By Tahsin Islam",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = glass.accentPrimary,
              )
            }
          }
        }
      }

      // Appearance Card
      item {
        GlassCard(
          elevated = false,
          shape = RoundedCornerShape(22.dp),
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.LightMode,
                contentDescription = null,
                tint = glass.accentPrimary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = strings.appearanceSection,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ThemeMode.entries.forEach { mode ->
                val selected = preferences.themeMode == mode
                GlassPill(
                  onClick = { onThemeModeChange(mode) },
                  selected = selected,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("settings_theme_${mode.name}"),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                  Text(
                    text = strings.themeLabel(mode),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // Language Card
      item {
        GlassCard(
          elevated = false,
          shape = RoundedCornerShape(22.dp),
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = glass.accentPrimary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = strings.languageSection,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              GlassPill(
                onClick = { onLanguageChange(AppLanguage.BANGLA) },
                selected = preferences.language == AppLanguage.BANGLA,
                modifier = Modifier
                  .weight(1f)
                  .testTag("settings_lang_bangla"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              ) {
                Text(
                  text = strings.banglaLanguage,
                  modifier = Modifier.fillMaxWidth(),
                  textAlign = TextAlign.Center,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (preferences.language == AppLanguage.BANGLA) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
                )
              }

              GlassPill(
                onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                selected = preferences.language == AppLanguage.ENGLISH,
                modifier = Modifier
                  .weight(1f)
                  .testTag("settings_lang_english"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              ) {
                Text(
                  text = strings.englishLanguage,
                  modifier = Modifier.fillMaxWidth(),
                  textAlign = TextAlign.Center,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (preferences.language == AppLanguage.ENGLISH) glass.accentPrimary else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // Notifications & Reminders Card
      item {
        GlassCard(
          elevated = false,
          shape = RoundedCornerShape(22.dp),
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.NotificationsActive,
                  contentDescription = null,
                  tint = glass.accentPrimary,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = strings.enableNotificationsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = strings.enableNotificationsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = preferences.notificationsEnabled,
                onCheckedChange = { enabled ->
                  onNotificationsEnabledChange(enabled)
                  if (enabled) onRequestNotificationPermission()
                },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = glass.accentPrimary,
                ),
                modifier = Modifier.testTag("settings_notifications_switch"),
              )
            }

            Text(
              text = strings.defaultReminderTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ReminderOffset.entries.filter { it != ReminderOffset.NONE }.forEach { offset ->
                val selected = preferences.defaultReminderMinutes == offset.minutesBefore
                GlassPill(
                  onClick = { onDefaultReminderMinutesChange(offset.minutesBefore) },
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

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.notificationPermissionStatus,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  text = if (hasNotifPermission) strings.permissionGranted else strings.permissionDenied,
                  style = MaterialTheme.typography.bodySmall,
                  color = if (hasNotifPermission) glass.nationalAccent else glass.warningAccent,
                )
              }
              if (!hasNotifPermission) {
                GlassPill(
                  onClick = onRequestNotificationPermission,
                  selected = true,
                ) {
                  Text(
                    text = strings.grantPermission,
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accentPrimary,
                  )
                }
              }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = strings.exactAlarmStatus,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.Medium,
                    )
                    Text(
                      text = if (canScheduleExact) strings.exactAlarmAllowed else strings.exactAlarmFallback,
                      style = MaterialTheme.typography.bodySmall,
                      color = if (canScheduleExact) glass.nationalAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                if (!canScheduleExact) {
                  GlassPill(
                    onClick = {
                      runCatching {
                        context.startActivity(
                          Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        )
                      }
                    },
                  ) {
                    Text(
                      text = strings.openAlarmSettings,
                      style = MaterialTheme.typography.labelMedium,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Dynamic App Icon Card (Live status, fallback mode, & launcher cache refresh)
      item {
        val weekdayEn = BanglaCalendarNames.weekdaysEn[today.dayOfWeekIndex]
        GlassCard(
          elevated = false,
          shape = RoundedCornerShape(22.dp),
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                DynamicCalendarIconMiniPreview(
                  weekday = weekdayEn,
                  dayNumber = today.day,
                  isFallback = dynamicIconStatus.isUsingFallback,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = strings.dynamicIconSectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = strings.dynamicIconSectionSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Spacer(modifier = Modifier.width(8.dp))
              Switch(
                checked = dynamicIconStatus.isDynamicEnabled,
                onCheckedChange = onToggleDynamicIcon,
                colors = SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = glass.accentPrimary,
                ),
                modifier = Modifier.testTag("settings_dynamic_icon_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (dynamicIconStatus.isUsingFallback) {
                    strings.dynamicIconStatusFallback
                  } else {
                    "${strings.dynamicIconStatusActive} (${dynamicIconStatus.launcherLabel})"
                  },
                  style = MaterialTheme.typography.labelMedium,
                  color = if (dynamicIconStatus.isUsingFallback) glass.warningAccent else glass.nationalAccent,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = strings.dynamicIconFallbackHint,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (dynamicIconStatus.isDynamicEnabled) {
                Spacer(modifier = Modifier.width(8.dp))
                GlassPill(
                  onClick = {
                    onRefreshDynamicIcon()
                    Toast.makeText(context, strings.dynamicIconRefreshedToast, Toast.LENGTH_SHORT).show()
                  },
                  selected = true,
                  modifier = Modifier.testTag("settings_refresh_dynamic_icon"),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = strings.dynamicIconRefreshButton,
                    tint = glass.accentPrimary,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = strings.dynamicIconRefreshButton,
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accentPrimary,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }
      }

      // Home Screen Widget Preview Card (matching Image 1 Panel 6!)
      item {
        GlassCard(
          elevated = true,
          shape = RoundedCornerShape(26.dp),
          contentPadding = PaddingValues(18.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              AppHeaderIconBadge(size = 34.dp)
              Text(
                text = strings.widgetPreviewTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              horizontalAlignment = Alignment.Start,
            ) {
              Text(
                text = "${DigitFormatter.toBanglaDigits(todayBangla.day)} ${todayBangla.monthNameBn}",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${DigitFormatter.toBanglaDigits(todayBangla.year)} বঙ্গাব্দ",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CalendarToday,
                  contentDescription = null,
                  tint = glass.accentPrimary,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = strings.formatEnglishDate(today),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            GlassPill(
              onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                  val awm = AppWidgetManager.getInstance(context)
                  val provider = ComponentName(context, BanglaCalendarWidgetProvider::class.java)
                  if (awm != null && awm.isRequestPinAppWidgetSupported) {
                    awm.requestPinAppWidget(provider, null, null)
                  } else {
                    Toast.makeText(context, strings.widgetNotSupportedHint, Toast.LENGTH_LONG).show()
                  }
                } else {
                  Toast.makeText(context, strings.widgetNotSupportedHint, Toast.LENGTH_LONG).show()
                }
              },
              selected = true,
              modifier = Modifier.testTag("add_widget_to_home_button"),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.addToHomeScreen,
                tint = glass.accentPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = strings.addToHomeScreen,
                style = MaterialTheme.typography.labelLarge,
                color = glass.accentPrimary,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      // Offline & Calendar Rules Card
      item {
        GlassCard(
          shape = RoundedCornerShape(22.dp),
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
              Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = glass.nationalAccent,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = strings.offlineReadyTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = strings.offlineReadySubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Row(verticalAlignment = Alignment.Top) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = glass.accentPrimary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = strings.aboutCalendarTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = strings.aboutCalendarDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DynamicCalendarIconMiniPreview(
  weekday: String,
  dayNumber: Int,
  isFallback: Boolean,
) {
  Box(
    modifier = Modifier
      .size(52.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(
        Brush.verticalGradient(
          listOf(Color(0xFFFFFFFF), Color(0xFFF3F7FF))
        )
      )
      .border(1.dp, Color(0xFFC8D7FC), RoundedCornerShape(14.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              listOf(Color(0xFFE8F0FF), Color(0xFFEDE8FF))
            )
          )
          .padding(vertical = 3.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (isFallback) "Calendar" else weekday,
          fontSize = 7.sp,
          lineHeight = 8.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF334C9E),
          maxLines = 1,
        )
      }
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (isFallback) "•••" else dayNumber.toString(),
          fontSize = 19.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF2563EB),
        )
      }
    }
  }
}
