package com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.usecase

import com.google.firebase.Timestamp
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.map
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import javax.inject.Inject

class CheckParkingZoneUsageByDailyParkingUseCase @Inject constructor(
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository
) {
    suspend operator fun invoke(idZonaParkir: String): Result<Boolean, DataError>{
        val now = Timestamp.now()
        return parkirHarianMobilRepository.getAllParkirHarianMobilCancelledStatusFalse().map { list ->
            list.any { 
                it.idZonaParkir == idZonaParkir && it.completionDate >= now 
            }
        }
    }
}
