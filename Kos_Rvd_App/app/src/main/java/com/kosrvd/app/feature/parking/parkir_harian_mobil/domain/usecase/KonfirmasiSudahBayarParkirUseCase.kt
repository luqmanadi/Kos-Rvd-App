package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.google.firebase.Timestamp
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.getOrElse
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import javax.inject.Inject

enum class ConfirmationType {
    COMPLETED_AND_PAID,
    PAID_ONLY
}

class KonfirmasiSudahBayarParkirUseCase @Inject constructor(
    private val checkNetworkUseCase: CheckNetworkUseCase,
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository,
    private val zonerParkirRepository: ZonaParkiranMobilRepository
) {
    suspend operator fun invoke(
        idParkirHarianMobil: String,
        startDate: Timestamp,
        parkingStatus: String,
        paymentStatus: String,
    ): Result<ConfirmationType, DataError> {
        // 1. Cek Koneksi Internet
        if (!checkNetworkUseCase()) {
            return Result.Error(DataError.NETWORK_NO_INTERNET)
        }

        val isSedangParkir = parkingStatus == Constant.SEDANG_PARKIR && paymentStatus == Constant.BELUM_BAYAR

        // 2. Siapkan Data Update & Tipe Konfirmasi
        val (updateDataMap, confirmationType) = if (isSedangParkir) {
            val zonaData = zonerParkirRepository.getZonaParkirOnce().getOrElse {
                return Result.Error(it)
            }
            val completionTimestamp = Timestamp.now()
            val finalTotalCost = calculateCostFromDates(
                startDate = startDate,
                completionDate = completionTimestamp,
                tarifParkirHarian = zonaData.dailyCosts
            )

            val map = mapOf(
                Constant.PARKING_STATUS_FIELD to Constant.SELESAI_PARKIR,
                Constant.PAYMENT_STATUS_FIELD to Constant.SUDAH_BAYAR,
                Constant.COMPLETION_DATE_FIELD to completionTimestamp,
                Constant.TOTAL_COST_FIELD to finalTotalCost
            )
            map to ConfirmationType.COMPLETED_AND_PAID
        } else {
            val map = mapOf(
                Constant.PAYMENT_STATUS_FIELD to Constant.SUDAH_BAYAR
            )
            map to ConfirmationType.PAID_ONLY
        }

        // 3. Eksekusi Update ke Repository
        parkirHarianMobilRepository.updateDataParkirHarianMobil(
            idParkirHarianMobil = idParkirHarianMobil,
            updateDataParkirHarianMobil = updateDataMap
        ).getOrElse { return Result.Error(it) }

        return Result.Success(confirmationType)
    }

    private fun calculateCostFromDates(
        startDate: Timestamp,
        completionDate: Timestamp,
        tarifParkirHarian: Long
    ): Long {
        val diffMillis = maxOf(0L, completionDate.toDate().time - startDate.toDate().time)
        val millisInDay = 24 * 60 * 60 * 1000.0
        val days = kotlin.math.ceil(diffMillis / millisInDay).toLong().coerceAtLeast(1)

        return days * tarifParkirHarian
    }
}