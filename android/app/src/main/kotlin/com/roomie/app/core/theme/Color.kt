package com.roomie.app.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Editorial Porcelain (Light) — Warm Limestone + Sunset Coral + Deep Forest Emerald
val TerracottaPrimary = Color(0xFFD94426) // WCAG AA >= 4.6:1 with White
val OnTerracottaPrimary = Color(0xFFFFFFFF)
val TerracottaPrimaryContainer = Color(0xFFFFE1D8)
val OnTerracottaPrimaryContainer = Color(0xFF420B00)

val ForestTealSecondary = Color(0xFF0B6E5B)
val OnForestTealSecondary = Color(0xFFFFFFFF)
val ForestTealSecondaryContainer = Color(0xFFD1F5EB)
val OnForestTealSecondaryContainer = Color(0xFF022921)

val PlumTertiary = Color(0xFF6B4F78)
val OnPlumTertiary = Color(0xFFFFFFFF)
val PlumTertiaryContainer = Color(0xFFF4DCFF)
val OnPlumTertiaryContainer = Color(0xFF281233)

val AlabasterBackground = Color(0xFFF6F3EE)
val InkOnSurface = Color(0xFF141210)
val WarmGrayOnSurfaceVariant = Color(0xFF615B54)
val SurfaceLowestLight = Color(0xFFFFFFFF)
val SurfaceLowLight = Color(0xFFF0ECE4)
val SurfaceContainerLight = Color(0xFFE9E3D9)
val SurfaceHighLight = Color(0xFFE1DAD0)
val SurfaceHighestLight = Color(0xFFD7CFC4)
val OutlineLight = Color(0xFF837B73)
val OutlineVariantLight = Color(0xFFE3DDD3)

val ErrorLight = Color(0xFFC21E24)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// Obsidian Club (Dark) — CRED-Inspired Deep Layered Graphite (never flat #000000)
val TerracottaPrimaryDark = Color(0xFFFF7A5C) // High contrast with deep espresso ink
val OnTerracottaPrimaryDark = Color(0xFF2C0800)
val TerracottaPrimaryContainerDark = Color(0xFF5C1B0D)
val OnTerracottaPrimaryContainerDark = Color(0xFFFFDDD4)

val ForestTealSecondaryDark = Color(0xFF4CE0B9)
val OnForestTealSecondaryDark = Color(0xFF002E24)
val ForestTealSecondaryContainerDark = Color(0xFF0A473A)
val OnForestTealSecondaryContainerDark = Color(0xFFC5F9EB)

val PlumTertiaryDark = Color(0xFFDABBE8)
val OnPlumTertiaryDark = Color(0xFF3A1F47)
val PlumTertiaryContainerDark = Color(0xFF4F345C)
val OnPlumTertiaryContainerDark = Color(0xFFF5DFFF)

val CharcoalBackgroundDark = Color(0xFF0D0E12)
val OffWhiteOnSurfaceDark = Color(0xFFF5F2EC)
val WarmMutedOnSurfaceVariantDark = Color(0xFFA39D94)
val SurfaceLowestDark = Color(0xFF191C22)
val SurfaceLowDark = Color(0xFF14161B)
val SurfaceContainerDark = Color(0xFF1E222A)
val SurfaceHighDark = Color(0xFF262B35)
val SurfaceHighestDark = Color(0xFF303642)
val OutlineDark = Color(0xFF7B7771)
val OutlineVariantDark = Color(0xFF2A2F3A)

val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF7D1116)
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
  // Editorial v2 Surface & Accent Tokens
  val bezelOuter: Color,
  val cardCore: Color,
  val hairlineBorder: Color,
  val coralAccent: Color,
  val coralAccentBright: Color,
  val emeraldAccent: Color,
  val navIslandBg: Color,
  val navIslandBorder: Color,
  val navIslandActivePill: Color,
  val navIslandActiveContent: Color,
  val navIslandInactiveContent: Color,
  val obsidianSurface: Color,
  val obsidianSurfaceElevated: Color,
  val obsidianInk: Color,
  val obsidianMuted: Color,
  val scrimDark: Color,
)

val LightRoomieExtendedColors = RoomieExtendedColors(
  matchHighContainer = Color(0xFFD7F7E8),
  onMatchHighContainer = Color(0xFF065F46),
  matchMediumContainer = Color(0xFFFEF0C7),
  onMatchMediumContainer = Color(0xFF93370D),
  matchLowContainer = Color(0xFFFEE4E2),
  onMatchLowContainer = Color(0xFF912018),
  verifiedContainer = Color(0xFFDCF2FF),
  onVerifiedContainer = Color(0xFF075985),
  warningContainer = Color(0xFFFFF8E5),
  onWarningContainer = Color(0xFF8A4B08),
  bezelOuter = Color(0xFFECE6DD),
  cardCore = Color(0xFFFFFFFF),
  hairlineBorder = Color(0x14141210),
  coralAccent = Color(0xFFD94426),
  coralAccentBright = Color(0xFFF26A46),
  emeraldAccent = Color(0xFF0B6E5B),
  navIslandBg = Color(0xF2171615),
  navIslandBorder = Color(0x1FFFFFFF),
  navIslandActivePill = Color(0xFF2D2A27),
  navIslandActiveContent = Color(0xFFFFFFFF),
  navIslandInactiveContent = Color(0xFF9E9890),
  obsidianSurface = Color(0xFF15171C),
  obsidianSurfaceElevated = Color(0xFF1E222A),
  obsidianInk = Color(0xFFF7F4EE),
  obsidianMuted = Color(0xFFA9A39A),
  scrimDark = Color(0xFF0D0C0B),
)

val DarkRoomieExtendedColors = RoomieExtendedColors(
  matchHighContainer = Color(0xFF0D3326),
  onMatchHighContainer = Color(0xFF6EE7B7),
  matchMediumContainer = Color(0xFF3A270B),
  onMatchMediumContainer = Color(0xFFFCD34D),
  matchLowContainer = Color(0xFF3E1618),
  onMatchLowContainer = Color(0xFFFCA5A5),
  verifiedContainer = Color(0xFF0E2C42),
  onVerifiedContainer = Color(0xFF7DD3FC),
  warningContainer = Color(0xFF33240B),
  onWarningContainer = Color(0xFFFDE68A),
  bezelOuter = Color(0xFF13151B),
  cardCore = Color(0xFF1B1F27),
  hairlineBorder = Color(0x18FFFFFF),
  coralAccent = Color(0xFFFF7A5C),
  coralAccentBright = Color(0xFFFF967D),
  emeraldAccent = Color(0xFF34D399),
  navIslandBg = Color(0xF5191C24),
  navIslandBorder = Color(0x22FFFFFF),
  navIslandActivePill = Color(0xFF2C313E),
  navIslandActiveContent = Color(0xFFFFFFFF),
  navIslandInactiveContent = Color(0xFF8C8985),
  obsidianSurface = Color(0xFF141821),
  obsidianSurfaceElevated = Color(0xFF1F2533),
  obsidianInk = Color(0xFFF5F2EC),
  obsidianMuted = Color(0xFF9F9A92),
  scrimDark = Color(0xFF07080A),
)

val LocalRoomieColors = staticCompositionLocalOf { LightRoomieExtendedColors }
