package com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository

import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import kotlinx.coroutines.flow.Flow

interface ZonaParkiranMobilRepository {
    suspend fun getAllZonaParkiranMobilStatusKosong(): Result<List<ZonaParkiran>, DataError>
    suspend fun getZonaParkirStream(): Flow<Result<ZonaParkiran, DataError>>
    suspend fun updateSlotTamu(updateSlot: Int): Result<Unit, DataError>
    suspend fun updateTarif(tarifBulanan: Long, tarifHarian: Long): Result<Unit, DataError>
}