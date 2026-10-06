package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository

import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.TambahParkirHarianMobil
import kotlinx.coroutines.flow.Flow

interface ParkirHarianMobilRepository {
    fun getParkirHarianMobilByIdStream(idParkirHarianMobil: String): Flow<Result<ParkirHarianMobil, DataError>>
    suspend fun updateDataParkirHarianMobil(idParkirHarianMobil: String, updateDataParkirHarianMobil: Map<String, Any?>): Result<Unit, DataError>
    suspend fun deleteParkirHarianMobil(idParkirHarianMobil: String): Result<Unit, DataError>
    suspend fun addParkirHarianMobil(tambahParkirHarianMobil: TambahParkirHarianMobil): Result<Unit, DataError>
    fun getAllParkirHarianMobilStream(): Flow<Result<List<ParkirHarianMobil>, DataError>>
    fun getAllParkirHarianByIdPemakaiStream(idPemakai: String): Flow<Result<List<ParkirHarianMobil>, DataError>>
}