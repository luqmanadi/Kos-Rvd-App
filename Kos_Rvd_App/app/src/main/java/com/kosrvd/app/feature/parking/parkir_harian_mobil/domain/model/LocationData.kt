package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val timestampMillis: Long
)