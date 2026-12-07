package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.EventCategory
import com.example.domain.model.Holiday
import com.example.domain.model.HolidayCategory
import com.example.ui.theme.LocalGlassPalette

/**
 * Rounded-square violet calendar icon badge shown in the top-left header of
 * Bangla Calendar, English Calendar, Events, and Home Screen Widget.
 */
@Composable
fun AppHeaderIconBadge(
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
) {
  val glass = LocalGlassPalette.current
  Box(
    modifier = modifier
      .size(size)
      .shadow(4.dp, RoundedCornerShape(13.dp), ambientColor = glass.accentPrimary)
      .clip(RoundedCornerShape(13.dp))
      .background(
        Brush.linearGradient(
          listOf(
            Color(0xFF7D56F7),
            glass.accentPrimary,
          )
        )
      )
      .border(
        width = 1.dp,
        color = Color.White.copy(alpha = 0.5f),
        shape = RoundedCornerShape(13.dp),
      ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.CalendarMonth,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(size * 0.56f),
    )
  }
}

/**
 * Custom illustrated holiday badge matching the reference Holiday list cards:
 * - National: Bangladesh flag
 * - Islamic: Mosque dome & crescent
 * - Hindu: Trishul emblem
 * - Buddhist: Lotus / Dharma accent
 * - Christian: Christmas tree
 * - Festival: Bengali celebration motif
 */
@Composable
fun HolidayArtBadge(
  holiday: Holiday,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val shape = RoundedCornerShape(16.dp)
  val bg = if (glass.isDark) Color(0x453B3066) else Color(0xCCFFFFFF)

  Box(
    modifier = modifier
      .size(48.dp)
      .clip(shape)
      .background(bg)
      .border(1.dp, glass.glassBorderTop, shape),
    contentAlignment = Alignment.Center,
  ) {
    val id = holiday.id
    when {
      holiday.category == HolidayCategory.NATIONAL -> {
        // Bangladesh Flag
        Canvas(modifier = Modifier.size(30.dp, 20.dp)) {
          drawRoundRect(
            color = Color(0xFF006A4E),
            size = Size(this.size.width, this.size.height),
            cornerRadius = CornerRadius(4f, 4f),
          )
          drawCircle(
            color = Color(0xFFF42A41),
            radius = this.size.height * 0.30f,
            center = Offset(this.size.width * 0.44f, this.size.height * 0.50f),
          )
        }
      }

      id.contains("eid") || id.contains("ramadan") || id.contains("shab") ||
        id.contains("ashura") || id.contains("jumatul") -> {
        // Mosque dome & crescent
        Canvas(modifier = Modifier.size(28.dp)) {
          val w = this.size.width
          val h = this.size.height
          // Base building
          drawRoundRect(
            color = Color(0xFFE5A93B),
            topLeft = Offset(w * 0.16f, h * 0.52f),
            size = Size(w * 0.68f, h * 0.36f),
            cornerRadius = CornerRadius(4f, 4f),
          )
          // Dome
          drawArc(
            color = Color(0xFF2E9E75),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.24f, h * 0.26f),
            size = Size(w * 0.52f, h * 0.52f),
          )
          // Left & right minarets
          drawRoundRect(
            color = Color(0xFFD97706),
            topLeft = Offset(w * 0.12f, h * 0.34f),
            size = Size(w * 0.12f, h * 0.54f),
            cornerRadius = CornerRadius(3f, 3f),
          )
          drawRoundRect(
            color = Color(0xFFD97706),
            topLeft = Offset(w * 0.76f, h * 0.34f),
            size = Size(w * 0.12f, h * 0.54f),
            cornerRadius = CornerRadius(3f, 3f),
          )
          // Crescent tip
          drawCircle(
            color = Color(0xFFFBBF24),
            radius = w * 0.065f,
            center = Offset(w * 0.50f, h * 0.17f),
          )
        }
      }

      id.contains("durga") || id.contains("saraswati") || id.contains("janmashtami") -> {
        // Stylized Trishul emblem
        Canvas(modifier = Modifier.size(26.dp)) {
          val w = this.size.width
          val h = this.size.height
          val gold = Color(0xFFEA580C)
          val stroke = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
          // Center shaft
          drawLine(
            color = gold,
            start = Offset(w * 0.5f, h * 0.14f),
            end = Offset(w * 0.5f, h * 0.88f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round,
          )
          // Curved prongs
          val prongPath = Path().apply {
            moveTo(w * 0.22f, h * 0.25f)
            quadraticTo(w * 0.22f, h * 0.55f, w * 0.5f, h * 0.55f)
            quadraticTo(w * 0.78f, h * 0.55f, w * 0.78f, h * 0.25f)
          }
          drawPath(path = prongPath, color = gold, style = stroke)
        }
      }

      id.contains("christmas") -> {
        Icon(
          imageVector = Icons.Rounded.Park,
          contentDescription = null,
          tint = Color(0xFF15803D),
          modifier = Modifier.size(28.dp),
        )
      }

      id.contains("buddha") -> {
        Icon(
          imageVector = Icons.Rounded.Spa,
          contentDescription = null,
          tint = Color(0xFFD97706),
          modifier = Modifier.size(26.dp),
        )
      }

      else -> {
        Icon(
          imageVector = Icons.Rounded.Celebration,
          contentDescription = null,
          tint = glass.festivalAccent,
          modifier = Modifier.size(26.dp),
        )
      }
    }
  }
}

/**
 * Pastel rounded-square badge for Personal Events matching the Events screen reference.
 */
@Composable
fun EventArtBadge(
  category: EventCategory,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val (icon, tint, bg) = when (category) {
    EventCategory.BIRTHDAY -> Triple(
      Icons.Rounded.CardGiftcard,
      Color(0xFFE11D48),
      if (glass.isDark) Color(0x40E11D48) else Color(0xFFFEE2E2),
    )
    EventCategory.EXAM -> Triple(
      Icons.Rounded.School,
      Color(0xFFD97706),
      if (glass.isDark) Color(0x40F59E0B) else Color(0xFFFEF3C7),
    )
    EventCategory.ASSIGNMENT -> Triple(
      Icons.Rounded.Assignment,
      Color(0xFF0D9488),
      if (glass.isDark) Color(0x400D9488) else Color(0xFFCCFBF1),
    )
    EventCategory.DEADLINE -> Triple(
      Icons.Rounded.Timer,
      Color(0xFFDC2626),
      if (glass.isDark) Color(0x40DC2626) else Color(0xFFFEE2E2),
    )
    EventCategory.MEETING -> Triple(
      Icons.Rounded.Groups,
      glass.accentPrimary,
      if (glass.isDark) Color(0x408B5CF6) else Color(0xFFEDE9FE),
    )
    EventCategory.TASK -> Triple(
      Icons.Rounded.CheckCircle,
      Color(0xFF16A34A),
      if (glass.isDark) Color(0x4016A34A) else Color(0xFFDCFCE7),
    )
    EventCategory.OCCASION -> Triple(
      Icons.Rounded.EventAvailable,
      Color(0xFFDB2777),
      if (glass.isDark) Color(0x40DB2777) else Color(0xFFFCE7F3),
    )
    EventCategory.CUSTOM -> Triple(
      Icons.Rounded.AutoAwesome,
      glass.accentPrimary,
      if (glass.isDark) Color(0x408B5CF6) else Color(0xFFE0E7FF),
    )
  }

  Box(
    modifier = modifier
      .size(46.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(bg)
      .border(1.dp, Color.White.copy(alpha = if (glass.isDark) 0.2f else 0.7f), RoundedCornerShape(14.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(23.dp),
    )
  }
}
