package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.kosrvd.app.core.data.source.local.SessionStorage
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.domain.utils.getOrElse
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.sortParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.ParkirHarianResultUi
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.toParkirHarianItemUi
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetParkirHarianMobilListUseCase @Inject constructor(
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository,
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository,
    private val sessionStorage: SessionStorage
) {
    operator fun invoke(): Flow<Result<ParkirHarianResultUi, DataError>>{
        return flow {
            val currentUser = sessionStorage.getAuthInfo()
            val role = currentUser.role
            val isAdmin = role == Role.ADMIN

            val stream = combine(
                if (isAdmin) parkirHarianMobilRepository.getAllParkirHarianMobilStream()
                else parkirHarianMobilRepository.getAllParkirHarianByIdPemakaiStream(currentUser.idAkun),
                zonaParkiranMobilRepository.getZonaParkirStream()
            ) { parkirResult, zonaResult ->
                val listParkir = parkirResult.getOrElse { return@combine Result.Error(it) }
                val tarifParkir = zonaResult.getOrElse { return@combine Result.Error(it) }.dailyCosts

                val uiList = listParkir
                    .sortParkirHarianMobil()
                    .map { domain -> domain.toParkirHarianItemUi(isAdmin = isAdmin, tarifParkirHarian = tarifParkir) }

                Result.Success(
                    ParkirHarianResultUi(
                        list = uiList,
                        role = role
                    )
                )
            }

            emitAll(stream)
        }
    }
}