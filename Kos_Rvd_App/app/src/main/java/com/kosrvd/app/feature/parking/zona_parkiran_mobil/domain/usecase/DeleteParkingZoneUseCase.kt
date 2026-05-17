package com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.usecase

import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.getOrElse
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import javax.inject.Inject

class DeleteParkingZoneUseCase @Inject constructor(
    private val checkParkirZoneUsageByDailyParkingUseCase: CheckParkingZoneUsageByDailyParkingUseCase,
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository
) {
    suspend operator fun invoke(
        idZonaParkir: String
    ): Result<Unit, DataError> {
        val resultCheckParkingZoneUsageByDailyParking = checkParkirZoneUsageByDailyParkingUseCase(idZonaParkir)
            .getOrElse { return Result.Error(it) }
        
        if (resultCheckParkingZoneUsageByDailyParking){
            return Result.Error(DataError.ZONA_PARKIRAN_DIPAKAI_TIDAK_BISA_DIHAPUS)
        }

        return zonaParkiranMobilRepository.deleteZonaParkiranMobil(idZonaParkir)
    }
}