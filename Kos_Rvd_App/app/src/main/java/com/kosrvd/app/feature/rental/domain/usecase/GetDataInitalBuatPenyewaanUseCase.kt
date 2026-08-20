package com.kosrvd.app.feature.rental.domain.usecase

import com.kosrvd.app.core.domain.repository.AccountRepository
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import com.kosrvd.app.feature.rental.domain.model.InitialBuatPenyewaan
import com.kosrvd.app.feature.room.domain.repository.KamarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetDataInitalBuatPenyewaanUseCase @Inject constructor(
    private val kamarRepository: KamarRepository,
    private val accountRepository: AccountRepository,
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository
) {
    operator fun invoke(): Flow<Result<InitialBuatPenyewaan, DataError>> = flow {
        // Fetch one-shot data (list Kamar and list Penghuni)
        val resultKamar = kamarRepository.getAllKamarStatusKosong()
        val resultPenghuni = accountRepository.getAllAccountRolePenghuniStatusAktifAndNomorKamarNull()

        // Handle initial errors from one-shot data
        if (resultKamar is Result.Error) {
            emit(Result.Error(resultKamar.error))
            return@flow
        }
        if (resultPenghuni is Result.Error) {
            emit(Result.Error(resultPenghuni.error))
            return@flow
        }

        val listKamar = (resultKamar as Result.Success).data
        val listPenghuni = (resultPenghuni as Result.Success).data

        // Pipe the realtime parking stream and combine with the cached one-shot data
        zonaParkiranMobilRepository.getZonaParkirStream().collect { parkingResult ->
            when (parkingResult) {
                is Result.Success -> {
                    emit(Result.Success(
                        InitialBuatPenyewaan(
                            listKamar = listKamar,
                            listPenghuni = listPenghuni,
                            infoZoneParking = parkingResult.data
                        )
                    ))
                }
                is Result.Error -> {
                    emit(Result.Error(parkingResult.error))
                }
            }
        }
    }
}
