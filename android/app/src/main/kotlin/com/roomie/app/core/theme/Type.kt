package com.roomie.app.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.roomie.app.R

object RoomieFonts {
  val Display = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
  )

  val Body = FontFamily(
    Font(R.font.dm_sans_regular, FontWeight.Normal),
    Font(R.font.dm_sans_medium, FontWeight.Medium),
    Font(R.font.dm_sans_semibold, FontWeight.SemiBold),
    Font(R.font.dm_sans_bold, FontWeight.Bold),
  )

  val EditorialSerif = FontFamily(
    Font(R.font.instrument_serif_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
  )
}

val RoomieTypography = Typography(
  displayLarge = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 42.sp,
    lineHeight = 46.sp,
    letterSpacing = (-1.1).sp,
    fontFeatureSettings = "tnum",
  ),
  displayMedium = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 36.sp,
    lineHeight = 40.sp,
    letterSpacing = (-0.9).sp,
    fontFeatureSettings = "tnum",
  ),
  displaySmall = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 30.sp,
    lineHeight = 35.sp,
    letterSpacing = (-0.7).sp,
    fontFeatureSettings = "tnum",
  ),
  headlineLarge = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.Bold,
    fontSize = 27.sp,
    lineHeight = 33.sp,
    letterSpacing = (-0.5).sp,
    fontFeatureSettings = "tnum",
  ),
  headlineMedium = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.Bold,
    fontSize = 23.sp,
    lineHeight = 29.sp,
    letterSpacing = (-0.4).sp,
    fontFeatureSettings = "tnum",
  ),
  headlineSmall = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    lineHeight = 25.sp,
    letterSpacing = (-0.3).sp,
  ),
  titleLarge = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 23.sp,
    letterSpacing = (-0.2).sp,
    fontFeatureSettings = "tnum",
  ),
  titleMedium = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    letterSpacing = (-0.1).sp,
    fontFeatureSettings = "tnum",
  ),
  titleSmall = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 19.sp,
    letterSpacing = 0.sp,
  ),
  bodyLarge = TextStyle(
    fontFamily = RoomieFonts.Body,
    fontWeight = FontWeight.Normal,
    fontSize = 15.5.sp,
    lineHeight = 23.sp,
  ),
  bodyMedium = TextStyle(
    fontFamily = RoomieFonts.Body,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
  ),
  bodySmall = TextStyle(
    fontFamily = RoomieFonts.Body,
    fontWeight = FontWeight.Normal,
    fontSize = 12.5.sp,
    lineHeight = 17.sp,
  ),
  labelLarge = TextStyle(
    fontFamily = RoomieFonts.Display,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.sp,
    fontFeatureSettings = "tnum",
  ),
  labelMedium = TextStyle(
    fontFamily = RoomieFonts.Body,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.15.sp,
    fontFeatureSettings = "tnum",
  ),
  labelSmall = TextStyle(
    fontFamily = RoomieFonts.Body,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.25.sp,
    fontFeatureSettings = "tnum",
  ),
)
