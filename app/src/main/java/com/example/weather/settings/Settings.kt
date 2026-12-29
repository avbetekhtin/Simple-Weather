package com.example.weather.settings

import kotlin.math.roundToInt

enum class ThemeMode(val title: String) {
    SYSTEM("Как в системе"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

enum class Language(val title: String) {
    RUSSIAN("Русский"),
    ENGLISH("English")
}

enum class TempUnit(val title: String) {
    CELSIUS("°C"),
    FAHRENHEIT("F")
}

enum class WindUnit(val title: String) {
    MS("м/с"),
    KMH("км/ч")
}

enum class PressureUnit(val title: String) {
    MMHG("мм рт. ст."),
    HPA("гПа")
}

enum class IconStyle(val title: String) {
    FILLED("Заполненные"),
    OUTLINED("Контурные"),
    ROUNDED("Мягкие")
}

data class AppSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val language: Language = Language.RUSSIAN,
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val windUnit: WindUnit = WindUnit.MS,
    val pressureUnit: PressureUnit = PressureUnit.MMHG,
    val iconStyle: IconStyle = IconStyle.FILLED
)

/** Перевод базовых единиц (°C, м/с, гПа) в выбранные пользователем — только для отображения. */
object Format {

    fun temp(celsius: Int, unit: TempUnit): String = when (unit) {
        TempUnit.CELSIUS -> "$celsius°"
        TempUnit.FAHRENHEIT -> "${(celsius * 9.0 / 5.0 + 32).roundToInt()}F"
    }

    fun wind(ms: Int, unit: WindUnit): String = when (unit) {
        WindUnit.MS -> "$ms м/с"
        WindUnit.KMH -> "${(ms * 3.6).roundToInt()} км/ч"
    }

    fun pressure(hpa: Int, unit: PressureUnit): String = when (unit) {
        PressureUnit.HPA -> "$hpa гПа"
        PressureUnit.MMHG -> "${(hpa * 0.750062).roundToInt()} мм рт. ст."
    }
}
