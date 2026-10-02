package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.location

sealed interface ParkingLocationValidation {

    data object NotChecked :
        ParkingLocationValidation

    data object WaitingForLocation :
        ParkingLocationValidation

    data class InsideRadius(
        val distanceMeters: Double,
        val accuracyMeters: Float
    ) : ParkingLocationValidation

    data class OutsideRadius(
        val distanceMeters: Double,
        val accuracyMeters: Float
    ) : ParkingLocationValidation

    data class AccuracyTooLow(
        val distanceMeters: Double,
        val accuracyMeters: Float
    ) : ParkingLocationValidation
}