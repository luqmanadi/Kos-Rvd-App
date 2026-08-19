package com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.repository.dto

import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId

@Keep
data class ZonaParkiranDto(
    @DocumentId
    val idZonaParkir: String = "",
    val monthlyFee: Long = 0,
    val dailyCosts: Long = 0,
    val capacity: Int = 4,
    val slotDipakaiParkirBulanan: Int = 0,
    val slotDipakaiParkirHarian: Int = 0,
    val slotDipakaiOlehTamuHomestay: Int = 0
)