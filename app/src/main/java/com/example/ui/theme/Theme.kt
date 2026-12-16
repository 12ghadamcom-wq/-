package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = PersianTeal,
    onPrimary = Color.White,
    primaryContainer = PersianTealContainer,
    onPrimaryContainer = OnPersianTealContainer,
    secondary = TerracottaGold,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = SaffronAmber,
    onTertiary = InkDark,
    tertiaryContainer = SaffronContainer,
    onTertiaryContainer = InkDark,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentBg,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = ParchmentCardWarm,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = Color(0xFFEEE6D7),
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant,
    error = ScoreLowColor,
    onError = Color.White,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = NightTeal,
    onPrimary = Color(0xFF032826),
    primaryContainer = NightTealContainer,
    onPrimaryContainer = NightOnTealContainer,
    secondary = NightTerracotta,
    onSecondary = Color(0xFF3A1A05),
    secondaryContainer = NightTerracottaContainer,
    onSecondaryContainer = Color(0xFFFCDCC4),
    tertiary = SaffronAmber,
    onTertiary = InkDark,
    background = NightBg,
    onBackground = NightInk,
    surface = NightBg,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = NightSurface,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightCard,
    surfaceContainerHigh = Color(0xFF2B3535),
    outline = NightOutline,
    outlineVariant = Color(0xFF2B3535),
    error = Color(0xFFE97E75),
    onError = Color(0xFF420D09),
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun NamehTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
