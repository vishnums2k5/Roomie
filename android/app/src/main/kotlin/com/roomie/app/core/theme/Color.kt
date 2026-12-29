package com.roomie.app.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand Light Palette — Warm Terracotta + Deep Forest Teal + Warm Alabaster
val TerracottaPrimary = Color(0xFFD14D34)
val OnTerracottaPrimary = Color(0xFFFFFFFF)
val TerracottaPrimaryContainer = Color(0xFFFFDAD2)
val OnTerracottaPrimaryContainer = Color(0xFF3D0900)

val ForestTealSecondary = Color(0xFF0F6B5B)
val OnForestTealSecondary = Color(0xFFFFFFFF)
val ForestTealSecondaryContainer = Color(0xFFC7F2E8)
val OnForestTealSecondaryContainer = Color(0xFF00201A)

val PlumTertiary = Color(0xFF6E5676)
val OnPlumTertiary = Color(0xFFFFFFFF)
val PlumTertiaryContainer = Color(0xFFF7D8FF)
val OnPlumTertiaryContainer = Color(0xFF271430)

val AlabasterBackground = Color(0xFFFAF8F5)
val InkOnSurface = Color(0xFF1C1B1A)
val WarmGrayOnSurfaceVariant = Color(0xFF57534E)
val SurfaceLowestLight = Color(0xFFFFFFFF)
val SurfaceLowLight = Color(0xFFF4F0EA)
val SurfaceContainerLight = Color(0xFFEEE9E1)
val SurfaceHighLight = Color(0xFFE7E1D7)
val SurfaceHighestLight = Color(0xFFDFD8CE)
val OutlineLight = Color(0xFF857E77)
val OutlineVariantLight = Color(0xFFDFD8CE)

val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// Brand Dark Palette — Tonal Slate Charcoal (never pure #000000)
val TerracottaPrimaryDark = Color(0xFFFFB4A4)
val OnTerracottaPrimaryDark = Color(0xFF651506)
val TerracottaPrimaryContainerDark = Color(0xFF912A17)
val OnTerracottaPrimaryContainerDark = Color(0xFFFFDAD2)

val ForestTealSecondaryDark = Color(0xFF84D6C5)
val OnForestTealSecondaryDark = Color(0xFF00382F)
val ForestTealSecondaryContainerDark = Color(0xFF005144)
val OnForestTealSecondaryContainerDark = Color(0xFFC7F2E8)

val PlumTertiaryDark = Color(0xFFDABCE2)
val OnPlumTertiaryDark = Color(0xFF3D2846)
val PlumTertiaryContainerDark = Color(0xFF553F5D)
val OnPlumTertiaryContainerDark = Color(0xFFF7D8FF)

val CharcoalBackgroundDark = Color(0xFF131416)
val OffWhiteOnSurfaceDark = Color(0xFFF2EFEA)
val WarmMutedOnSurfaceVariantDark = Color(0xFFB7B1A8)
val SurfaceLowestDark = Color(0xFF0E0F11)
val SurfaceLowDark = Color(0xFF1B1D20)
val SurfaceContainerDark = Color(0xFF212428)
val SurfaceHighDark = Color(0xFF2B2E33)
val SurfaceHighestDark = Color(0xFF363A40)
val OutlineDark = Color(0xFF8E8880)
val OutlineVariantDark = Color(0xFF3A3D42)

val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

@Immutable
data class RoomieExtendedColors(
  val matchHighContainer: Color,
  val onMatchHighContainer: Color,
  val matchMediumContainer: Color,
  val onMatchMediumContainer: Color,
  val matchLowContainer: Color,
  val onMatchLowContainer: Color,
  val verifiedContainer: Color,
  val onVerifiedContainer: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
)

val LightRoomieExtendedColors = RoomieExtendedColors(
  matchHighContainer = Color(0xFFDCFCE7),
  onMatchHighContainer = Color(0xFF166534),
  matchMediumContainer = Color(0xFFFEF3C7),
  onMatchMediumContainer = Color(0xFF92400E),
  matchLowContainer = Color(0xFFFEE2E2),
  onMatchLowContainer = Color(0xFF991B1B),
  verifiedContainer = Color(0xFFE0F2FE),
  onVerifiedContainer = Color(0xFF075985),
  warningContainer = Color(0xFFFFFBEB),
  onWarningContainer = Color(0xFF92400E),
)

val DarkRoomieExtendedColors = RoomieExtendedColors(
  matchHighContainer = Color(0xFF123624),
  onMatchHighContainer = Color(0xFF86EFAC),
  matchMediumContainer = Color(0xFF3A2B0E),
  onMatchMediumContainer = Color(0xFFFCD34D),
  matchLowContainer = Color(0xFF3B1818),
  onMatchLowContainer = Color(0xFFFCA5A5),
  verifiedContainer = Color(0xFF122E44),
  onVerifiedContainer = Color(0xFF7DD3FC),
  warningContainer = Color(0xFF33260D),
  onWarningContainer = Color(0xFFFDE68A),
)

val LocalRoomieColors = staticCompositionLocalOf { LightRoomieExtendedColors }
