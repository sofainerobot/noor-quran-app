package com.example.prayer

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class GpsCoordinateResult(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val countryName: String,
    val provider: String = "",
    val accuracyM: Float = 0f,
    val ageSec: Long = 0L
)

object LocationAndCompassHelper {

    /** A cached fix older than this, or coarser than this, is not the
     *  user's city: accepting it replaced بغلية with a stale الجزائر. */
    const val MAX_FIX_AGE_MS = 10 * 60 * 1000L
    const val MAX_FIX_ACCURACY_M = 5_000f

    fun isUsableFix(timeMs: Long, accuracyM: Float, nowMs: Long): Boolean =
        nowMs - timeMs in -60_000..MAX_FIX_AGE_MS &&
            (accuracyM <= 0f || accuracyM <= MAX_FIX_ACCURACY_M)

    /** Last-known fallback tier: indoors on Tecno the strict tier rejects
     *  every cached fix and GPS "never works". City-level prayer times
     *  tolerate this; diagnostic shows age/accuracy to the user. */
    fun isFallbackFix(timeMs: Long, accuracyM: Float, nowMs: Long): Boolean =
        nowMs - timeMs in -60_000..(2 * 60 * 60 * 1000L) &&
            (accuracyM <= 0f || accuracyM <= 25_000f)

    /** Last resort after live attempts fail: the best fix the device has
     *  at all. Explicit-press only, and the diagnostic shows its age, so
     *  GPS never simply "does not work" indoors on Tecno. */
    fun isBestAvailableFix(timeMs: Long, accuracyM: Float, nowMs: Long): Boolean =
        nowMs - timeMs in -60_000..(7 * 24 * 60 * 60 * 1000L) &&
            (accuracyM <= 0f || accuracyM <= 100_000f)

    /** Explicit GPS press must run after permission grant even when a
     *  manual city was chosen before (the old callback swallowed it). */
    fun shouldRunGpsAfterPermission(granted: Boolean, explicitPress: Boolean, manualCityChosen: Boolean): Boolean =
        granted && (explicitPress || !manualCityChosen)

    fun isLocationEnabled(context: Context): Boolean = runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }.getOrDefault(false)

    private fun Location.usable(): Boolean =
        isUsableFix(time, if (hasAccuracy()) accuracy else 0f, System.currentTimeMillis())

    private fun Location.fallbackUsable(): Boolean =
        isFallbackFix(time, if (hasAccuracy()) accuracy else 0f, System.currentTimeMillis())

    private fun Location.bestAvailable(): Boolean =
        isBestAvailableFix(time, if (hasAccuracy()) accuracy else 0f, System.currentTimeMillis())

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentGpsLocation(context: Context): Result<GpsCoordinateResult> {
        // Fused and live platform updates race in parallel (sequential
        // 20s+15s waits read as "GPS does not work"), then last-known tiers.
        val loc: Location? = coroutineScope {
            val fused = async {
                kotlinx.coroutines.withTimeoutOrNull(18_000) { tryFusedLocation(context) }
            }
            val live = async { tryLivePlatformLocation(context) }
            val first = select<Location?> {
                fused.onAwait { it }
                live.onAwait { it }
            }
            if (first != null) {
                fused.cancel(); live.cancel(); first
            } else {
                // Winner returned null; give the other its remaining chance.
                val other = if (fused.isCompleted) live.await() else fused.await()
                other ?: tryPlatformLocationManager(context)
            }
        }
        if (loc == null) {
            return Result.failure(Exception("Location unavailable. Enable GPS or choose city manually."))
        }
        val (city, country) = reverseGeocodeCity(context, loc.latitude, loc.longitude)
        return Result.success(
            GpsCoordinateResult(
                latitude = loc.latitude,
                longitude = loc.longitude,
                cityName = city,
                countryName = country,
                provider = loc.provider ?: "",
                accuracyM = if (loc.hasAccuracy()) loc.accuracy else 0f,
                ageSec = ((System.currentTimeMillis() - loc.time) / 1000L).coerceAtLeast(0L)
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun tryFusedLocation(context: Context): Location? = suspendCancellableCoroutine { cont ->
        runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { location ->
                    if (location != null && location.usable()) {
                        if (cont.isActive) cont.resume(location)
                    } else {
                        client.lastLocation.addOnSuccessListener { last ->
                            if (cont.isActive) cont.resume(last?.takeIf { it.fallbackUsable() })
                        }.addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }

    @SuppressLint("MissingPermission")
    private fun tryPlatformLocationManager(context: Context): Location? {
        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            val all = providers.mapNotNull { provider ->
                runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            }
            all.filter { it.fallbackUsable() }.maxByOrNull { it.time }
                ?: all.filter { it.bestAvailable() }.maxByOrNull { it.time }
        }.getOrNull()
    }

    @SuppressLint("MissingPermission")
    private suspend fun tryLivePlatformLocation(context: Context): Location? =
        kotlinx.coroutines.withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    val listener = object : android.location.LocationListener {
                        override fun onLocationChanged(location: Location) {
                            runCatching { lm.removeUpdates(this) }
                            if (cont.isActive) cont.resume(location)
                        }
                        @Deprecated("deprecated") override fun onStatusChanged(p: String?, s: Int, e: android.os.Bundle?) {}
                        override fun onProviderEnabled(p: String) {}
                        override fun onProviderDisabled(p: String) {}
                    }
                    cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                    listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                        .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
                        .forEach { lm.requestLocationUpdates(it, 0L, 0f, listener, android.os.Looper.getMainLooper()) }
                }.onFailure { if (cont.isActive) cont.resume(null) }
            }
        }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeCity(
        context: Context,
        lat: Double,
        lon: Double
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        runCatching {
            val geocoder = Geocoder(context, Locale("ar"))
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            val first = addresses?.firstOrNull()
            // Nearest commune from the offline dataset first (بغلية),
            // then geocoder locality; wilaya capital only as last resort.
            val nearest = first?.countryCode?.let { code ->
                runCatching { LocationDataset.nearestPlace(context, code, lat, lon) }.getOrNull()
            } ?: run {
                // Geocoder often returns nothing offline: name the fix from
                // the bundled dataset (nearest commune, e.g. بغلية).
                listOf("DZ", "MA", "TN", "LY", "EG", "MR", "ML", "NE")
                    .firstNotNullOfOrNull { code ->
                        runCatching { LocationDataset.nearestPlace(context, code, lat, lon, 80.0) }.getOrNull()
                    }
            }
            val city = nearest?.cityAr?.takeIf { it.isNotBlank() }
                ?: first?.subLocality ?: first?.locality
                ?: first?.subAdminArea ?: first?.adminArea ?: "موقعي"
            val rawCountry = first?.countryName ?: ""
            val country = if (PrayerLocationsCatalog.isBlockedRegion(first?.countryCode, rawCountry, rawCountry)) {
                if (Locale.getDefault().language == "ar") "فلسطين" else "Palestine"
            } else {
                rawCountry
            }
            city to country
        }.getOrElse {
            val nearest = listOf("DZ", "MA", "TN", "LY", "EG", "MR", "ML", "NE")
                .firstNotNullOfOrNull { code ->
                    runCatching { LocationDataset.nearestPlace(context, code, lat, lon, 80.0) }.getOrNull()
                }
            (nearest?.cityAr?.takeIf { it.isNotBlank() }
                ?: String.format(Locale.US, "%.2f, %.2f", lat, lon)) to ""
        }
    }

    fun observeDeviceAzimuthDegrees(context: Context): Flow<Float> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false
        var smoothedAzimuth = 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                var rawDeg: Float? = null
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    val rotMat = FloatArray(9)
                    val orientation = FloatArray(3)
                    SensorManager.getRotationMatrixFromVector(rotMat, event.values)
                    SensorManager.getOrientation(rotMat, orientation)
                    rawDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    hasGravity = true
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    hasMag = true
                }

                if (rawDeg == null && hasGravity && hasMag) {
                    val rMat = FloatArray(9)
                    val iMat = FloatArray(9)
                    if (SensorManager.getRotationMatrix(rMat, iMat, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(rMat, orientation)
                        rawDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                    }
                }

                rawDeg?.let { target ->
                    val diff = ((target - smoothedAzimuth + 540f) % 360f) - 180f
                    smoothedAzimuth = (smoothedAzimuth + diff * 0.25f + 360f) % 360f
                    trySend(smoothedAzimuth)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
