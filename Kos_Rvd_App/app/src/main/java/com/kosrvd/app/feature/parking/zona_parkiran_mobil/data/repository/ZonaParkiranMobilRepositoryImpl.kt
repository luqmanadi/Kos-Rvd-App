package com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.data.constant.ErrorMessages
import com.kosrvd.app.core.data.networking.safeCall
import com.kosrvd.app.core.data.networking.toObjectListOrThrow
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.asFlow
import com.kosrvd.app.core.domain.utils.map
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.mappers.toZonaParkiran
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.mappers.toZonaParkiranList
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.repository.dto.ZonaParkiranDto
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ZonaParkiranMobilRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
): ZonaParkiranMobilRepository {

    override suspend fun getZonaParkirStream(): Flow<Result<ZonaParkiran, DataError>> {
        return db.collection(Constant.ZONA_PARKIRAN_COLLECTION)
            .document(Constant.ZONA_PARKIR_KOS)
            .asFlow<ZonaParkiranDto, ZonaParkiran>(
                mapper = {it.toZonaParkiran()},
                onNotFound = { DataError.ZONA_PARKIRAN_MOBIL_NOT_FOUND},
                onMappingError = { DataError.ZONA_PARKIRAN_MOBIL_MAPPING_ERROR}
            )
    }

    override suspend fun updateSlotTamu(updateSlot: Int): Result<Unit, DataError> {
        return safeCall {
            db.collection(Constant.ZONA_PARKIRAN_COLLECTION)
                .document(Constant.ZONA_PARKIR_KOS)
                .update(Constant.SLOT_DIPAKAI_OLEH_TAMU_HOMESTAY, updateSlot)
                .await()
        }
    }

    override suspend fun updateTarif(tarifBulanan: Long, tarifHarian: Long): Result<Unit, DataError> {
        val dataUpdate = mapOf(
            Constant.MONTHLY_FEE_FIELD to tarifBulanan,
            Constant.DAILY_COSTS_FIELD to tarifHarian
        )
        return safeCall {
            db.collection(Constant.ZONA_PARKIRAN_COLLECTION)
                .document(Constant.ZONA_PARKIR_KOS)
                .update(dataUpdate)
                .await()
        }
    }

    override suspend fun getAllZonaParkiranMobilStatusKosong(): Result<List<ZonaParkiran>, DataError> {
        return safeCall {
            db.collection(Constant.ZONA_PARKIRAN_COLLECTION)
                .whereEqualTo(Constant.STATUS_FIELD, Constant.KOSONG)
                .get()
                .await()
                .toObjectListOrThrow<ZonaParkiranDto>(
                    mappingErrorMessage = ErrorMessages.ZONA_PARKIRAN_MOBIL_MAPPING_ERROR
                )
        }.map { it.toZonaParkiranList() }
    }
}