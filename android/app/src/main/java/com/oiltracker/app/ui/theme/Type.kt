package com.oiltracker.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.oiltracker.app.R

val ArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight
): TextStyle = TextStyle(
    fontFamily = ArabicFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp
)

val AppTypography = Typography(
    displayLarge = style(34, 44, FontWeight.Bold),
    headlineMedium = style(22, 32, FontWeight.SemiBold),
    titleMedium = style(17, 26, FontWeight.SemiBold),
    bodyLarge = style(17, 28, FontWeight.Normal),
    bodyMedium = style(15, 24, FontWeight.Normal),
    labelMedium = style(13, 20, FontWeight.Medium),
    labelSmall = style(11, 16, FontWeight.Medium)
)

val NumberTextStyle = TextStyle(
    fontFamily = ArabicFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 34.sp,
    lineHeight = 42.sp,
    letterSpacing = 0.sp,
    fontFeatureSettings = "tnum"
)
