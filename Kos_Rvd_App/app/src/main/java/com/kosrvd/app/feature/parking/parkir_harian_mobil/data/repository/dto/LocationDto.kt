package com.kosrvd.app.feature.parking.parkir_harian_mobil.data.repository.dto

import android.location.Location
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.LocationData

fun Location.toLocationData(): LocationData{
    return LocationData(
        latitude = this.latitude,
        longitude = this.longitude,
        accuracyMeters = this.accuracy,
        timestampMillis = this.time
    )
}