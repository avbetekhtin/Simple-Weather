package com.example.weather.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val store = SettingsStore(app)

    private val _settings = MutableStateFlow(store.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setTheme(mode: ThemeMode) = change { it.copy(theme = mode) }
    fun setLanguage(language: Language) = change { it.copy(language = language) }
    fun setTempUnit(unit: TempUnit) = change { it.copy(tempUnit = unit) }
    fun setWindUnit(unit: WindUnit) = change { it.copy(windUnit = unit) }
    fun setPressureUnit(unit: PressureUnit) = change { it.copy(pressureUnit = unit) }
    fun setIconStyle(style: IconStyle) = change { it.copy(iconStyle = style) }

    private fun change(transform: (AppSettings) -> AppSettings) {
        _settings.update { current ->
            val updated = transform(current)
            store.save(updated)
            updated
        }
    }
}
