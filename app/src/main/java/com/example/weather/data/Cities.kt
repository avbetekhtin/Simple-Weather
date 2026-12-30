package com.example.weather.data

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class PresetCity(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

object Cities {
    val presets: List<PresetCity> = listOf(
        PresetCity("Калининград", 54.7104, 20.4522),
        PresetCity("Москва", 55.7558, 37.6173),
        PresetCity("Санкт-Петербург", 59.9343, 30.3351),
        PresetCity("Новосибирск", 55.0084, 82.9357),
        PresetCity("Екатеринбург", 56.8389, 60.6057),
        PresetCity("Казань", 55.7879, 49.1233),
        PresetCity("Нижний Новгород", 56.2965, 43.9361),
        PresetCity("Сочи", 43.5855, 39.7231),
        PresetCity("Владивосток", 43.1155, 131.8855),
        PresetCity("Калуга", 54.5138, 36.2612)
    )

    val names: List<String> = presets.map { it.name }

    fun byName(name: String): PresetCity? = presets.firstOrNull { it.name == name }

    /** Ближайший город из списка (для запасного определения названия без сети). */
    fun nearest(latitude: Double, longitude: Double, maxDistanceKm: Double = 30.0): PresetCity? {
        val latRad = Math.toRadians(latitude)
        val lonRad = Math.toRadians(longitude)
        return presets
            .map { city ->
                val dLat = Math.toRadians(city.latitude) - latRad
                val dLon = Math.toRadians(city.longitude) - lonRad
                val a = sin(dLat / 2).pow(2) +
                    cos(latRad) * cos(Math.toRadians(city.latitude)) * sin(dLon / 2).pow(2)
                val distance = 2 * 6371.0 * asin(sqrt(a.coerceIn(0.0, 1.0)))
                city to distance
            }
            .filter { it.second <= maxDistanceKm }
            .minByOrNull { it.second }
            ?.first
    }
}
