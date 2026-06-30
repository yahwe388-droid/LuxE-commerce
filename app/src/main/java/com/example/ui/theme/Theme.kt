package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = LuxeGold,
    onPrimary = LuxeBlack,
    primaryContainer = LuxeGoldDark,
    onPrimaryContainer = LuxeWhite,
    secondary = LuxeWhite,
    onSecondary = LuxeBlack,
    secondaryContainer = LuxeMediumGray,
    onSecondaryContainer = LuxeLightGray,
    background = LuxeBackgroundDark,
    onBackground = LuxeWhite,
    surface = LuxeDarkGray,
    onSurface = LuxeWhite,
    surfaceVariant = LuxeMediumGray,
    onSurfaceVariant = LuxeLightGray,
    error = LuxeError,
    onError = LuxeWhite
)

private val LightColorScheme = lightColorScheme(
    primary = LuxeBlack,
    onPrimary = LuxeWhite,
    primaryContainer = LuxeMediumGray,
    onPrimaryContainer = LuxeWhite,
    secondary = LuxeGold,
    onSecondary = LuxeBlack,
    secondaryContainer = LuxeLightGray,
    onSecondaryContainer = LuxeBlack,
    background = LuxeBackgroundLight,
    onBackground = LuxeBlack,
    surface = LuxeWhite,
    onSurface = LuxeBlack,
    surfaceVariant = LuxeLightGray,
    onSurfaceVariant = LuxeBlack,
    error = LuxeError,
    onError = LuxeWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We force our beautiful luxury theme to maintain the exclusive brand identity
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
