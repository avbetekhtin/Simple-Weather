package com.example.weather

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weather.settings.SettingsViewModel
import com.example.weather.settings.Language
import com.example.weather.settings.ThemeMode
import com.example.weather.ui.WeatherApp
import com.example.weather.ui.theme.WeatherTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsVm: SettingsViewModel = viewModel()
            val weatherVm: WeatherViewModel = viewModel()

            val settings by settingsVm.settings.collectAsStateWithLifecycle()
            val state by weatherVm.uiState.collectAsStateWithLifecycle()

            // Запрос разрешения на геолокацию
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) weatherVm.useGeolocation()
            }

            LaunchedEffect(Unit) {
                val prefs = getSharedPreferences("weather_settings", MODE_PRIVATE)
                val requested = prefs.getBoolean("location_permission_requested", false)
                val granted = ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (!requested && !granted) {
                    prefs.edit().putBoolean("location_permission_requested", true).apply()
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                } else if (granted) {
                    weatherVm.useGeolocation()
                }
            }

            WeatherTheme(darkTheme = false) {
                WeatherApp(
                    state = state,
                    settings = settings,
                    onPickCity = { city -> weatherVm.loadCity(city) },
                    onGeolocation = {
                        val granted = ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (granted) weatherVm.useGeolocation()
                        else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    onRetry = { weatherVm.retry() },
                    onTheme = { settingsVm.setTheme(it) },
                    onTempUnit = { settingsVm.setTempUnit(it) },
                    onWindUnit = { settingsVm.setWindUnit(it) },
                    onPressureUnit = { settingsVm.setPressureUnit(it) },
                    onIconStyle = { settingsVm.setIconStyle(it) },
                    onLanguage = { settingsVm.setLanguage(it) },
                    onTriggerEasterEgg = { weatherVm.triggerEasterEgg() },
                    onDismissEasterEgg = { weatherVm.dismissEasterEgg() }
                )
            }
        }
    }
}
