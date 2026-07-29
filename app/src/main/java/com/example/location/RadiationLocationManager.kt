package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class LocationData(
    val latitude: Double = 55.7558,
    val longitude: Double = 37.6173,
    val speedMps: Float = 0f,
    val totalDistanceMeters: Float = 0f,
    val zoneName: String = "Чистая зона",
    val isGpsActive: Boolean = false,
    val isSimulationMode: Boolean = false
)

class RadiationLocationManager(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    private val systemLocationManager: LocationManager by lazy {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    private val _locationData = MutableStateFlow(LocationData())
    val locationData: StateFlow<LocationData> = _locationData.asStateFlow()

    private var lastLocation: Location? = null
    private var totalDistanceAccumulated = 0f

    private var locationCallback: LocationCallback? = null
    private var systemLocationListener: LocationListener? = null

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        if (_locationData.value.isSimulationMode) return

        val hasFine = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) {
            return
        }

        try {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
                .setMinUpdateIntervalMillis(1000L)
                .build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val location = result.lastLocation ?: return
                    processNewLocation(location, isGps = true)
                }
            }

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )

            // Fallback system location listener
            systemLocationListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    processNewLocation(location, isGps = true)
                }
                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }

            if (systemLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                systemLocationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2000L,
                    1f,
                    systemLocationListener!!,
                    Looper.getMainLooper()
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopLocationUpdates() {
        try {
            locationCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
            systemLocationListener?.let { systemLocationManager.removeUpdates(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun toggleSimulationMode(enabled: Boolean) {
        _locationData.value = _locationData.value.copy(isSimulationMode = enabled)
        if (enabled) {
            stopLocationUpdates()
        } else {
            startLocationUpdates()
        }
    }

    /**
     * Simulates walking movement in a direction (degrees) at speed (m/s).
     */
    fun simulateStep(bearingDegrees: Float, speedMps: Float) {
        if (!_locationData.value.isSimulationMode) return

        val current = _locationData.value
        val distanceDelta = speedMps * 0.5f // 500ms step distance
        val earthRadius = 6371000.0 // meters

        val radLat = Math.toRadians(current.latitude)
        val radBearing = Math.toRadians(bearingDegrees.toDouble())

        val newLat = current.latitude + Math.toDegrees(distanceDelta * cos(radBearing) / earthRadius)
        val newLon = current.longitude + Math.toDegrees(distanceDelta * sin(radBearing) / (earthRadius * cos(radLat)))

        val newLoc = Location("simulated").apply {
            latitude = newLat
            longitude = newLon
            speed = speedMps
        }

        processNewLocation(newLoc, isGps = false)
    }

    private fun processNewLocation(location: Location, isGps: Boolean) {
        val prevLoc = lastLocation
        if (prevLoc != null) {
            val dist = prevLoc.distanceTo(location)
            if (dist > 0.5f && dist < 1000f) { // filter noise/teleports
                totalDistanceAccumulated += dist
            }
        }
        lastLocation = location

        val zoneName = determineZoneName(location.latitude, location.longitude)

        _locationData.value = _locationData.value.copy(
            latitude = location.latitude,
            longitude = location.longitude,
            speedMps = location.speed,
            totalDistanceMeters = totalDistanceAccumulated,
            zoneName = zoneName,
            isGpsActive = isGps
        )
    }

    /**
     * Calculates real-time radiation level (in µSv/h) based on geographic coordinates.
     * Uses a multi-scale procedural noise field anchored to Earth coordinates.
     */
    fun calculateGeographicRadiationUsvh(lat: Double, lon: Double): Float {
        // Multi-frequency sinusoidal radiation map anchored to GPS lat/lon
        val n1 = sin(lat * 1200.0) * cos(lon * 1200.0)
        val n2 = sin(lat * 3600.0 + 1.2) * cos(lon * 3600.0 + 0.8)
        val n3 = sin(lat * 10800.0) * sin(lon * 10800.0)

        val combinedNoise = (n1 * 0.5 + n2 * 0.35 + n3 * 0.15).coerceIn(-1.0, 1.0)

        return when {
            combinedNoise > 0.82 -> {
                // High radiation hotspot pocket (8.0 - 32.0 µSv/h)
                (8.0f + (combinedNoise.toFloat() - 0.82f) * 120f).coerceIn(8.0f, 35.0f)
            }
            combinedNoise > 0.50 -> {
                // Elevated radiation zone (0.8 - 4.5 µSv/h)
                (0.80f + (combinedNoise.toFloat() - 0.50f) * 11f).coerceIn(0.80f, 4.5f)
            }
            combinedNoise > 0.10 -> {
                // Mild elevation (0.25 - 0.75 µSv/h)
                (0.25f + (combinedNoise.toFloat() - 0.10f) * 1.2f)
            }
            else -> {
                // Safe background radiation (0.11 - 0.22 µSv/h)
                (0.12f + (combinedNoise.toFloat() + 1.0f) * 0.05f).coerceIn(0.09f, 0.22f)
            }
        }
    }

    private fun determineZoneName(lat: Double, lon: Double): String {
        val usvh = calculateGeographicRadiationUsvh(lat, lon)
        return when {
            usvh >= 10.0f -> "АНОМАЛИЯ: Опасное заражение"
            usvh >= 2.0f -> "ЗОНА Р-2: Повышенный фон"
            usvh >= 0.5f -> "СЕКТОР Б-1: Микро-пятно"
            else -> "СЕКТОР А: Безопасный район"
        }
    }
}
