package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.tambah_parkir_harian_mobil

import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.core.presentation.utils.toDayMonthShortAndYear
import com.kosrvd.app.core.presentation.utils.toRupiahFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.constant.ParkingLocationConfigProvider
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.InfoPenghuniParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ActivePicker
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ConditionParkingCar
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.DateTimeUtils
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.PaymentParkingStatus
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import java.util.concurrent.TimeUnit
import kotlin.comparisons.maxOf

@Immutable
data class CheckInOrCatatParkirHarianMobilUiState(
    val isLoadingPage: Boolean = false,
    val isButtonSubmitLoading: Boolean = false,
    val loadError: String? = null,
    val zonaParkiran: ZonaParkiran? = null,
    val role: Role = Role.EMPTY,
    // Fill Date & Time (Dipisah antara Date Millis & Time Int)
    val selectedStartDate: Long? = null, // Millis UTC dari DatePicker
    val selectedStartHour: Int? = null,  // Hour (0-23)
    val selectedStartMinute: Int? = null,// Minute (0-59)

    val selectedCompletionDate: Long? = null,
    val selectedCompletionHour: Int? = null,
    val selectedCompletionMinute: Int? = null,
    val completionTimeError: String? = null,
    // selected Penghuni
    val listDataPenghuni: List<InfoPenghuniParking> = emptyList(),
    val selectedPenghuni: InfoPenghuniParking? = null,
    val selectedPenghuniError: UiText? = null,
    val isSelectedPenghuniError: Boolean = false,
    // data role penghuni
    val dataRolePenghuni: InfoPenghuniParking? = null,
    // fill data mandatory parking
    val numberPlate: String = "",
    val numberPlateError: UiText? = null,
    val isNumberPlateError: Boolean = false,
    val carBrand: String = "",
    val carBrandError: UiText? = null,
    val isCarBrandError: Boolean = false,
    val carName: String = "",
    val carNameError: UiText? = null,
    val isCarNameError: Boolean = false,
    val notes: String = "",
    // total calculate for admin
    // selected for admin
    val selectedStatusParking: ConditionParkingCar? = null,
    val selectedPaymentStatus: PaymentParkingStatus? = null,
    // permission for penghuni
    val hasLocationAccess: Boolean = false,
    val hasGpsActive: Boolean = false,
    // Status Banner Location
    val locationBannerState: LocationBannerState = LocationBannerState.LoadingPermissionOrGps,
    val maxRadiusMeters: Int = ParkingLocationConfigProvider.kosRvd.radiusMeters.toInt(),
    // dialog show condition
    val activePicker: ActivePicker? = null,
){
    // Computed Property: Timestamp Hasil Combine
    val startTimestamp: Timestamp?
        get() = DateTimeUtils.combineToTimestamp(
            selectedStartDate, selectedStartHour, selectedStartMinute
        )

    val completionTimestamp: Timestamp?
        get() = DateTimeUtils.combineToTimestamp(
            selectedCompletionDate, selectedCompletionHour, selectedCompletionMinute
        )

    val selectedStartDateFormat: String
        get() {
            return this.selectedStartDate?.toDayMonthShortAndYear() ?: "Pilih Tanggal"
        }

    val selectedCompletionDateFormat: String
        get() {
            return this.selectedCompletionDate?.toDayMonthShortAndYear() ?: "Pilih Tanggal"
        }

    val selectedStartTimeFormat: String
        get() = if (this.selectedStartHour != null && this.selectedStartMinute != null) {
            "${this.selectedStartHour.toString().padStart(2, '0')}:${this.selectedStartMinute.toString().padStart(2, '0')}"
        } else {
            "Pilih Waktu"
        }

    val selectedCompletionTimeFormat: String
        get() = if (this.selectedCompletionHour != null && this.selectedCompletionMinute != null) {
            "${this.selectedCompletionHour.toString().padStart(2, '0')}:${this.selectedCompletionMinute.toString().padStart(2, '0')}"
        } else {
            "Pilih Waktu"
        }

    val isButtonSubmitEnabled: Boolean
        get() {
            if (isLoadingPage || isButtonSubmitLoading) return false

            val isFormFilled = numberPlate.isNotBlank() && !isNumberPlateError &&
                    carBrand.isNotBlank() && !isCarBrandError &&
                    carName.isNotBlank() && !isCarNameError

            if (!isFormFilled) return false

            return when (role) {
                Role.ADMIN -> {
                    val isPenghuniValid = selectedPenghuni != null
                    val isPaymentValid = selectedPaymentStatus != null

                    when (selectedStatusParking) {
                        ConditionParkingCar.CAR_PARKED -> {
                            isPenghuniValid && isPaymentValid && startTimestamp != null
                        }
                        ConditionParkingCar.CAR_EXIT -> {
                            val isTimeValid = startTimestamp != null && completionTimestamp != null &&
                                    completionTimestamp!!.seconds > startTimestamp!!.seconds
                            isPenghuniValid && isPaymentValid && isTimeValid
                        }
                        null -> false
                    }
                }

                Role.PENGHUNI -> {
                    // Penghuni Wajib berada dalam radius
                    locationBannerState is LocationBannerState.InsideRadius
                }

                Role.EMPTY -> false
            }
        }

    // 2. Format Teks Total Durasi Parkir
    val durationParking: String
        get() {
            val start = startTimestamp?.toDate()?.time
            val end = completionTimestamp?.toDate()?.time

            return when {
                start != null && end != null -> {
                    if (end <= start) {
                        "Waktu Keluar Harus Lebih Lambat"
                    } else {
                        val diffMillis = end - start
                        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis)
                        val totalHours = TimeUnit.MILLISECONDS.toHours(diffMillis)
                        val days = totalHours / 24
                        val remainingHours = totalHours % 24
                        val remainingMinutes = totalMinutes % 60

                        when {
                            days > 0 -> "$days Hari $remainingHours Jam $remainingMinutes Menit"
                            totalHours > 0 -> "$totalHours Jam $remainingMinutes Menit"
                            else -> "$totalMinutes Menit"
                        }
                    }
                }
                start == null && end == null -> "Tanggal & Waktu Belum Lengkap"
                start == null -> "Tanggal & Waktu Masuk Belum Lengkap"
                else -> "Tanggal & Waktu Keluar Belum Lengkap"
            }
        }

    // 3. Kalkulasi Total Biaya (Mengembalikan Long? untuk Simpan ke Database)
    val totalCost: Long?
        get() {
            val start = startTimestamp?.toDate()?.time ?: return null
            val end = completionTimestamp?.toDate()?.time ?: return null
            val dailyTariff = zonaParkiran?.dailyCosts ?: return null

            // Mencegah hitungan jika waktu selesai tidak valid
            if (end <= start) return null

            val diffMillis = end - start
            val millisInDay = 24 * 60 * 60 * 1000.0

            // Pembulatan ke atas: 1 menit s.d. 24 jam = 1 hari tarif
            val days = kotlin.math.ceil(diffMillis / millisInDay).toLong().coerceAtLeast(1)

            return days * dailyTariff
        }

    val totalCostFormatted: String
        get() = totalCost?.toRupiahFormat() ?: 0L.toRupiahFormat()

}


sealed interface LocationBannerState {
    data object Hidden : LocationBannerState
    data object LoadingPermissionOrGps : LocationBannerState
    data object BothDisabled : LocationBannerState      // Gambar 30, 31
    data object PermissionDenied : LocationBannerState  // Izin Apps Mati
    data object GpsDisabled : LocationBannerState       // GPS HP Mati
    data object Checking : LocationBannerState          // Gambar 28 (Loading Lokasi)
    data class InsideRadius(val distanceMeters: Int, val accuracyMeters: Int) : LocationBannerState // Gambar 29
    data class OutsideRadius(val distanceMeters: Int, val accuracyMeters: Int) : LocationBannerState // Gambar 26, 27
    data class Error(val message: String) : LocationBannerState // Untuk Retry
}