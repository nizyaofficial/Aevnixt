package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = AevnixtTeal,
    onPrimary = LuxePitchBlack,
    primaryContainer = AevnixtPurple,
    secondary = AevnixtPink,
    background = LuxePitchBlack,
    surface = LuxeDarkGrey,
    surfaceVariant = LuxeCardSurface,
    onBackground = LuxeCardSurfaceLight,
    onSurface = LuxeCardSurfaceLight,
    tertiary = AevnixtGold
)

private val LightColorScheme = lightColorScheme(
    primary = AevnixtPurple,
    onPrimary = LuxeCardSurfaceLight,
    primaryContainer = Purple80,
    secondary = AevnixtTeal,
    background = LuxeCardSurfaceLight,
    surface = Color(0xFFF2F4F8),
    surfaceVariant = Color(0xFFE2E6F0),
    onBackground = LuxePitchBlack,
    onSurface = LuxePitchBlack,
    tertiary = AevnixtGoldDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to true as per premium design specifications
    dynamicColor: Boolean = false, // Set false to ensure branding is strictly applied
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
