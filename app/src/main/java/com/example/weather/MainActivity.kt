package com.example.weather

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weather.settings.Language
import com.example.weather.settings.SettingsViewModel
import com.example.weather.settings.ThemeMode
import com.example.weather.ui.WeatherApp
import com.example.weather.ui.theme.WeatherTheme

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsVm: SettingsViewModel = viewModel()
            val weatherVm: WeatherViewModel = viewModel()

            val settings by settingsVm.settings.collectAsStateWithLifecycle()
            val state by weatherVm.uiState.collectAsStateWithLifecycle()

            // Запрос разрешений: точное ИЛИ приблизительное местоположение.
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { result ->
                val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                    hasLocationPermission(this@MainActivity)

                if (granted) {
                    if (!weatherVm.uiState.value.isLocating) {
                        weatherVm.useGeolocation()
                    }
                } else if (weatherVm.uiState.value.data == null) {
                    // Доступ не выдан — показываем запасной город, приложение остаётся рабочим.
                    weatherVm.loadFallbackCity()
                }
            }

            // Если пользователь вернулся в приложение (например, включил геолокацию в настройках),
            // сразу определяем реальное местоположение.
            LifecycleResumeEffect(Unit) {
                weatherVm.onResumeWithLocationPermission(hasLocationPermission(this@MainActivity))
                onPauseOrDispose { }
            }

            // Старт приложения: разрешение уже есть -> сразу реальное местоположение,
            // иначе спрашиваем разрешение один раз; при отказе — запасной город.
            LaunchedEffect(Unit) {
                val current = weatherVm.uiState.value
                if (current.isLoading || current.isLocating || current.data != null || current.errorMessage != null) {
                    return@LaunchedEffect
                }

                if (hasLocationPermission(this@MainActivity)) {
                    if (!current.isLocating) weatherVm.useGeolocation()
                } else {
                    val prefs = getSharedPreferences("weather_settings", MODE_PRIVATE)
                    val asked = prefs.getBoolean("location_permission_requested_v2", false)
                    if (!asked) {
                        prefs.edit().putBoolean("location_permission_requested_v2", true).apply()
                        permissionLauncher.launch(LOCATION_PERMISSIONS)
                    } else {
                        weatherVm.loadFallbackCity()
                    }
                }
            }

            WeatherTheme(darkTheme = false) {
                WeatherApp(
                    state = state,
                    settings = settings,
                    onPickCity = { city -> weatherVm.loadCity(city) },
                    onGeolocation = {
                        if (hasLocationPermission(this)) {
                            weatherVm.useGeolocation()
                        } else {
                            permissionLauncher.launch(LOCATION_PERMISSIONS)
                        }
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
