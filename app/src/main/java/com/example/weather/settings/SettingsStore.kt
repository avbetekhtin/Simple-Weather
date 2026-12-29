package com.example.weather.settings

import android.content.Context

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("weather_settings", Context.MODE_PRIVATE)

    fun load(): AppSettings = AppSettings(
        theme = readEnum("theme", ThemeMode.SYSTEM) { ThemeMode.valueOf(it) },
        language = readEnum("language", Language.RUSSIAN) { Language.valueOf(it) },
        tempUnit = readEnum("temp", TempUnit.CELSIUS) { TempUnit.valueOf(it) },
        windUnit = readEnum("wind", WindUnit.MS) { WindUnit.valueOf(it) },
        pressureUnit = readEnum("pressure", PressureUnit.MMHG) { PressureUnit.valueOf(it) },
        iconStyle = readEnum("icon_style", IconStyle.FILLED) { IconStyle.valueOf(it) }
    )

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString("theme", settings.theme.name)
            .putString("language", settings.language.name)
            .putString("temp", settings.tempUnit.name)
            .putString("wind", settings.windUnit.name)
            .putString("pressure", settings.pressureUnit.name)
            .putString("icon_style", settings.iconStyle.name)
            // Language must survive an immediate activity/process restart.
            .commit()
    }

    /** Читает значение и не падает, если в памяти осталось старое/битое название. */
    private fun <T> readEnum(key: String, fallback: T, parse: (String) -> T): T {
        val raw = prefs.getString(key, null) ?: return fallback
        return try {
            parse(raw)
        } catch (e: Exception) {
            fallback
        }
    }
}
