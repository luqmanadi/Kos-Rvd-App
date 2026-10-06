package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.kosrvd.app.core.data.source.local.SessionStorage
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.getOrElse
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.DetailParkirHarianMobilResultUi
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.toDetailParkirHarianMobilUi
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetDetailParkirHarianUseCase @Inject constructor(
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository,
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository,
    private val sessionStorage: SessionStorage
) {
    operator fun invoke(idParkirHarian: String): Flow<Result<DetailParkirHarianMobilResultUi, DataError>> {
        return flow {
            val currentUser = sessionStorage.getAuthInfo()
            val role = currentUser.role

            val stream = combine(
                parkirHarianMobilRepository.getParkirHarianMobilByIdStream(idParkirHarian),
                zonaParkiranMobilRepository.getZonaParkirStream()
            ) { parkirResult, zonaResult ->
                val parkir = parkirResult.getOrElse { return@combine Result.Error(it) }
                val tarifParkir = zonaResult.getOrElse { return@combine Result.Error(it) }.dailyCosts

                val uiData = parkir.toDetailParkirHarianMobilUi(tarifParkir)

                Result.Success(
                    DetailParkirHarianMobilResultUi(
                        uiData = uiData,
                        role = role,
                        tarifParkir = tarifParkir,
                        domainData = parkir
                    )
                )
            }
            emitAll(stream)
        }
    }
}