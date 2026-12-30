package com.example.weather.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.weather.data.Cities
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.coroutines.resume

data class DeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String
)

/**
 * Определение реального местоположения устройства.
 *
 * Порядок:
 * 1) свежая точка через Google Play Services (FusedLocationProvider);
 * 2) свежая точка через системный LocationManager (GPS / сеть / passive) —
 *    работает и на устройствах без Google Play Services;
 * 3) недавняя сохранённая точка (не старше 30 минут).
 *
 * Каждый шаг ограничен таймаутом, чтобы загрузка не могла «зависнуть».
 */
class LocationHelper(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient? by lazy {
        runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()
    }

    private val locationManager: LocationManager? by lazy {
        runCatching {
            context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        }.getOrNull()
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): DeviceLocation? {
        if (!hasLocationPermission()) return null
        val location = withTimeoutOrNull(TOTAL_TIMEOUT_MS) { obtainLocation() } ?: return null
        val name = resolveCityName(location.latitude, location.longitude)
        return DeviceLocation(location.latitude, location.longitude, name)
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun isLocationEnabled(): Boolean {
        val manager = locationManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { manager.isLocationEnabled }.getOrDefault(false)
        } else {
            runCatching {
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }.getOrDefault(false)
        }
    }

    private fun isFresh(location: Location?, maxAgeMs: Long = MAX_CACHE_AGE_MS): Boolean {
        if (location == null) return false
        if (location.latitude == 0.0 && location.longitude == 0.0) return false
        val age = System.currentTimeMillis() - location.time
        // Небольшой допуск на расхождение часов; слишком старые точки не используем.
        return age in -60_000L..maxAgeMs
    }

    @SuppressLint("MissingPermission")
    private suspend fun obtainLocation(): Location? {
        if (!isLocationEnabled()) return null

        // 1. Свежая точка через Google Play Services.
        val fused = fusedClient?.let { client ->
            withTimeoutOrNull(FUSED_TIMEOUT_MS) { awaitFusedCurrent(client) }
        }
        if (fused != null) return fused

        // 2. Свежая точка через системный LocationManager.
        val platform = withTimeoutOrNull(PLATFORM_TIMEOUT_MS) { awaitPlatformFix() }
        if (platform != null) return platform

        // 3. Недавняя сохранённая точка — только если ей не больше 30 минут.
        val cachedFused = fusedClient?.let { client ->
            withTimeoutOrNull(CACHE_TIMEOUT_MS) { awaitFusedLast(client) }
        }
        if (isFresh(cachedFused)) return cachedFused

        val cachedPlatform = lastKnownPlatformLocation()
        if (isFresh(cachedPlatform)) return cachedPlatform

        return null
    }

    @SuppressLint("MissingPermission")
    private suspend fun awaitFusedCurrent(client: FusedLocationProviderClient): Location? =
        suspendCancellableCoroutine { cont ->
            val tokenSource = CancellationTokenSource()
            try {
                client.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    tokenSource.token
                ).addOnSuccessListener { location ->
                    if (cont.isActive) cont.resume(location)
                }.addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
            cont.invokeOnCancellation { tokenSource.cancel() }
        }

    @SuppressLint("MissingPermission")
    private suspend fun awaitFusedLast(client: FusedLocationProviderClient): Location? =
        suspendCancellableCoroutine { cont ->
            try {
                client.lastLocation
                    .addOnSuccessListener { location ->
                        if (cont.isActive) cont.resume(location)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private suspend fun awaitPlatformFix(): Location? =
        suspendCancellableCoroutine { cont ->
            val manager = locationManager
            if (manager == null) {
                if (cont.isActive) cont.resume(null)
                return@suspendCancellableCoroutine
            }
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            ).filter { provider ->
                runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
            }
            if (providers.isEmpty()) {
                if (cont.isActive) cont.resume(null)
                return@suspendCancellableCoroutine
            }

            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { manager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

                override fun onProviderEnabled(provider: String) {}

                override fun onProviderDisabled(provider: String) {}
            }

            var registered = false
            for (provider in providers) {
                runCatching {
                    manager.requestLocationUpdates(
                        provider,
                        0L,
                        0f,
                        listener,
                        Looper.getMainLooper()
                    )
                    registered = true
                }
            }
            if (!registered) {
                if (cont.isActive) cont.resume(null)
                return@suspendCancellableCoroutine
            }
            cont.invokeOnCancellation {
                runCatching { manager.removeUpdates(listener) }
            }
        }

    @SuppressLint("MissingPermission")
    private fun lastKnownPlatformLocation(): Location? {
        val manager = locationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        return providers
            .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
    }

    private suspend fun resolveCityName(latitude: Double, longitude: Double): String {
        // 1. Если точка рядом с одним из известных городов — берём его название.
        val nearest = Cities.nearest(latitude, longitude)
        if (nearest != null) return nearest.name

        // 2. Системный геокодер Android.
        val geocoded = withContext(Dispatchers.IO) { geocodeWithAndroid(latitude, longitude) }
        if (!geocoded.isNullOrBlank()) return geocoded

        // 3. Сетевой обратный геокодер (если геокодер устройства недоступен).
        val remote = withContext(Dispatchers.IO) { reverseGeocodeRemote(latitude, longitude) }
        if (!remote.isNullOrBlank()) return remote

        return "Моё местоположение"
    }

    @Suppress("DEPRECATION")
    private fun geocodeWithAndroid(latitude: Double, longitude: Double): String? {
        return try {
            if (!Geocoder.isPresent()) return null
            val geocoder = Geocoder(context, Locale("ru"))
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            val address = addresses?.firstOrNull() ?: return null
            address.locality
                ?: address.subAdminArea
                ?: address.adminArea
                ?: address.countryName
        } catch (_: Exception) {
            null
        }
    }

    private fun reverseGeocodeRemote(latitude: Double, longitude: Double): String? {
        return try {
            val url = URL(
                "https://api.bigdatacloud.net/data/reverse-geocode-client" +
                    "?latitude=$latitude&longitude=$longitude&localityLanguage=ru"
            )
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 4000
            connection.readTimeout = 4000
            connection.setRequestProperty("Accept", "application/json")
            try {
                if (connection.responseCode !in 200..299) return null
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                listOf("city", "locality", "principalSubdivision")
                    .firstNotNullOfOrNull { key ->
                        json.optString(key).takeIf { it.isNotBlank() }
                    }
            } finally {
                connection.disconnect()
            }
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val FUSED_TIMEOUT_MS = 3500L
        const val PLATFORM_TIMEOUT_MS = 5000L
        const val CACHE_TIMEOUT_MS = 1500L
        const val TOTAL_TIMEOUT_MS = 9000L
        const val MAX_CACHE_AGE_MS = 30 * 60 * 1000L
    }
}
