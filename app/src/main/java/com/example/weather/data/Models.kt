package com.example.weather.data

enum class WeatherIcon { SUN, SUN_CLOUD, CLOUD, RAIN }

data class HourForecast(
    val time: String,
    val icon: WeatherIcon,
    val tempC: Int,
    val rainChance: Int? = null,
    val windMs: Int = 0,
    val windDir: String = "—",
    val humidity: Int? = null
)

data class DayForecast(
    val name: String,
    val dateIso: String,
    val icon: WeatherIcon,
    val rainChance: Int,
    val lowC: Int,
    val highC: Int,
    val description: String,
    val hours: List<HourForecast>
)

data class TodayForecast(
    val tempNowC: Int,
    val condition: String,
    val icon: WeatherIcon,
    val highC: Int,
    val lowC: Int,
    val feelsLikeC: Int,
    val hours: List<HourForecast>,
    val windMs: Int,
    val windDir: String,
    val humidity: Int,
    val dewPointC: Int,
    val uvIndex: Int,
    val uvNote: String,
    val rainChance: Int,
    val pressureHpa: Int,
    val visibilityKm: Int,
    val sunrise: String,
    val sunset: String,
    val dayLength: String
)

data class WeatherData(
    val today: TodayForecast,
    val threeDay: List<DayForecast>,
    val week: List<DayForecast>
)
