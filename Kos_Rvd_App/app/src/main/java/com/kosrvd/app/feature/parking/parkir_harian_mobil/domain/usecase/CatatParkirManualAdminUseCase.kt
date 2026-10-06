package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.google.firebase.Timestamp
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.DataParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.InfoPenghuniParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.TambahParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ConditionParkingCar
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.PaymentParkingStatus
import javax.inject.Inject

class CatatParkirManualAdminUseCase @Inject constructor(
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository,
    private val checkNetworkUseCase: CheckNetworkUseCase
) {
    suspend operator fun invoke(
        idZonaParkir: String,
        infoPenghuniSelected: InfoPenghuniParking?,
        dataParking: DataParking,
        startTimestamp: Timestamp?,
        completionTimestamp: Timestamp?,
        totalCost: Long?,
        parkingStatusCondition: ConditionParkingCar?,
        paymentStatusSelected: PaymentParkingStatus?
    ): Result<Unit, DataError> {
        if (!checkNetworkUseCase()) {
            return Result.Error(DataError.NETWORK_NO_INTERNET)
        }

        if (infoPenghuniSelected == null) {
            return Result.Error(DataError.BUSINESS_RESIDENT_NOT_FOUND)
        }

        val start = startTimestamp ?: return Result.Error(DataError.BUSINESS_DATA_INVALID)
        val parkingStatusFinal = when (parkingStatusCondition) {
            ConditionParkingCar.CAR_PARKED -> Constant.SEDANG_PARKIR
            ConditionParkingCar.CAR_EXIT -> Constant.SELESAI_PARKIR
            null -> return Result.Error(DataError.BUSINESS_DATA_INVALID)
        }

        val paymentStatusFinal = when (paymentStatusSelected) {
            PaymentParkingStatus.PAID -> Constant.SUDAH_BAYAR
            PaymentParkingStatus.NOT_PAID -> Constant.BELUM_BAYAR
            null -> Constant.BELUM_BAYAR
        }

        val completionDateFinal = if (parkingStatusFinal == Constant.SELESAI_PARKIR) completionTimestamp else null
        val totalCostFinal = if (parkingStatusFinal == Constant.SELESAI_PARKIR) totalCost else null

        val model = TambahParkirHarianMobil(
            idZonaParkir = idZonaParkir,
            numberPlate = dataParking.numberPlate,
            carBrand = dataParking.carBrand,
            carName = dataParking.carName,
            notes = dataParking.notes,
            notesRejected = "",
            startDate = start,
            paymentStatus = paymentStatusFinal,
            totalCost = totalCostFinal,
            idPemakai = infoPenghuniSelected.idPemakai,
            namaPemakai = infoPenghuniSelected.namaPemakai,
            kamarPemakai = infoPenghuniSelected.kamarPemakai,
            completionDate = completionDateFinal,
            parkingStatus = parkingStatusFinal,
            createdByRole = Constant.ADMIN_ROLE,
        )

        return parkirHarianMobilRepository.addParkirHarianMobil(model)
    }
}
