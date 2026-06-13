package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model

import com.google.firebase.Timestamp
import com.kosrvd.app.feature.rental.domain.model.InfoPenghuni

data class ParkirHarianMobil(
    val idParkirHarianMobil: String,
    val idZonaParkir: String,
    val infoPemakai: InfoPenghuni,
    val zoneName: String,
    val numberPlate: String,
    val carBrand: String,
    val carName: String,
    val notes: String?,
    val startDate: Timestamp,
    val completionDate: Timestamp,
    val proofOfPayment: String?,
    val paymentStatus: String,
    val totalCost: Long,
    val cancelledStatus: Boolean
)
