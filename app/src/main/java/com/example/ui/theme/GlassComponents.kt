package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * Dreamy out-of-focus pastel sky, warm sunset blush, bokeh orbs, and soft corner
 * botanical silhouettes matching the user's reference backdrop so frosted glass
 * panels naturally refract depth and light.
 */
@Composable
fun GlassAtmosphereBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalGlassPalette.current

  val skyBrush = if (glass.isDark) {
    Brush.linearGradient(
      colors = listOf(
        Color(0xFF171A33),
        Color(0xFF231D42),
        Color(0xFF2D213F),
        Color(0xFF181B32),
      ),
      start = Offset.Zero,
      end = Offset(1000f, 2200f),
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        Color(0xFFAFC4EA),
        Color(0xFFD0C9EB),
        Color(0xFFF0CBC2),
        Color(0xFFB3C0E8),
      ),
      start = Offset.Zero,
      end = Offset(1000f, 2200f),
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(skyBrush)
  ) {
    // Blurred atmospheric glow + soft botanical shadows
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .blur(32.dp)
    ) {
      val w = size.width
      val h = size.height

      // Top-left luminous sky glow
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            if (glass.isDark) Color(0x88384B8C) else Color(0xBBDAE7FB),
            Color.Transparent,
          ),
          center = Offset(w * 0.18f, h * 0.14f),
          radius = w * 0.78f,
        ),
        radius = w * 0.78f,
        center = Offset(w * 0.18f, h * 0.14f),
      )

      // Mid-right warm sunset blush bokeh
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            if (glass.isDark) Color(0x885C3057) else Color(0xCCF7CBBF),
            Color.Transparent,
          ),
          center = Offset(w * 0.84f, h * 0.44f),
          radius = w * 0.72f,
        ),
        radius = w * 0.72f,
        center = Offset(w * 0.84f, h * 0.44f),
      )

      // Subtle pink/violet bokeh highlights
      drawCircle(
        color = if (glass.isDark) Color(0x40A78BFA) else Color(0x66FFF0EB),
        radius = w * 0.14f,
        center = Offset(w * 0.25f, h * 0.28f),
      )
      drawCircle(
        color = if (glass.isDark) Color(0x38818CF8) else Color(0x55E9D5FF),
        radius = w * 0.18f,
        center = Offset(w * 0.74f, h * 0.76f),
      )

      // Soft out-of-focus corner botanical leaves (subtle depth framing matching Image 1)
      val leafColor = if (glass.isDark) Color(0x45121B2B) else Color(0x33475F7A)
      val leftLeaf = Path().apply {
        moveTo(0f, h * 0.22f)
        quadraticTo(w * 0.22f, h * 0.26f, w * 0.14f, h * 0.40f)
        quadraticTo(w * 0.04f, h * 0.36f, 0f, h * 0.30f)
        close()
      }
      drawPath(leftLeaf, color = leafColor)

      val rightLeaf = Path().apply {
        moveTo(w, h * 0.28f)
        quadraticTo(w * 0.78f, h * 0.32f, w * 0.85f, h * 0.46f)
        quadraticTo(w * 0.96f, h * 0.42f, w, h * 0.36f)
        close()
      }
      drawPath(rightLeaf, color = leafColor)

      val bottomRightLeaf = Path().apply {
        moveTo(w, h * 0.74f)
        quadraticTo(w * 0.76f, h * 0.78f, w * 0.86f, h * 0.94f)
        quadraticTo(w * 0.96f, h * 0.88f, w, h * 0.84f)
        close()
      }
      drawPath(bottomRightLeaf, color = leafColor)
    }

    content()
  }
}

/**
 * Translucent frosted-glass card with specular highlight border and soft ambient shadow.
 */
@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  elevated: Boolean = false,
  tintColor: Color? = null,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalGlassPalette.current
  val baseColor = tintColor ?: if (elevated) glass.glassSurfaceStrong else glass.glassSurface

  val fillBrush = Brush.linearGradient(
    colors = listOf(
      baseColor,
      baseColor.copy(alpha = (baseColor.alpha * 0.72f).coerceIn(0.22f, 0.92f)),
    )
  )

  val borderBrush = Brush.linearGradient(
    colors = listOf(
      glass.glassBorderTop,
      glass.glassBorderBottom,
    )
  )

  val shadowColor =
    if (glass.isDark) Color(0x66060312) else Color(0x224E32BA)

  val clickableModifier =
    if (onClick != null) {
      Modifier.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(color = glass.accentPrimary),
        role = Role.Button,
        onClick = onClick,
      )
    } else {
      Modifier
    }

  Box(
    modifier = modifier
      .shadow(
        elevation = if (elevated) 10.dp else 4.dp,
        shape = shape,
        ambientColor = shadowColor,
        spotColor = shadowColor,
      )
      .clip(shape)
      .background(fillBrush)
      .border(width = 1.1.dp, brush = borderBrush, shape = shape)
      .then(clickableModifier)
      .padding(contentPadding),
    content = content,
  )
}

/**
 * Translucent frosted pill button or chip.
 */
@Composable
fun GlassPill(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  selected: Boolean = false,
  accentColor: Color? = null,
  shape: Shape = CircleShape,
  contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
  content: @Composable RowScope.() -> Unit,
) {
  val glass = LocalGlassPalette.current
  val activeColor = accentColor ?: glass.accentPrimary

  val bgColor =
    if (selected) {
      activeColor.copy(alpha = if (glass.isDark) 0.30f else 0.16f)
    } else {
      glass.glassSurfaceSubtle
    }

  val borderColor =
    if (selected) activeColor.copy(alpha = 0.68f) else glass.glassBorderTop.copy(alpha = 0.85f)

  Surface(
    onClick = onClick,
    modifier = modifier,
    shape = shape,
    color = bgColor,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = if (selected) 2.dp else 0.dp,
  ) {
    Row(
      modifier = Modifier.padding(contentPadding),
      verticalAlignment = Alignment.CenterVertically,
      content = content,
    )
  }
}

/**
 * Translucent glass icon button.
 */
@Composable
fun GlassIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalGlassPalette.current
  Surface(
    onClick = onClick,
    modifier = modifier,
    shape = CircleShape,
    color = glass.glassSurfaceStrong.copy(alpha = if (glass.isDark) 0.65f else 0.62f),
    border = BorderStroke(1.dp, glass.glassBorderTop),
  ) {
    Box(
      modifier = Modifier.padding(10.dp),
      contentAlignment = Alignment.Center,
      content = content,
    )
  }
}
