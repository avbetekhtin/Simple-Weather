package com.example.weather.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository {

    private val api = OpenMeteoApi()

    suspend fun getWeatherByCity(cityName: String): Result<Pair<String, WeatherData>> =
        withContext(Dispatchers.IO) {
            try {
                // Use bundled coordinates for the preset cities so a DNS problem in
                // the geocoding service does not prevent the initial forecast.
                val preset = Cities.byName(cityName)
                if (preset != null) {
                    Result.success(cityName to api.toWeatherData(api.fetchForecast(preset.latitude, preset.longitude)))
                } else {
                    val geo = api.geocodeCity(cityName)
                        ?: return@withContext Result.failure(Exception("Город не найден"))
                    val forecast = api.fetchForecast(geo.latitude, geo.longitude)
                    Result.success(geo.name to api.toWeatherData(forecast))
                }
            } catch (e: Exception) {
                val message = if (e is java.net.UnknownHostException) {
                    "Нет подключения к интернету. Проверьте Wi-Fi эмулятора и повторите попытку."
                } else {
                    e.message ?: "Не удалось загрузить прогноз"
                }
                Result.failure(Exception(message, e))
            }
        }

    suspend fun getWeatherByCoords(latitude: Double, longitude: Double): Result<WeatherData> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(api.toWeatherData(api.fetchForecast(latitude, longitude)))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /** Для пасхалки: погода Калининграда по фиксированным координатам. */
    suspend fun getKaliningradNow(): Result<TodayForecast> =
        withContext(Dispatchers.IO) {
            try {
                val forecast = api.fetchForecast(54.7104, 20.4522)
                Result.success(api.toWeatherData(forecast).today)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
