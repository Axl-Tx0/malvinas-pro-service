package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MalvinasDarkColorScheme =
  darkColorScheme(
    primary = ArgCelesteBright,
    onPrimary = DarkTextOnCyan,
    primaryContainer = ArgCelesteContainerDark,
    onPrimaryContainer = ArgCelesteContainerLight,
    secondary = ArgSolGold,
    onSecondary = DarkTextOnGold,
    secondaryContainer = ArgSolContainerDark,
    onSecondaryContainer = Color(0xFFFFF2C2),
    tertiary = EmeraldIncome,
    onTertiary = Color(0xFF022014),
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = EmeraldContainerLight,
    error = CoralExpense,
    onError = Color.White,
    errorContainer = CoralContainerDark,
    onErrorContainer = Color(0xFFFFD6DC),
    background = ArgNightBg,
    onBackground = DarkTextPrimary,
    surface = ArgNightSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ArgNightSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = ArgNightBgDeep,
    surfaceContainerLow = NavChromeBg,
    surfaceContainer = ArgNightSurface,
    surfaceContainerHigh = ArgNightSurfaceElevated,
    surfaceContainerHighest = ArgNightSurfaceVariant,
    outline = ArgNightBorder,
    outlineVariant = ArgNightOutlineVariant,
  )

val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun MalvinasProTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
      }
    }
  }

  MaterialTheme(
    colorScheme = MalvinasDarkColorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
