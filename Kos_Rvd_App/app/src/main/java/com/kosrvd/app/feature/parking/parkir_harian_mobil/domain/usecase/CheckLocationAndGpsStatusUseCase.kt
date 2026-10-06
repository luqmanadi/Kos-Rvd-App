package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.getOrElse
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.LocationAndGpsStatus
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.LocationRepository
import javax.inject.Inject

class CheckLocationAndGpsStatusUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(): Result<LocationAndGpsStatus, DataError> {
        val permissionResult = locationRepository.isLocationPermissionGranted()
        val gpsResult = locationRepository.isGPSServiceEnabled()

        val isPermissionGranted = permissionResult.getOrElse { return Result.Error(it) }
        val isGpsEnabled = gpsResult.getOrElse { return Result.Error(it) }
        return Result.Success(
            LocationAndGpsStatus(
                isPermissionGranted = isPermissionGranted,
                isGpsEnabled = isGpsEnabled
            )
        )
    }
}