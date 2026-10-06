package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository

import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.LocationData
import kotlinx.coroutines.flow.Flow

interface LocationRepository {

    suspend fun getCurrentLocation():
            Result<LocationData, DataError>

    fun observeCurrentLocation():
            Flow<Result<LocationData, DataError>>

    suspend fun isGPSServiceEnabled(): Result<Boolean, DataError>
    suspend fun isLocationPermissionGranted(): Result<Boolean, DataError>
}