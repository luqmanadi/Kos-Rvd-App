package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp

@Keep
data class TambahParkirHarianMobil(
    val idZonaParkir: String = "",
    val idPemakai: String = "",
    val namaPemakai: String = "",
    val kamarPemakai: String = "",
    val numberPlate: String = "",
    val carBrand: String = "",
    val carName: String = "",
    val notes: String = "",
    val notesRejected: String = "",
    val startDate: Timestamp = Timestamp.now(),
    val completionDate: Timestamp? = null,
    val parkingStatus: String = "",
    val paymentStatus: String = "",
    val totalCost: Long? = null,
    val createdByRole: String = ""
)
