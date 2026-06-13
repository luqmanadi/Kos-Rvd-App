package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.google.firebase.Timestamp
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.data.source.local.SessionStorage
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.domain.utils.map
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.ListParkirHarianMobilUi
import javax.inject.Inject

class GetListParkirHarianMobilUseCase @Inject constructor(
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository,
    private val sessionStorage: SessionStorage
) {

    private lateinit var result: Result<List<ParkirHarianMobil>, DataError>

    suspend operator fun invoke(): Result<List<ListParkirHarianMobilUi>, DataError> {
        val sessionStorage = sessionStorage.getAuthInfo()

        result = if (sessionStorage.role != Role.ADMIN){
            parkirHarianMobilRepository.getAllParkirHarianMobil()
        } else {
            parkirHarianMobilRepository.getAllParkirHarianByIdPenghuni(sessionStorage.idAkun)
        }

        return result.map { listParkir ->
            val now = Timestamp.now()

            val mappedList = listParkir
                .filter { data ->
                    data.infoPemakai.name.isNotBlank() && data.zoneName.isNotBlank() && data.numberPlate.isNotBlank()
                }
                .map { data ->
                    val calculatedStatus = determineStatus(data, now)

                    ListParkirHarianMobilUi(
                        idParkirHarianMobil = data.idParkirHarianMobil,
                        userName = data.infoPemakai.name,
                        zoneName = data.zoneName,
                        numberPlate = data.numberPlate,
                        status = calculatedStatus
                    )
            }

            mappedList.sortedBy { getStatusSortWeight(it.status) }
        }
    }

    private fun determineStatus(data: ParkirHarianMobil, now: Timestamp): String {
        return when {
            data.cancelledStatus -> Constant.DIBATALKAN
            now < data.startDate -> Constant.DIPESAN
            now <= data.completionDate -> Constant.DIPAKAI
            else -> Constant.SELESAI
        }
    }

    private fun getStatusSortWeight(status: String): Int {
        return when(status) {
            Constant.DIPAKAI -> 1
            Constant.DIPESAN -> 2
            Constant.SELESAI -> 3
            Constant.DIBATALKAN -> 4
            else -> 5
        }
    }
}