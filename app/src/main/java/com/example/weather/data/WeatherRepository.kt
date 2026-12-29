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
                val preset = presetCities[cityName]
                if (preset != null) {
                    Result.success(cityName to api.toWeatherData(api.fetchForecast(preset.first, preset.second)))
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

    private val presetCities = mapOf(
        "Калининград" to (54.7104 to 20.4522),
        "Москва" to (55.7558 to 37.6173),
        "Санкт-Петербург" to (59.9343 to 30.3351),
        "Новосибирск" to (55.0084 to 82.9357),
        "Екатеринбург" to (56.8389 to 60.6057),
        "Казань" to (55.7879 to 49.1233),
        "Нижний Новгород" to (56.2965 to 43.9361),
        "Сочи" to (43.5855 to 39.7231),
        "Владивосток" to (43.1155 to 131.8855),
        "Калуга" to (54.5138 to 36.2612)
    )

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
