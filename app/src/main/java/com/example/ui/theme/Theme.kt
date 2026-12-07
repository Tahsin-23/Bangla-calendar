package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode

@Immutable
data class GlassPalette(
  val isDark: Boolean,
  val backgroundBase: Color,
  val orbLavender: Color,
  val orbMistyBlue: Color,
  val orbBlushPink: Color,
  val orbPeriwinkle: Color,
  val glassSurface: Color,
  val glassSurfaceStrong: Color,
  val glassSurfaceSubtle: Color,
  val glassBorderTop: Color,
  val glassBorderBottom: Color,
  val accentPrimary: Color,
  val accentSoft: Color,
  val weekendAccent: Color,
  val nationalAccent: Color,
  val nationalContainer: Color,
  val religiousAccent: Color,
  val religiousContainer: Color,
  val festivalAccent: Color,
  val festivalContainer: Color,
  val warningAccent: Color,
  val warningContainer: Color,
)

private val LightGlassPalette = GlassPalette(
  isDark = false,
  backgroundBase = LightBgBase,
  orbLavender = SoftLavender,
  orbMistyBlue = MistyBlue,
  orbBlushPink = BlushPink,
  orbPeriwinkle = SoftPeriwinkle,
  glassSurface = LightSurfaceGlass,
  glassSurfaceStrong = LightSurfaceGlassStrong,
  glassSurfaceSubtle = LightSurfaceGlassSubtle,
  glassBorderTop = LightGlassBorderTop,
  glassBorderBottom = LightGlassBorderBottom,
  accentPrimary = DeepVioletAccent,
  accentSoft = DeepVioletContainer,
  weekendAccent = WeekendAccentLight,
  nationalAccent = NationalAccentLight,
  nationalContainer = NationalContainerLight,
  religiousAccent = ReligiousAccentLight,
  religiousContainer = ReligiousContainerLight,
  festivalAccent = FestivalAccentLight,
  festivalContainer = FestivalContainerLight,
  warningAccent = WarningAmberLight,
  warningContainer = WarningAmberBgLight,
)

private val DarkGlassPalette = GlassPalette(
  isDark = true,
  backgroundBase = DarkBgBase,
  orbLavender = DarkTwilightLavender,
  orbMistyBlue = DarkMistyBlue,
  orbBlushPink = DarkBlushOrchid,
  orbPeriwinkle = Color(0xFF282F5E),
  glassSurface = DarkSurfaceGlass,
  glassSurfaceStrong = DarkSurfaceGlassStrong,
  glassSurfaceSubtle = DarkSurfaceGlassSubtle,
  glassBorderTop = DarkGlassBorderTop,
  glassBorderBottom = DarkGlassBorderBottom,
  accentPrimary = LuminousVioletAccent,
  accentSoft = LuminousVioletContainer,
  weekendAccent = WeekendAccentDark,
  nationalAccent = NationalAccentDark,
  nationalContainer = NationalContainerDark,
  religiousAccent = ReligiousAccentDark,
  religiousContainer = ReligiousContainerDark,
  festivalAccent = FestivalAccentDark,
  festivalContainer = FestivalContainerDark,
  warningAccent = WarningAmberDark,
  warningContainer = WarningAmberBgDark,
)

val LocalGlassPalette = staticCompositionLocalOf { LightGlassPalette }

private val LightColorScheme = lightColorScheme(
  primary = DeepVioletAccent,
  onPrimary = Color.White,
  primaryContainer = DeepVioletContainer,
  onPrimaryContainer = DeepVioletOnContainer,
  secondary = Color(0xFF6B5B95),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFEDE7FB),
  onSecondaryContainer = SoftIndigoInk,
  tertiary = FestivalAccentLight,
  onTertiary = Color.White,
  tertiaryContainer = BlushPink,
  onTertiaryContainer = Color(0xFF4A102D),
  background = LightBgBase,
  onBackground = SoftIndigoInk,
  surface = LightSurfaceGlass,
  onSurface = SoftIndigoInk,
  surfaceVariant = SoftLavender,
  onSurfaceVariant = MutedPlumText,
  outline = SubtleLavenderOutline,
  outlineVariant = Color(0x45B3A4E3),
  error = Color(0xFFDC2626),
  onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
  primary = LuminousVioletAccent,
  onPrimary = Color(0xFF1E1047),
  primaryContainer = LuminousVioletContainer,
  onPrimaryContainer = LuminousVioletOnContainer,
  secondary = Color(0xFFB4A7E8),
  onSecondary = Color(0xFF211847),
  secondaryContainer = Color(0xFF2E2654),
  onSecondaryContainer = DarkInkPrimary,
  tertiary = FestivalAccentDark,
  onTertiary = Color(0xFF4B0C2B),
  tertiaryContainer = DarkBlushOrchid,
  onTertiaryContainer = Color(0xFFFFD8EC),
  background = DarkBgBase,
  onBackground = DarkInkPrimary,
  surface = DarkSurfaceGlass,
  onSurface = DarkInkPrimary,
  surfaceVariant = DarkTwilightLavender,
  onSurfaceVariant = DarkInkSecondary,
  outline = DarkSubtleOutline,
  outlineVariant = Color(0x389D8EE0),
  error = Color(0xFFFCA5A5),
  onError = Color(0xFF450A0A),
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(26.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun BanglaCalendarTheme(
  themeMode: ThemeMode = ThemeMode.LIGHT,
  language: AppLanguage = AppLanguage.BANGLA,
  content: @Composable () -> Unit,
) {
  val isDark = when (themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
  }

  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
  val glassPalette = if (isDark) DarkGlassPalette else LightGlassPalette
  val typography = createAppTypography(language)

  CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = AppShapes,
      content = content,
    )
  }
}
