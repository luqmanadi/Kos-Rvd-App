package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import javax.inject.Inject

class DeleteParkirHarianUseCase @Inject constructor(
    private val checkNetworkUseCase: CheckNetworkUseCase,
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository
) {
    suspend operator fun invoke(idParkirHarianMobil: String): Result<Unit, DataError> {
        if (!checkNetworkUseCase()) {
            return Result.Error(DataError.NETWORK_NO_INTERNET)
        }

        return parkirHarianMobilRepository.deleteParkirHarianMobil(idParkirHarianMobil)
    }
}