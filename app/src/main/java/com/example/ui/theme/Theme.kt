package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = NavyBlue,
    onPrimary = Color.White,
    primaryContainer = LightNavy,
    onPrimaryContainer = Color.White,
    secondary = LuxuryGold,
    onSecondary = DarkSlate,
    secondaryContainer = SoftGold,
    onSecondaryContainer = DarkSlate,
    tertiary = AccentGold,
    onTertiary = Color.White,
    background = SoftWhite,
    onBackground = DarkSlate,
    surface = Color.White,
    onSurface = DarkSlate,
    surfaceVariant = LightGray,
    onSurfaceVariant = GrayText,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = LightNavy,
    onPrimary = Color.White,
    primaryContainer = NavyBlue,
    onPrimaryContainer = Color.White,
    secondary = LuxuryGold,
    onSecondary = DarkSlate,
    secondaryContainer = SoftGold,
    onSecondaryContainer = DarkSlate,
    tertiary = AccentGold,
    onTertiary = Color.White,
    background = DarkSlate,
    onBackground = SoftWhite,
    surface = Color(0xFF1F2937),
    onSurface = SoftWhite,
    surfaceVariant = Color(0xFF374151),
    onSurfaceVariant = LightGray,
    error = Color(0xFFEF4444),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep exact Navy & Gold colors for the luxury brand experience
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
