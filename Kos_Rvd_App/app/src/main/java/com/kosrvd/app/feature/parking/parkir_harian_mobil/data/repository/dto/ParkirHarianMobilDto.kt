package com.kosrvd.app.feature.parking.parkir_harian_mobil.data.repository.dto

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.kosrvd.app.feature.rental.domain.model.InfoPenghuni

@Keep
data class ParkirHarianMobilDto(
    @DocumentId
    val idParkirHarianMobil: String = "",
    val idZonaParkir: String = "",
    val infoPemakai: InfoPenghuni = InfoPenghuni("", ""),
    val zoneName: String = "",
    val numberPlate: String = "",
    val carBrand: String = "",
    val carName: String = "",
    val notes: String? = null,
    val startDate: Timestamp = Timestamp.now(),
    val completionDate: Timestamp = Timestamp.now(),
    val proofOfPayment: String? = null,
    val paymentStatus: String = "",
    val totalCost: Long = 0,
    val cancelledStatus: Boolean = false
)