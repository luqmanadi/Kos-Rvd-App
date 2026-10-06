package com.kosrvd.app.feature.parking.parkir_harian_mobil.data.constant

import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkingLocationConfig

object ParkingLocationConfigProvider {
    val kosRvd = ParkingLocationConfig(
        latitude = Constant.PARKING_LATITUDE,
        longitude = Constant.PARKING_LONGITUDE,
        radiusMeters = Constant.PARKING_RADIUS
    )
}