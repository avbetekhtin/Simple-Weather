package com.example.weather.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

data class GeoResult(val latitude: Double, val longitude: Double, val name: String)

class OpenMeteoApi {

    private val json = Json { ignoreUnknownKeys = true }

    private fun httpGet(urlString: String): String {
        val url = URL(urlString)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = 15000
        conn.readTimeout = 15000
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw RuntimeException("Сервер вернул код $code")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    fun geocodeCity(name: String): GeoResult? {
        val encoded = URLEncoder.encode(name, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search" +
            "?name=$encoded&count=1&language=ru&format=json"
        val resp = json.decodeFromString<GeoResponse>(httpGet(url))
        val first = resp.results?.firstOrNull() ?: return null
        return GeoResult(first.latitude, first.longitude, first.name)
    }

    fun fetchForecast(latitude: Double, longitude: Double): ForecastResponse {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code," +
            "surface_pressure,wind_speed_10m,wind_direction_10m" +
            "&hourly=temperature_2m,relative_humidity_2m,weather_code,precipitation_probability,dew_point_2m,visibility,wind_speed_10m,wind_direction_10m" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min," +
            "precipitation_probability_max,sunrise,sunset,uv_index_max" +
            "&timezone=auto&wind_speed_unit=ms&forecast_days=7"
        return json.decodeFromString(httpGet(url))
    }

    fun toWeatherData(r: ForecastResponse): WeatherData {
        val cur = r.current
        val hourly = r.hourly
        val daily = r.daily

        val nowTime = cur.time
        val idxNow = hourly.time.indexOfLast { it <= nowTime }.coerceAtLeast(0)
        val startIdx = hourly.time.indexOfFirst { it > nowTime }.let { if (it < 0) idxNow else it }

        val todayHours = buildList {
            add(
                HourForecast(
                    time = "Сейчас",
                    icon = iconFromCode(cur.weatherCode),
                    tempC = cur.temperature.roundToInt(),
                    rainChance = hourly.precipitationProbability.getOrNull(idxNow),
                    windMs = cur.windSpeed.roundToInt(),
                    windDir = windDirText(cur.windDirection),
                    humidity = cur.humidity
                )
            )
            var i = startIdx
            var added = 0
            // Keep one full day visible in the horizontal forecast strip.
            while (i < hourly.time.size && added < 23) {
                add(
                    HourForecast(
                        time = hourLabel(hourly.time[i]),
                    icon = iconFromCode(hourly.weatherCode[i]),
                    tempC = hourly.temperature[i].roundToInt(),
                    rainChance = hourly.precipitationProbability.getOrNull(i),
                    windMs = hourly.windSpeed.getOrNull(i)?.roundToInt() ?: 0,
                    windDir = hourly.windDirection.getOrNull(i)?.let(::windDirText) ?: "—",
                    humidity = hourly.relativeHumidity.getOrNull(i)
                    )
                )
                i++
                added++
            }
        }

        val dewPoint = hourly.dewPoint.getOrNull(idxNow)?.roundToInt() ?: 0
        val visKm = ((hourly.visibility.getOrNull(idxNow) ?: 0.0) / 1000.0).roundToInt()
        val uvToday = daily.uvIndexMax.getOrNull(0)?.roundToInt() ?: 0
        val rainToday = daily.precipitationProbabilityMax.getOrNull(0) ?: 0

        val today = TodayForecast(
            tempNowC = cur.temperature.roundToInt(),
            condition = codeText(cur.weatherCode),
            icon = iconFromCode(cur.weatherCode),
            highC = daily.tempMax[0].roundToInt(),
            lowC = daily.tempMin[0].roundToInt(),
            feelsLikeC = cur.apparentTemperature.roundToInt(),
            hours = todayHours,
            windMs = cur.windSpeed.roundToInt(),
            windDir = windDirText(cur.windDirection),
            humidity = cur.humidity,
            dewPointC = dewPoint,
            uvIndex = uvToday,
            uvNote = uvNote(uvToday),
            rainChance = rainToday,
            pressureHpa = cur.surfacePressure.roundToInt(),
            visibilityKm = visKm,
            sunrise = timePart(daily.sunrise[0]),
            sunset = timePart(daily.sunset[0]),
            dayLength = dayLength(daily.sunrise[0], daily.sunset[0])
        )

        val dayCount = daily.time.size

        fun buildDay(i: Int): DayForecast {
            val date = daily.time[i]
            return DayForecast(
                name = dayName(i, date),
                dateIso = date,
                icon = iconFromCode(daily.weatherCode[i]),
                rainChance = daily.precipitationProbabilityMax.getOrNull(i) ?: 0,
                lowC = daily.tempMin[i].roundToInt(),
                highC = daily.tempMax[i].roundToInt(),
                description = codeText(daily.weatherCode[i]),
                hours = dayHours(hourly, date)
            )
        }

        val threeDay = (0 until minOf(3, dayCount)).map { buildDay(it) }
        val week = (0 until dayCount).map { buildDay(it) }

        return WeatherData(today, threeDay, week)
    }

    private fun hourLabel(iso: String) = if (iso.length >= 13) iso.substring(11, 13) else iso

    private fun timePart(iso: String) = if (iso.length >= 16) iso.substring(11, 16) else iso

    private fun dayHours(hourly: HourlyBlock, dateIso: String): List<HourForecast> {
        // Keep every hourly value for the selected calendar day.
        return hourly.time.mapIndexedNotNull { idx, timestamp ->
            if (!timestamp.startsWith("${dateIso}T")) return@mapIndexedNotNull null
            HourForecast(
                time = hourLabel(timestamp),
                icon = iconFromCode(hourly.weatherCode[idx]),
                tempC = hourly.temperature[idx].roundToInt(),
                rainChance = hourly.precipitationProbability.getOrNull(idx),
                windMs = hourly.windSpeed.getOrNull(idx)?.roundToInt() ?: 0,
                windDir = hourly.windDirection.getOrNull(idx)?.let(::windDirText) ?: "—",
                humidity = hourly.relativeHumidity.getOrNull(idx)
            )
        }.take(24)
    }

    private fun dayName(index: Int, dateIso: String) = when (index) {
        0 -> "Сегодня"
        1 -> "Завтра"
        else -> weekdayFull(dateIso)
    }

    private fun weekdayFull(dateIso: String): String {
        val y = dateIso.substring(0, 4).toInt()
        val m = dateIso.substring(5, 7).toInt()
        val d = dateIso.substring(8, 10).toInt()
        val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
        var yy = y
        if (m < 3) yy -= 1
        val dow = (yy + yy / 4 - yy / 100 + yy / 400 + t[m - 1] + d) % 7
        return arrayOf(
            "Воскресенье",
            "Понедельник",
            "Вторник",
            "Среда",
            "Четверг",
            "Пятница",
            "Суббота"
        )[dow]
    }

    private fun dayLength(sunriseIso: String, sunsetIso: String): String {
        val diff = (minutesOf(sunsetIso) - minutesOf(sunriseIso)).coerceAtLeast(0)
        return "${diff / 60}ч ${diff % 60}м"
    }

    private fun minutesOf(iso: String): Int {
        if (iso.length < 16) return 0
        val h = iso.substring(11, 13).toIntOrNull() ?: 0
        val m = iso.substring(14, 16).toIntOrNull() ?: 0
        return h * 60 + m
    }

    private fun windDirText(deg: Double): String {
        val dirs = arrayOf(
            "С", "ССВ", "СВ", "ВСВ", "В", "ВЮВ", "ЮВ", "ЮЮВ",
            "Ю", "ЮЮЗ", "ЮЗ", "ЗЮЗ", "З", "ЗСЗ", "СЗ", "ССЗ"
        )
        val idx = (((deg + 11.25) / 22.5).toInt()) % 16
        return dirs[if (idx < 0) idx + 16 else idx]
    }

    private fun uvNote(uv: Int) = when {
        uv <= 2 -> "Низкий"
        uv <= 5 -> "Умеренный"
        uv <= 7 -> "Высокий"
        uv <= 10 -> "Очень высокий"
        else -> "Экстремальный"
    }

    private fun iconFromCode(code: Int): WeatherIcon = when (code) {
        0 -> WeatherIcon.SUN
        1, 2 -> WeatherIcon.SUN_CLOUD
        3, 45, 48 -> WeatherIcon.CLOUD
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 71, 73, 75, 77, 80, 81, 82, 85, 86, 95, 96, 99 -> WeatherIcon.RAIN
        else -> WeatherIcon.CLOUD
    }

    private fun codeText(code: Int) = when (code) {
        0 -> "Ясно"
        1 -> "Преимущественно ясно"
        2 -> "Переменная облачность"
        3 -> "Пасмурно"
        45, 48 -> "Туман"
        51, 53, 55 -> "Морось"
        56, 57 -> "Ледяная морось"
        61, 63, 65 -> "Дождь"
        66, 67 -> "Ледяной дождь"
        71, 73, 75 -> "Снег"
        77 -> "Снежная крупа"
        80, 81, 82 -> "Ливни"
        85, 86 -> "Снегопад"
        95 -> "Гроза"
        96, 99 -> "Гроза с градом"
        else -> "—"
    }
}

@Serializable
data class GeoResponse(val results: List<GeoItem>? = null)

@Serializable
data class GeoItem(val latitude: Double, val longitude: Double, val name: String)

@Serializable
data class ForecastResponse(
    val current: CurrentBlock,
    val hourly: HourlyBlock,
    val daily: DailyBlock
)

@Serializable
data class CurrentBlock(
    val time: String,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("relative_humidity_2m") val humidity: Int,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("surface_pressure") val surfacePressure: Double,
    @SerialName("wind_speed_10m") val windSpeed: Double,
    @SerialName("wind_direction_10m") val windDirection: Double
)

@Serializable
data class HourlyBlock(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature: List<Double>,
    @SerialName("relative_humidity_2m") val relativeHumidity: List<Int?> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
    @SerialName("dew_point_2m") val dewPoint: List<Double?> = emptyList(),
    val visibility: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m") val windSpeed: List<Double?> = emptyList(),
    @SerialName("wind_direction_10m") val windDirection: List<Double?> = emptyList()
)

@Serializable
data class DailyBlock(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("temperature_2m_max") val tempMax: List<Double>,
    @SerialName("temperature_2m_min") val tempMin: List<Double>,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?> = emptyList(),
    val sunrise: List<String>,
    val sunset: List<String>,
    @SerialName("uv_index_max") val uvIndexMax: List<Double?> = emptyList()
)
