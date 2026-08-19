package com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model

data class ZonaParkiran(
    val idZonaParkir: String,
    val monthlyFee: Long,
    val dailyCosts: Long,
    val capacity: Int,
    val slotDipakaiParkirBulanan: Int,
    val slotDipakaiParkirHarian: Int,
    val slotDipakaiOlehTamuHomestay: Int
){
    val totalSlotTerisi: Int
        get() = slotDipakaiParkirBulanan + slotDipakaiParkirHarian + slotDipakaiOlehTamuHomestay

    val slotTersedia: Int
        get() = (capacity - totalSlotTerisi).coerceAtLeast(0)

    val percentageTerisi: Int
        get() = if (capacity > 0) {
            ((totalSlotTerisi.toDouble() / capacity.toDouble()) * 100).toInt().coerceIn(0, 100)
        } else 0

    val isPenuh: Boolean
        get() = slotTersedia <= 0
}