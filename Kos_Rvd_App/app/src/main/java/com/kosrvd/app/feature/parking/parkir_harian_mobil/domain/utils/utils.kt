package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils

import com.google.firebase.Timestamp
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit

fun ParkirHarianMobil.calculateEstimatedCost(tarifParkirHarian: Long = 10_000L): Long {
    // 1. Jika sudah ada totalCost resmi dari database, pakai nilainya langsung
    if (totalCost != null) return totalCost

    // 2. Ambil waktu mulai dan selesai
    val startTime = this.startDate.toDate().time
    val endTime = (this.completionDate ?: Timestamp.now()).toDate().time
    val diffMillis = maxOf(0L, endTime - startTime)

    // 3. Konversi milidetik ke hari (1 hari = 86.400.000 ms)
    val millisInDay = 24 * 60 * 60 * 1000.0

    // ceil: 1 menit s.d. 24 jam = 1 hari | 24 jam 1 menit s.d. 48 jam = 2 hari
    val days = kotlin.math.ceil(diffMillis / millisInDay).toLong().coerceAtLeast(1)

    return days * tarifParkirHarian
}

fun List<ParkirHarianMobil>.sortParkirHarianMobil(): List<ParkirHarianMobil> {
    return this.sortedWith(
        compareBy<ParkirHarianMobil> { item ->
            when (item.parkingStatus) {
                Constant.SEDANG_PARKIR -> 1
                Constant.SELESAI_PARKIR if item.paymentStatus == Constant.BELUM_BAYAR -> 2
                Constant.SELESAI_PARKIR if item.paymentStatus == Constant.SUDAH_BAYAR -> 3
                else -> 4
            }
        }.thenByDescending { it.startDate }
    )
}

enum class DurationFormat {
    COMPACT,  // Untuk Card List: "14 Jam" atau "45 Menit"
    DETAILED  // Untuk Halaman Detail: "1 Hari 2 Jam 15 Menit"
}

fun ParkirHarianMobil.calculateDuration(
    format: DurationFormat = DurationFormat.COMPACT
): String {
    // 1. Ambil end time (Completion Date atau Waktu Sekarang jika masih aktif)
    val startTime = this.startDate.toDate().time
    val endTime = (this.completionDate ?: Timestamp.now()).toDate().time

    // Mencegah nilai negatif jika selisih waktu tidak valid
    val diffMillis = maxOf(0L, endTime - startTime)

    // 2. Kalkulasi Unit Waktu
    val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis)
    val totalHours = TimeUnit.MILLISECONDS.toHours(diffMillis)
    val days = totalHours / 24
    val remainingHours = totalHours % 24
    val remainingMinutes = totalMinutes % 60

    // 3. Output Berdasarkan Format
    return when (format) {
        DurationFormat.COMPACT -> {
            if (totalHours < 1) {
                "$totalMinutes Menit"
            } else {
                "$totalHours Jam"
            }
        }
        DurationFormat.DETAILED -> {
            when {
                days > 0 -> "$days Hari $remainingHours Jam $remainingMinutes Menit"
                totalHours > 0 -> "$totalHours Jam $remainingMinutes Menit"
                else -> "$totalMinutes Menit"
            }
        }
    }
}

enum class ConditionParkingCar{
    CAR_PARKED, CAR_EXIT
}

enum class PaymentParkingStatus {
    PAID, NOT_PAID
}

enum class ParkingStatus {
    SEDANG_PARKIR,
    SELESAI_PARKIR,
    DITOLAK
}

enum class PaymentStatus {
    SUDAH_BAYAR,
    BELUM_BAYAR,
    TIDAK_BERLAKU
}

enum class ActivePicker {
    START_DATE,
    START_TIME,
    COMPLETION_DATE,
    COMPLETION_TIME
}

enum class TypeDateTime {
    WAKTU_MULAI,
    WAKTU_AKHIR
}

object DateTimeUtils {

    /**
     * Menggabungkan UTC Date Millis dari Material 3 DatePicker
     * dan Hour/Minute dari TimePicker menjadi Firebase Timestamp
     */
    fun combineToTimestamp(
        dateMillisUtc: Long?,
        hour: Int?,
        minute: Int?,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Timestamp? {
        if (dateMillisUtc == null || hour == null || minute == null) return null

        // 1. Convert Date Millis UTC dari DatePicker ke LocalDate
        val localDate = Instant.ofEpochMilli(dateMillisUtc)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()

        // 2. Buat LocalTime dari jam dan menit
        val localTime = LocalTime.of(hour, minute)

        // 3. Gabungkan jadi LocalDateTime
        val localDateTime = LocalDateTime.of(localDate, localTime)

        // 4. Ubah ke Instant berbasis zona waktu lokal HP (misal: Asia/Jakarta - WIB)
        val instant = localDateTime.atZone(zoneId).toInstant()

        return Timestamp(instant.epochSecond, instant.nano)
    }

    /**
     * Konversi Timestamp kembali ke Epoch Millis untuk pemicu DatePicker
     */
    fun Timestamp.toLocalDateMillisUtc(): Long {
        val localDate = this.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        return localDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
}
