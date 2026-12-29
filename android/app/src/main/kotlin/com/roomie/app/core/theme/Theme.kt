package com.roomie.app.core.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
  primary = TerracottaPrimary,
  onPrimary = OnTerracottaPrimary,
  primaryContainer = TerracottaPrimaryContainer,
  onPrimaryContainer = OnTerracottaPrimaryContainer,
  secondary = ForestTealSecondary,
  onSecondary = OnForestTealSecondary,
  secondaryContainer = ForestTealSecondaryContainer,
  onSecondaryContainer = OnForestTealSecondaryContainer,
  tertiary = PlumTertiary,
  onTertiary = OnPlumTertiary,
  tertiaryContainer = PlumTertiaryContainer,
  onTertiaryContainer = OnPlumTertiaryContainer,
  background = AlabasterBackground,
  onBackground = InkOnSurface,
  surface = AlabasterBackground,
  onSurface = InkOnSurface,
  surfaceVariant = SurfaceContainerLight,
  onSurfaceVariant = WarmGrayOnSurfaceVariant,
  surfaceContainerLowest = SurfaceLowestLight,
  surfaceContainerLow = SurfaceLowLight,
  surfaceContainer = SurfaceContainerLight,
  surfaceContainerHigh = SurfaceHighLight,
  surfaceContainerHighest = SurfaceHighestLight,
  outline = OutlineLight,
  outlineVariant = OutlineVariantLight,
  error = ErrorLight,
  onError = OnErrorLight,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = TerracottaPrimaryDark,
  onPrimary = OnTerracottaPrimaryDark,
  primaryContainer = TerracottaPrimaryContainerDark,
  onPrimaryContainer = OnTerracottaPrimaryContainerDark,
  secondary = ForestTealSecondaryDark,
  onSecondary = OnForestTealSecondaryDark,
  secondaryContainer = ForestTealSecondaryContainerDark,
  onSecondaryContainer = OnForestTealSecondaryContainerDark,
  tertiary = PlumTertiaryDark,
  onTertiary = OnPlumTertiaryDark,
  tertiaryContainer = PlumTertiaryContainerDark,
  onTertiaryContainer = OnPlumTertiaryContainerDark,
  background = CharcoalBackgroundDark,
  onBackground = OffWhiteOnSurfaceDark,
  surface = CharcoalBackgroundDark,
  onSurface = OffWhiteOnSurfaceDark,
  surfaceVariant = SurfaceContainerDark,
  onSurfaceVariant = WarmMutedOnSurfaceVariantDark,
  surfaceContainerLowest = SurfaceLowestDark,
  surfaceContainerLow = SurfaceLowDark,
  surfaceContainer = SurfaceContainerDark,
  surfaceContainerHigh = SurfaceHighDark,
  surfaceContainerHighest = SurfaceHighestDark,
  outline = OutlineDark,
  outlineVariant = OutlineVariantDark,
  error = ErrorDark,
  onError = OnErrorDark,
  errorContainer = ErrorContainerDark,
  onErrorContainer = OnErrorContainerDark,
)

val RoomieShapes = Shapes(
  extraSmall = RoundedCornerShape(10.dp),
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(26.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

object RoomieTheme {
  val extendedColors: RoomieExtendedColors
    @Composable get() = LocalRoomieColors.current
}

@Composable
fun RoomieTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extended = if (darkTheme) DarkRoomieExtendedColors else LightRoomieExtendedColors
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !darkTheme
      controller.isAppearanceLightNavigationBars = !darkTheme
    }
  }

  CompositionLocalProvider(LocalRoomieColors provides extended) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = RoomieTypography,
      shapes = RoomieShapes,
      content = content,
    )
  }
}
