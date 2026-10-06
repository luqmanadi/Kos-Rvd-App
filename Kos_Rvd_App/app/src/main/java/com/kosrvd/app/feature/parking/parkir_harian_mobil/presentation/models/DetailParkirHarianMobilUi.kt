package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models

import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil
import com.kosrvd.app.core.presentation.utils.toFormattedIndonesianDate
import com.kosrvd.app.core.presentation.utils.toFullIndonesianDateTime
import com.kosrvd.app.core.presentation.utils.toNumberRoomFormat
import com.kosrvd.app.core.presentation.utils.toRupiahFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.DurationFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.calculateDuration
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.calculateEstimatedCost

data class DetailParkirHarianMobilUi(
    val idParkirHarianMobil: String,
    val idZonaParkir: String,
    val idPemakai: String,
    val namaPemakai: String,
    val formattedKamarPemakai: String,
    val numberPlate: String,
    val carBrand: String,
    val carName: String,
    val notes: String,
    val notesRejected: String,
    val formattedStartDate: String,
    val formattedCompletionDate: String? = null, // Null jika masih parkir / ditolak
    val formattedDuration: String,
    val parkingStatus: String,
    val paymentStatus: String,
    val formattedCost: String,                   // Live Estimasi atau Total Resmi ("Rp10.000")
)

data class DetailParkirHarianMobilResultUi(
    val uiData: DetailParkirHarianMobilUi,
    val domainData: ParkirHarianMobil,
    val role: Role,
    val tarifParkir: Long
)

fun ParkirHarianMobil.toDetailParkirHarianMobilUi(
    tarifParkirHarian: Long
): DetailParkirHarianMobilUi {
    val currentCost = this.totalCost ?: calculateEstimatedCost(tarifParkirHarian)

    return DetailParkirHarianMobilUi(
        idParkirHarianMobil = this.idParkirHarianMobil,
        idZonaParkir = this.idZonaParkir,
        numberPlate = this.numberPlate,
        carBrand = this.carBrand,
        carName = this.carName,
        notes = this.notes,
        paymentStatus = this.paymentStatus,
        idPemakai = this.idPemakai,
        namaPemakai = this.namaPemakai,
        formattedKamarPemakai = this.kamarPemakai.toNumberRoomFormat(),
        notesRejected = this.notesRejected,
        parkingStatus = this.parkingStatus,
        formattedStartDate = this.startDate.toFullIndonesianDateTime(),
        formattedCompletionDate = this.completionDate?.toFullIndonesianDateTime(),
        formattedDuration = calculateDuration(DurationFormat.DETAILED),
        formattedCost = currentCost.toRupiahFormat(),
    )
}
