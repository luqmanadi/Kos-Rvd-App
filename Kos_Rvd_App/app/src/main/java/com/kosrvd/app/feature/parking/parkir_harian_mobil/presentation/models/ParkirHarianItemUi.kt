package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models

import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.presentation.utils.takeMaxWords
import com.kosrvd.app.core.presentation.utils.toDisplayDate
import com.kosrvd.app.core.presentation.utils.toRupiahFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.DurationFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.calculateDuration
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.calculateEstimatedCost


data class ParkirHarianItemUi(
    val idParkirHarianMobil: String,
    val idPemakai: String,

    // 1. Teks Terformat Siap Render
    val formattedNamaDanKamar: String? = null, // Admin: "Ahmad Rizki (Kamar 03)"
    val formattedNamaKendaraan: String,        // All: "Toyota Avanza • H 1234 AB"
    val formattedStartDate: String,            // "29 Jun, 19:00 WIB"
    val formattedCompletionDate: String? = null,// "28 Jun, 08:00 WIB" / "25 Juni 2026"
    val formattedDurasi: String,               // All: "14 Jam" atau "12 Jam"
    val formattedCost: String,                 // All: "Rp10.000" (Estimasi / Total)

    // 2. Status untuk Logic Badge & Gaya Visual
    val parkingStatus: String,                 // "ACTIVE", "COMPLETED", "REJECTED"
    val paymentStatus: String,                 // "UNPAID", "PAID", "NOT_APPLICABLE"

    // 3. Catatan Penolakan (Wajib untuk Banner Pink)
    val notesRejected: String                  // Misal: "Ditolak: Kuota zona parkir penuh"
)

data class ParkirHarianResultUi(
    val list: List<ParkirHarianItemUi>,
    val role: Role
)

fun ParkirHarianMobil.toParkirHarianItemUi(
    isAdmin: Boolean, tarifParkirHarian: Long
) : ParkirHarianItemUi {
    val estimatedOrTotalCost = totalCost ?: calculateEstimatedCost(tarifParkirHarian)

    // Format Start Date (Admin: "29 Jun, 19:00 WIB" | Penghuni: "18 Juni 2026, 19:00 WIB")
    val formattedStart = if (isAdmin) {
        this.startDate.toDisplayDate(includeTime = true, isFullMonth = false)
    } else {
        this.startDate.toDisplayDate(includeTime = true, forceYear = true)
    }

    // Format Completion Date (Admin: "28 Jun, 08:00 WIB" | Penghuni: "25 Juni 2026")
    val formattedCompletion = this.completionDate?.let { date ->
        if (isAdmin) {
            date.toDisplayDate(includeTime = true, isFullMonth = false)
        } else {
            // Penghuni hanya butuh tanggal tanpa jam (jam digabung dengan durasi di UI)
            date.toDisplayDate(includeTime = false, forceYear = true, isFullMonth = true)
        }
    }

    return ParkirHarianItemUi(
        idParkirHarianMobil = this.idParkirHarianMobil,
        idPemakai = this.idPemakai,
        formattedNamaDanKamar = if (isAdmin) "${this.namaPemakai.takeMaxWords(2)} (Kamar ${this.kamarPemakai})" else null,
        formattedNamaKendaraan = "${this.carBrand} ${this.carName} • ${this.numberPlate}",
        formattedStartDate = formattedStart,
        formattedCompletionDate = formattedCompletion,
        formattedDurasi = calculateDuration(DurationFormat.COMPACT),
        formattedCost = estimatedOrTotalCost.toRupiahFormat(),
        parkingStatus = this.parkingStatus,
        paymentStatus = this.paymentStatus,
        notesRejected = this.notesRejected
    )
}
