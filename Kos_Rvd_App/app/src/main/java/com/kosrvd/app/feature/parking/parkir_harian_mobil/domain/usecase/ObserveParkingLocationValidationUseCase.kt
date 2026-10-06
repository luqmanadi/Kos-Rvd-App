package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.map
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.constant.ParkingLocationConfigProvider
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.LocationRepository
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ParkingLocationValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveParkingLocationValidationUseCase @Inject constructor(
    private val locationRepository: LocationRepository,
    private val validateParkingLocationUseCase: ValidateParkingLocationUseCase
) {
    operator fun invoke(): Flow<Result<ParkingLocationValidation, DataError>> {
        val config = ParkingLocationConfigProvider.kosRvd
        return locationRepository.observeCurrentLocation().map { result ->
            result.map { locationData ->
                validateParkingLocationUseCase(
                    location = locationData,
                    config = config
                )
            }
        }
    }
}