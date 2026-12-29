// AppColors.kt
package com.example.weather.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.weather.data.WeatherIcon

object AppColors {
    val TodayTop = Color(0xFFD9ECFF)
    val TodayMiddle = Color(0xFFEAF5FB)
    val TodayBottom = Color(0xFFFFF2D5)

    val WeekTop = Color(0xFFD7EAFF)
    val WeekBottom = Color(0xFFF8FBFF)

    val ForecastTop = Color(0xFF0E1733)
    val ForecastMiddle = Color(0xFF1E2A5A)
    val ForecastBottom = Color(0xFF6A4FA3)

    val TextDark = Color(0xFF172D48)
    val TextDarkSecondary = Color(0xFF586E83)
    val TextDarkTertiary = Color(0xFF8A97AA)

    val TextLight = Color.White
    val TextLightSecondary = Color.White.copy(alpha = 0.78f)
    val TextLightTertiary = Color.White.copy(alpha = 0.58f)

    val CardLight = Color(0xFFFDFEFF)
    val CardLightBorder = Color.White.copy(alpha = 0.90f)

    val CardDark = Color.White.copy(alpha = 0.08f)
    val CardDarkBorder = Color.White.copy(alpha = 0.12f)

    val AccentBlue = Color(0xFF2F80ED)
    val AccentSky = Color(0xFF4AA8FF)
    val AccentTeal = Color(0xFF17B8A6)
    val AccentPurple = Color(0xFF8B6CE0)
    val AccentGreen = Color(0xFF27AE60)
    val AccentOrange = Color(0xFFFF9F43)

    val SunCore = Color(0xFFFFD46B)
    val SunHighlight = Color(0xFFFFF3C4)
    val SunShadow = Color(0xFFFFA92E)

    val CloudTop = Color(0xFFFFFFFF)
    val CloudBottom = Color(0xFFB7CBE4)
    val CloudDarkTop = Color(0xFFD6E4F5)
    val CloudDarkBottom = Color(0xFF8FABD1)
    val RainDrop = Color(0xFF3F9BFF)

    // Legacy compatibility
    val SunnyGradientTop = TodayTop
    val SunnyGradientBottom = TodayBottom
    val CloudyGradientTop = WeekTop
    val CloudyGradientBottom = WeekBottom
    val RainyGradientTop = ForecastTop
    val RainyGradientBottom = ForecastBottom

    val GlassCardBg = CardLight
    val GlassCardBorder = CardLightBorder

    val TextPrimary = TextDark
    val TextSecondary = TextDarkSecondary
    val TextTertiary = TextDarkTertiary

    val SunIcon = SunCore
    val SunCloudIcon = SunCore
    val CloudIcon = CloudBottom
    val RainIcon = RainDrop
}

fun weatherGradient(icon: WeatherIcon): Pair<Color, Color> = when (icon) {
    WeatherIcon.SUN -> AppColors.TodayTop to AppColors.TodayBottom
    WeatherIcon.SUN_CLOUD -> Color(0xFF6BA3D0) to Color(0xFFF5AF78)
    WeatherIcon.CLOUD -> AppColors.WeekTop to AppColors.WeekBottom
    WeatherIcon.RAIN -> AppColors.ForecastTop to AppColors.ForecastBottom
}
