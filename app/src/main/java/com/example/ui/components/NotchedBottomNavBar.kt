package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalGlassPalette
import kotlin.math.roundToInt

data class CurvedNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

/**
 * Floating frosted-glass pill navigation bar with a smooth, animated concave notch
 * and an elevated circular orb icon.
 *
 * Uses a uniform specular stroke around the exact notched pill contour so top, bottom,
 * and curved notch edges have crisp, consistent thickness and brightness.
 */
@Composable
fun CurvedNotchedGlassNavBar(
  items: List<CurvedNavItem>,
  currentRoute: String,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

  val animatedIndex by animateFloatAsState(
    targetValue = selectedIndex.toFloat(),
    animationSpec = spring(
      dampingRatio = 0.78f,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "nav_notch_index",
  )

  val barHeight = 64.dp
  val orbSize = 44.dp
  val totalHeight = 90.dp
  val rowSidePadding = 20.dp

  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .height(totalHeight),
    ) {
      val density = LocalDensity.current
      val widthPx = with(density) { maxWidth.toPx() }
      val barHeightPx = with(density) { barHeight.toPx() }
      val totalHeightPx = with(density) { totalHeight.toPx() }
      val barTopPx = totalHeightPx - barHeightPx
      val orbSizePx = with(density) { orbSize.toPx() }
      val rowSidePadPx = with(density) { rowSidePadding.toPx() }

      val itemCount = items.size.coerceAtLeast(1)
      val usableWidthPx = (widthPx - 2f * rowSidePadPx).coerceAtLeast(1f)
      val slotWidthPx = usableWidthPx / itemCount

      val cornerRadiusPx = with(density) { 22.dp.toPx() }
      val notchHalfWidthPx = with(density) { 28.dp.toPx() }
      val notchDepthPx = with(density) { 26.dp.toPx() }

      val rawCenterX = rowSidePadPx + slotWidthPx * (animatedIndex + 0.5f)
      val minSafeCenterX = cornerRadiusPx + notchHalfWidthPx
      val maxSafeCenterX = (widthPx - cornerRadiusPx - notchHalfWidthPx).coerceAtLeast(minSafeCenterX)
      val unifiedCenterX = rawCenterX.coerceIn(minSafeCenterX, maxSafeCenterX)

      val barFillColors = if (glass.isDark) {
        listOf(
          Color(0xD82B2838),
          Color(0xCC191724),
        )
      } else {
        listOf(
          Color(0xCEF7F4FF),
          Color(0xB4E5DEFA),
        )
      }

      val uniformBorderColor = if (glass.isDark) {
        Color(0x8CFFFFFF)
      } else {
        Color(0xE8FFFFFF)
      }

      val shadowBaseColor = if (glass.isDark) Color(0xFF000000) else Color(0xFF4B2AC8)

      // 1. Curved Notched Glass Bar Backdrop with Uniform Perimeter Border
      Canvas(modifier = Modifier.fillMaxSize()) {
        val inset = with(density) { 1.dp.toPx() }
        val path = createNotchedNavBarPath(
          left = inset,
          right = size.width - inset,
          topY = barTopPx,
          bottomY = size.height - inset,
          cornerRadius = cornerRadiusPx,
          notchCenterX = unifiedCenterX,
          notchHalfWidth = notchHalfWidthPx,
          notchDepth = notchDepthPx,
        )

        // Soft contour-following outer shadow glow
        drawPath(
          path = path,
          color = shadowBaseColor.copy(alpha = if (glass.isDark) 0.22f else 0.08f),
          style = Stroke(
            width = with(density) { 6.dp.toPx() },
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
          ),
        )

        // Translucent frosted glass fill
        drawPath(
          path = path,
          brush = Brush.verticalGradient(
            colors = barFillColors,
            startY = barTopPx,
            endY = size.height - inset,
          ),
        )

        // Uniform, crisp specular border along top, notch, sides, and bottom
        drawPath(
          path = path,
          color = uniformBorderColor,
          style = Stroke(
            width = with(density) { 1.35.dp.toPx() },
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
          ),
        )
      }

      // 2. Floating Circular Orb Centered Symmetrically Inside the Notch Cradle
      val orbX = (unifiedCenterX - orbSizePx / 2f).roundToInt()
      val orbCenterY = barTopPx - with(density) { 2.dp.toPx() }
      val orbY = (orbCenterY - orbSizePx / 2f).roundToInt()
      val activeItem = items[selectedIndex]

      Box(
        modifier = Modifier
          .offset { IntOffset(orbX, orbY) }
          .size(orbSize)
          .shadow(
            elevation = 8.dp,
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
            width = 1.35.dp,
            color = Color.White.copy(alpha = if (glass.isDark) 0.72f else 0.92f),
            shape = CircleShape,
          )
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = Color.White),
            role = Role.Tab,
            onClick = { onNavigate(activeItem.route) },
          ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = activeItem.selectedIcon,
          contentDescription = activeItem.label,
          tint = Color.White,
          modifier = Modifier.size(21.dp),
        )
      }

      // 3. Tab Slots with Baseline-Aligned Labels and Uniform Icon Heights
      Row(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .height(barHeight)
          .padding(horizontal = rowSidePadding),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items.forEachIndexed { index, item ->
          val isSelected = index == selectedIndex
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(CircleShape)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = glass.accentPrimary),
                role = Role.Tab,
                onClick = { onNavigate(item.route) },
              )
              .testTag(item.testTag),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, bottom = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              if (isSelected) {
                Spacer(modifier = Modifier.size(20.dp))
              } else {
                Icon(
                  imageVector = item.unselectedIcon,
                  contentDescription = item.label,
                  tint = if (glass.isDark) Color(0xFFD5D0E6) else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
              Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                  isSelected && glass.isDark -> Color.White
                  isSelected -> glass.accentPrimary
                  glass.isDark -> Color(0xFFD5D0E6)
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

private fun createNotchedNavBarPath(
  left: Float,
  right: Float,
  topY: Float,
  bottomY: Float,
  cornerRadius: Float,
  notchCenterX: Float,
  notchHalfWidth: Float,
  notchDepth: Float,
): Path {
  val r = cornerRadius.coerceAtMost((bottomY - topY) / 2f)
  val notchStart = (notchCenterX - notchHalfWidth).coerceAtLeast(left + r)
  val notchEnd = (notchCenterX + notchHalfWidth).coerceAtMost(right - r)

  return Path().apply {
    moveTo(left, topY + r)
    arcTo(
      rect = Rect(left, topY, left + 2f * r, topY + 2f * r),
      startAngleDegrees = 180f,
      sweepAngleDegrees = 90f,
      forceMoveTo = false,
    )

    if (notchStart > left + r + 0.5f) {
      lineTo(notchStart, topY)
    }

    cubicTo(
      notchStart + notchHalfWidth * 0.42f, topY,
      notchCenterX - notchHalfWidth * 0.42f, topY + notchDepth,
      notchCenterX, topY + notchDepth,
    )

    cubicTo(
      notchCenterX + notchHalfWidth * 0.42f, topY + notchDepth,
      notchEnd - notchHalfWidth * 0.42f, topY,
      notchEnd, topY,
    )

    if (notchEnd < right - r - 0.5f) {
      lineTo(right - r, topY)
    }

    arcTo(
      rect = Rect(right - 2f * r, topY, right, topY + 2f * r),
      startAngleDegrees = 270f,
      sweepAngleDegrees = 90f,
      forceMoveTo = false,
    )

    lineTo(right, bottomY - r)
    arcTo(
      rect = Rect(right - 2f * r, bottomY - 2f * r, right, bottomY),
      startAngleDegrees = 0f,
      sweepAngleDegrees = 90f,
      forceMoveTo = false,
    )

    lineTo(left + r, bottomY)
    arcTo(
      rect = Rect(left, bottomY - 2f * r, left + 2f * r, bottomY),
      startAngleDegrees = 90f,
      sweepAngleDegrees = 90f,
      forceMoveTo = false,
    )

    close()
  }
}
