package com.example.weather

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.TodayForecast
import com.example.weather.data.WeatherData
import com.example.weather.data.WeatherRepository
import com.example.weather.location.LocationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val city: String = "",
    val isLoading: Boolean = false,
    val isLocating: Boolean = false,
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
    private var userPickedCity = false
    private var weatherJob: Job? = null

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    /** Ручной выбор города из списка. */
    fun loadCity(cityName: String) {
        loadCityInternal(cityName, userChoice = true)
    }

    /** Запасной город (например, если пользователь не дал доступ к геолокации). */
    fun loadFallbackCity(cityName: String = DEFAULT_CITY) {
        loadCityInternal(cityName, userChoice = false)
    }

    private fun loadCityInternal(cityName: String, userChoice: Boolean) {
        userPickedCity = userChoice
        useDeviceLocation = false
        weatherJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isLocating = false,
                errorMessage = null,
                city = cityName
            )
        }
        weatherJob = viewModelScope.launch {
            val result = repository.getWeatherByCity(cityName)
            coroutineContext.ensureActive()
            result.fold(
                onSuccess = { (name, data) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLocating = false,
                            city = name,
                            data = data,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLocating = false,
                            errorMessage = e.message ?: "Не удалось загрузить погоду"
                        )
                    }
                }
            )
        }
    }

    /** Реальное местоположение устройства: координаты + город по обратному геокодированию. */
    fun useGeolocation() {
        useDeviceLocation = true
        userPickedCity = false
        weatherJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isLocating = true,
                errorMessage = null
            )
        }
        weatherJob = viewModelScope.launch {
            val loc = locationHelper.getCurrentLocation()
            coroutineContext.ensureActive()
            if (loc == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLocating = false,
                        errorMessage = "Не удалось определить местоположение. Проверьте, что геолокация включена и разрешена приложению, и повторите попытку."
                    )
                }
                return@launch
            }

            // Сразу показываем найденный город в шапке, пока загружается прогноз.
            _uiState.update { it.copy(city = loc.cityName, isLocating = false) }

            val result = repository.getWeatherByCoords(loc.latitude, loc.longitude)
            coroutineContext.ensureActive()
            result.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLocating = false,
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
                            isLocating = false,
                            errorMessage = e.message ?: "Не удалось загрузить погоду"
                        )
                    }
                }
            )
        }
    }

    /**
     * Вызывается при возврате приложения на экран (ON_RESUME).
     * Если разрешение на геолокацию появилось и пользователь не выбрал город вручную —
     * сразу определяем реальное местоположение.
     */
    fun onResumeWithLocationPermission(granted: Boolean) {
        if (!granted || userPickedCity) return
        val state = _uiState.value
        if (state.isLoading || state.isLocating) return
        if (useDeviceLocation && state.data != null) return
        useGeolocation()
    }

    fun retry() {
        val state = _uiState.value
        if (useDeviceLocation) {
            useGeolocation()
        } else {
            loadCityInternal(
                cityName = state.city.ifBlank { DEFAULT_CITY },
                userChoice = userPickedCity
            )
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

    private companion object {
        const val DEFAULT_CITY = "Калининград"
    }
}
