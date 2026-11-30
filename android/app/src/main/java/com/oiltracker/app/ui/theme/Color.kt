package com.oiltracker.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val IOSBlue = Color(0xFF007AFF)
val IOSBlueDark = Color(0xFF0A84FF)
val IOSGreen = Color(0xFF34C759)
val IOSOrange = Color(0xFFFF9500)
val IOSRed = Color(0xFFFF3B30)

val IOSBackground = Color(0xFFF2F2F7)
val IOSCard = Color(0xFFFFFFFF)
val IOSCardElevated = Color(0xFFF7F7FA)
val IOSSeparator = Color(0xFFE5E5EA)
val IOSSecondaryText = Color(0xFF6C6C70)
val IOSLabel = Color(0xFF1C1C1E)

// Neutral Material 3 surface-container steps.
// Without these, components such as DatePicker fall back to the baseline
// purple-tinted palette and look foreign inside this app.
val IOSSurfaceContainerLowest = Color(0xFFFFFFFF)
val IOSSurfaceContainerLow = Color(0xFFF7F7FA)
val IOSSurfaceContainer = Color(0xFFF2F2F7)
val IOSSurfaceContainerHigh = Color(0xFFFFFFFF)
val IOSSurfaceContainerHighest = Color(0xFFEDEDF2)

val IOSDarkBackground = Color(0xFF000000)
val IOSDarkCard = Color(0xFF1C1C1E)
val IOSDarkElevated = Color(0xFF2C2C2E)
val IOSDarkSeparator = Color(0xFF38383A)
val IOSDarkSecondaryText = Color(0xFFA1A1A6)

val IOSDarkSurfaceContainerLowest = Color(0xFF000000)
val IOSDarkSurfaceContainerLow = Color(0xFF1C1C1E)
val IOSDarkSurfaceContainer = Color(0xFF1C1C1E)
val IOSDarkSurfaceContainerHigh = Color(0xFF2C2C2E)
val IOSDarkSurfaceContainerHighest = Color(0xFF3A3A3C)

val HeroGradientStart = Color(0xFF0A84FF)
val HeroGradientEnd = Color(0xFF0040A8)

data class ExtendedColors(
    val card: Color,
    val elevated: Color,
    val separator: Color,
    val secondaryText: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val blueSoft: Color
)

val LightExtendedColors = ExtendedColors(
    card = IOSCard,
    elevated = IOSCardElevated,
    separator = IOSSeparator,
    secondaryText = IOSSecondaryText,
    success = IOSGreen,
    warning = IOSOrange,
    danger = IOSRed,
    blueSoft = IOSBlue.copy(alpha = 0.10f)
)

val DarkExtendedColors = ExtendedColors(
    card = IOSDarkCard,
    elevated = IOSDarkElevated,
    separator = IOSDarkSeparator,
    secondaryText = IOSDarkSecondaryText,
    success = IOSGreen,
    warning = IOSOrange,
    danger = IOSRed,
    blueSoft = IOSBlueDark.copy(alpha = 0.18f)
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
