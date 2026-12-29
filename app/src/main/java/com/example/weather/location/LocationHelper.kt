package com.example.weather.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class DeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String
)

class LocationHelper(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): DeviceLocation? {
        val location = awaitLastLocation() ?: return null

        val name = withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("ru"))
                @Suppress("DEPRECATION")
                val list = geocoder.getFromLocation(location.first, location.second, 1)
                val a = list?.firstOrNull()
                a?.locality ?: a?.subAdminArea ?: a?.adminArea ?: "Моё местоположение"
            } catch (e: Exception) {
                "Моё местоположение"
            }
        }
        return DeviceLocation(location.first, location.second, name)
    }

    /** Ждём координаты без лишних зависимостей: обычные слушатели Google Play Services. */
    @SuppressLint("MissingPermission")
    private suspend fun awaitLastLocation(): Pair<Double, Double>? =
        suspendCancellableCoroutine { cont ->
            try {
                fusedClient.lastLocation
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            cont.resume(loc.latitude to loc.longitude)
                        } else {
                            val tokenSource = CancellationTokenSource()
                            fusedClient.getCurrentLocation(
                                Priority.PRIORITY_HIGH_ACCURACY,
                                tokenSource.token
                            ).addOnSuccessListener { current ->
                                if (current == null) cont.resume(null)
                                else cont.resume(current.latitude to current.longitude)
                            }.addOnFailureListener { cont.resume(null) }
                            cont.invokeOnCancellation { tokenSource.cancel() }
                        }
                    }
                    .addOnFailureListener { cont.resume(null) }
            } catch (e: Exception) {
                cont.resume(null)
            }
        }
}
