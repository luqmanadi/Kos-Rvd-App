package com.kosrvd.app.feature.parking.parkir_harian_mobil.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.kosrvd.app.core.data.constant.ErrorMessages
import com.kosrvd.app.core.data.networking.safeCall
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.repository.dto.toLocationData
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.LocationData
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.LocationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationProviderClient: FusedLocationProviderClient
) : LocationRepository {

    // Helper untuk mengecek perizinan lokasi di runtime
    private fun hasLocationPermission(): Boolean {
        val finePermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    // Helper untuk mengecek keaktifan sakelar GPS
    private fun isGpsEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return LocationManagerCompat.isLocationEnabled(locationManager)
    }

    // Helper terpusat untuk memvalidasi izin lokasi dan keaktifan GPS
    private fun checkLocationAndGpsStatus(): DataError? {
        val hasPermission = hasLocationPermission()
        val isGpsActive = isGpsEnabled()

        return when {
            !hasPermission && !isGpsActive -> DataError.LOCATION_PERMISSION_AND_GPS_DISABLED
            !hasPermission -> DataError.LOCATION_PERMISSION_DENIED
            !isGpsActive -> DataError.LOCATION_SERVICE_DISABLED
            else -> null
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Result<LocationData, DataError> {
        val statusError = checkLocationAndGpsStatus()
        if (statusError != null) {
            return Result.Error(statusError)
        }

        return safeCall {
            val location = fusedLocationProviderClient
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .await() ?: throw Exception(ErrorMessages.LOCATION_UNAVAILABLE)

            location.toLocationData()
        }
    }

    @SuppressLint("MissingPermission")
    override fun observeCurrentLocation(): Flow<Result<LocationData, DataError>> = callbackFlow {
        val statusError = checkLocationAndGpsStatus()
        if (statusError != null) {
            trySend(Result.Error(statusError))
            close()
            return@callbackFlow
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5_000L
        ).setMinUpdateIntervalMillis(2_000L).build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                trySend(Result.Success(location.toLocationData()))
            }
        }

        fusedLocationProviderClient
            .requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
            .addOnFailureListener { exception ->
                Log.e("LocationRepository", "Error requesting location updates", exception)
                trySend(Result.Error(DataError.LOCATION_UNAVAILABLE))
                close()
            }

        awaitClose {
            fusedLocationProviderClient.removeLocationUpdates(locationCallback)
        }
    }

    override suspend fun isLocationPermissionGranted(): Result<Boolean, DataError> {
        return safeCall {
            hasLocationPermission()
        }
    }

    override suspend fun isGPSServiceEnabled(): Result<Boolean, DataError> {
        return safeCall {
            isGpsEnabled()
        }
    }
}
