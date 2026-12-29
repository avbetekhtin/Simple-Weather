package com.example.weather.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlue80,
    secondary = SkyGrey80,
    tertiary = SunYellow80
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors.AccentBlue,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = AppColors.AccentTeal,
    tertiary = AppColors.AccentOrange,
    background = AppColors.TodayMiddle,
    onBackground = AppColors.TextDark,
    surface = AppColors.CardLight,
    onSurface = AppColors.TextDark,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEAF5FF),
    onSurfaceVariant = AppColors.TextDarkSecondary
)

@Composable
fun WeatherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
