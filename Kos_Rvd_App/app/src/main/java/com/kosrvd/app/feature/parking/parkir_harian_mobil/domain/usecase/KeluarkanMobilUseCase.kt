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

class KeluarkanMobilUseCase @Inject constructor(
    private val checkNetworkUseCase: CheckNetworkUseCase,
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository,
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository
) {
    suspend operator fun invoke(
        idParkirHarianMobil: String,
        startDate: Timestamp
    ): Result<Unit, DataError> {
        // 1. Cek Koneksi Internet
        if (!checkNetworkUseCase()) {
            return Result.Error(DataError.NETWORK_NO_INTERNET)
        }

        // 2. Ambil Tarif Terbaru dari Repository Zona Parkir
        val zonaData = zonaParkiranMobilRepository.getZonaParkirOnce().getOrElse {
            return Result.Error(it)
        }
        val tarifParkirHarian = zonaData.dailyCosts

        // 3. Tentukan Completion Date (Saat Ini)
        val completionTimestamp = Timestamp.now()

        // 4. Kalkulasi Total Cost Langsung di UseCase
        val finalTotalCost = calculateCostFromDates(
            startDate = startDate,
            completionDate = completionTimestamp,
            tarifParkirHarian = tarifParkirHarian
        )

        // 5. Update 3 Field di Firestore
        val updateDataMap = mapOf(
            Constant.PARKING_STATUS_FIELD to Constant.SELESAI_PARKIR,
            Constant.COMPLETION_DATE_FIELD to completionTimestamp,
            Constant.TOTAL_COST_FIELD to finalTotalCost
        )

        return parkirHarianMobilRepository.updateDataParkirHarianMobil(
            idParkirHarianMobil = idParkirHarianMobil,
            updateDataParkirHarianMobil = updateDataMap
        )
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