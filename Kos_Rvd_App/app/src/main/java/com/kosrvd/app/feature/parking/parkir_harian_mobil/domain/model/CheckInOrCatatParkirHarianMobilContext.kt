package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model

import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ParkingLocationValidation
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran

data class CheckInOrCatatParkirHarianMobilContext(
    val role: Role,
    val zonaParkiran: ZonaParkiran,
    val infoPenghuni: InfoPenghuniParking? = null,
    val listPenghuni: List<InfoPenghuniParking> = emptyList()
)
