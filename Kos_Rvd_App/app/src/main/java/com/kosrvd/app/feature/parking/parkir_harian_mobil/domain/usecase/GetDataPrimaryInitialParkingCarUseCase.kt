package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.kosrvd.app.core.data.source.local.SessionStorage
import com.kosrvd.app.core.domain.repository.AccountRepository
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.domain.utils.getOrElse
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.mappers.toInfoPenghuniParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.CheckInOrCatatParkirHarianMobilContext
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetDataPrimaryInitialParkingCarUseCase @Inject constructor(
    private val sessionStorage: SessionStorage,
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository,
    private val accountRepository: AccountRepository
) {
    operator fun invoke(): Flow<Result<CheckInOrCatatParkirHarianMobilContext, DataError>> {
        return flow {
            val authInfo = sessionStorage.getAuthInfo()
            when(authInfo.role){
                Role.ADMIN -> {
                    emitAll(
                        observeContextForAdmin()
                    )
                }
                Role.PENGHUNI -> {
                    emitAll(
                        observeContextForPenghuni(authInfo.idAkun)
                    )
                }
                Role.EMPTY -> {
                    emit(Result.Error(DataError.BUSINESS_USER_NOT_LOGGED_IN))
                }
            }
        }
    }

    private fun observeContextForPenghuni(
        idAkun: String
    ): Flow<Result<CheckInOrCatatParkirHarianMobilContext, DataError>> {
        return flow {
            val accountPenghuni = accountRepository.getAccountById(idAkun).getOrElse {
                emit(Result.Error(it))
                return@flow
            }
            zonaParkiranMobilRepository.getZonaParkirStream().collect { result->
                result.onSuccess {data ->
                    val context = CheckInOrCatatParkirHarianMobilContext(
                        role = Role.PENGHUNI,
                        zonaParkiran = data,
                        infoPenghuni = accountPenghuni.toInfoPenghuniParking(),
                        listPenghuni = emptyList()
                    )
                    emit(Result.Success(context))
                }.onError { error ->
                    emit(Result.Error(error))
                }
            }
        }
    }

    private fun observeContextForAdmin(): Flow<Result<CheckInOrCatatParkirHarianMobilContext, DataError>> {
        return flow {
            val listPenghuni = accountRepository.getAllAccountWithRolePenghuniStatusIsAktifForAdmin().getOrElse {
                emit(Result.Error(it))
                return@flow
            }.filter {
                it.dataPenghuni?.numberRoom != null
            }.map { it.toInfoPenghuniParking() }

            zonaParkiranMobilRepository.getZonaParkirStream().collect { result ->
               result.onSuccess { data ->
                   val context = CheckInOrCatatParkirHarianMobilContext(
                       role = Role.ADMIN,
                       zonaParkiran = data,
                       infoPenghuni = null,
                       listPenghuni = listPenghuni
                   )
                   emit(Result.Success(context))
               }.onError { error ->
                   emit(Result.Error(error))
               }
           }
        }
    }
}