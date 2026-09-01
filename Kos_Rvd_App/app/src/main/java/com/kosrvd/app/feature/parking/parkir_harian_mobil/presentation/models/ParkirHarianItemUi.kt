package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models

import com.google.firebase.Timestamp

data class ParkirHarianAdminUi(
    val idParkirHarianMobil: String,
    val idPemakai: String,
    val namaPemakai: String,
    val kamarPemakai: String,
    val numberPlate: String,
    val carBrand: String,
    val carName: String,
    val startDate: Timestamp,
    val completionDate: Timestamp?,
    val parkingStatus: String,
    val paymentStatus: String,
    val totalCost: Long?
){

}
