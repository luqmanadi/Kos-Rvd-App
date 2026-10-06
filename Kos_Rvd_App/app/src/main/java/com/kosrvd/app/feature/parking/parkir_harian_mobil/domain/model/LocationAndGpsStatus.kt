package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model

data class LocationAndGpsStatus(
    val isPermissionGranted: Boolean,
    val isGpsEnabled: Boolean
)
