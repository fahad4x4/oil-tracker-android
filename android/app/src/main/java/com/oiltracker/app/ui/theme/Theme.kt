package com.oiltracker.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.oiltracker.app.data.prefs.ThemeMode

private val LightColors = lightColorScheme(
    primary = IOSBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF003A75),
    secondary = IOSGreen,
    onSecondary = Color.White,
    background = IOSBackground,
    onBackground = IOSLabel,
    surface = IOSCard,
    onSurface = IOSLabel,
    surfaceVariant = IOSCardElevated,
    onSurfaceVariant = IOSSecondaryText,
    surfaceContainerLowest = IOSSurfaceContainerLowest,
    surfaceContainerLow = IOSSurfaceContainerLow,
    surfaceContainer = IOSSurfaceContainer,
    surfaceContainerHigh = IOSSurfaceContainerHigh,
    surfaceContainerHighest = IOSSurfaceContainerHighest,
    outline = IOSSeparator,
    outlineVariant = IOSSeparator,
    error = IOSRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = IOSBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF003A75),
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = IOSGreen,
    onSecondary = Color.White,
    background = IOSDarkBackground,
    onBackground = Color.White,
    surface = IOSDarkCard,
    onSurface = Color.White,
    surfaceVariant = IOSDarkElevated,
    onSurfaceVariant = IOSDarkSecondaryText,
    surfaceContainerLowest = IOSDarkSurfaceContainerLowest,
    surfaceContainerLow = IOSDarkSurfaceContainerLow,
    surfaceContainer = IOSDarkSurfaceContainer,
    surfaceContainerHigh = IOSDarkSurfaceContainerHigh,
    surfaceContainerHighest = IOSDarkSurfaceContainerHighest,
    outline = IOSDarkSeparator,
    outlineVariant = IOSDarkSeparator,
    error = IOSRed,
    onError = Color.White
)

@Composable
fun OilTrackerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
