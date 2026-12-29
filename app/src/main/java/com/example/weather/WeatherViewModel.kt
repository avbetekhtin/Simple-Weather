package com.example.weather

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.TodayForecast
import com.example.weather.data.WeatherData
import com.example.weather.data.WeatherRepository
import com.example.weather.location.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive

data class WeatherUiState(
    val city: String = "Калининград",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val data: WeatherData? = null,
    // Пасхалка:
    val easterEggLoading: Boolean = false,
    val easterEgg: TodayForecast? = null
)

class WeatherViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = WeatherRepository()
    private val locationHelper = LocationHelper(app)
    private var useDeviceLocation = false
    private var weatherJob: Job? = null

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        loadCity("Калининград")
    }

    fun loadCity(cityName: String) {
        useDeviceLocation = false
        weatherJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null, city = cityName) }
        weatherJob = viewModelScope.launch {
            val result = repository.getWeatherByCity(cityName)
            coroutineContext.ensureActive()
            result.fold(
                onSuccess = { (name, data) ->
                    _uiState.update {
                        it.copy(isLoading = false, city = name, data = data, errorMessage = null)
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Не удалось загрузить погоду"
                        )
                    }
                }
            )
        }
    }

    fun useGeolocation() {
        useDeviceLocation = true
        weatherJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        weatherJob = viewModelScope.launch {
            val loc = locationHelper.getCurrentLocation()
            coroutineContext.ensureActive()
            if (loc == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Не удалось определить местоположение")
                }
                return@launch
            }
            val result = repository.getWeatherByCoords(loc.latitude, loc.longitude)
            coroutineContext.ensureActive()
            result.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            city = loc.cityName,
                            data = data,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Не удалось загрузить погоду"
                        )
                    }
                }
            )
        }
    }

    fun retry() {
        if (useDeviceLocation) {
            useGeolocation()
        } else {
            loadCity(_uiState.value.city)
        }
    }

    // ---- Пасхалка ----
    fun triggerEasterEgg() {
        if (_uiState.value.easterEggLoading) return
        _uiState.update { it.copy(easterEggLoading = true) }
        viewModelScope.launch {
            repository.getKaliningradNow().fold(
                onSuccess = { today ->
                    _uiState.update { it.copy(easterEggLoading = false, easterEgg = today) }
                },
                onFailure = {
                    _uiState.update { it.copy(easterEggLoading = false, easterEgg = null) }
                }
            )
        }
    }

    fun dismissEasterEgg() {
        _uiState.update { it.copy(easterEgg = null, easterEggLoading = false) }
    }
}
