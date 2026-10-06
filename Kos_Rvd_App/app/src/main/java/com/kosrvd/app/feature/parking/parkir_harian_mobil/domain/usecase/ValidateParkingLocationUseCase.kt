package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import android.location.Location
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.constant.ParkingLocationConfigProvider
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.LocationData
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkingLocationConfig
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ParkingLocationValidation
import javax.inject.Inject

class ValidateParkingLocationUseCase @Inject constructor() {
    operator fun invoke(
        location: LocationData,
        config: ParkingLocationConfig = ParkingLocationConfigProvider.kosRvd
    ): ParkingLocationValidation {

        val distanceMeters = calculateDistance(
            location.latitude,
            location.longitude,
            config.latitude,
            config.longitude
        )

        // 1. Cek Akurasi GPS
        if (location.accuracyMeters > MAX_ACCURACY_METERS) {
            return ParkingLocationValidation.AccuracyTooLow(
                distanceMeters = distanceMeters,
                accuracyMeters = location.accuracyMeters
            )
        }

        // 2. Evaluasi Radius Jarak
        return if (distanceMeters <= config.radiusMeters) {
            ParkingLocationValidation.InsideRadius(
                distanceMeters = distanceMeters,
                accuracyMeters = location.accuracyMeters
            )
        } else {
            ParkingLocationValidation.OutsideRadius(
                distanceMeters = distanceMeters,
                accuracyMeters = location.accuracyMeters
            )
        }
    }

    private fun calculateDistance(
        latitude1: Double,
        longitude1: Double,
        latitude2: Double,
        longitude2: Double
    ): Double {
        val result = FloatArray(1)
        Location.distanceBetween(
            latitude1, longitude1,
            latitude2, longitude2,
            result
        )
        return result[0].toDouble()
    }

    companion object {
        private const val MAX_ACCURACY_METERS = 30f
    }
}