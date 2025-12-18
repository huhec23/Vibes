package com.example.vibes.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import java.util.Locale

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val city: String
)

class LocationHelper(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun getCurrentLocation(): UserLocation? {
        if (!hasLocationPermission()) {
            return null
        }

        return try {
            val cancellationToken = CancellationTokenSource()

            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).await()

            location?.let {
                val city = getCityFromLocation(it)
                UserLocation(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    city = city
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun getCityFromLocation(location: Location): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(
                location.latitude,
                location.longitude,
                1
            )

            addresses?.firstOrNull()?.locality ?: "Unknown City"
        } catch (e: Exception) {
            "Unknown City"
        }
    }
}