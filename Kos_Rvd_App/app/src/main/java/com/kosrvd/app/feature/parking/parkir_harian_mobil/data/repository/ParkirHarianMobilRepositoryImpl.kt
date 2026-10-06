package com.kosrvd.app.feature.parking.parkir_harian_mobil.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.pipeline.Ordering.Direction
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.data.networking.safeCall
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.asCollectionFlow
import com.kosrvd.app.core.domain.utils.asFlow
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.mappers.toParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.repository.dto.ParkirHarianMobilDto
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.TambahParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ParkirHarianMobilRepositoryImpl @Inject constructor (
    private val db: FirebaseFirestore
): ParkirHarianMobilRepository {
    override fun getAllParkirHarianMobilStream(): Flow<Result<List<ParkirHarianMobil>, DataError>> {
        return db.collection(Constant.PARKIR_HARIAN_MOBIL_COLLECTION)
            .asCollectionFlow<ParkirHarianMobilDto, ParkirHarianMobil>(
                mapper = { it.toParkirHarianMobil() },
                logTag = "Parkir Harian Mobil Repo",
            )
    }

    override fun getParkirHarianMobilByIdStream(idParkirHarianMobil: String): Flow<Result<ParkirHarianMobil, DataError>> {
        return db.collection(Constant.PARKIR_HARIAN_MOBIL_COLLECTION)
            .document(idParkirHarianMobil)
            .asFlow<ParkirHarianMobilDto, ParkirHarianMobil>(
                mapper = {it.toParkirHarianMobil()},
                onNotFound = { DataError.PARKIR_HARIAN_MOBIL_NOT_FOUND},
                onMappingError = { DataError.PARKIR_HARIAN_MOBIL_MAPPING_ERROR}
            )
    }

    override suspend fun updateDataParkirHarianMobil(
        idParkirHarianMobil: String,
        updateDataParkirHarianMobil: Map<String, Any?>
    ): Result<Unit, DataError> {
        return safeCall {
            db.collection(Constant.PARKIR_HARIAN_MOBIL_COLLECTION)
                .document(idParkirHarianMobil)
                .update(updateDataParkirHarianMobil)
                .await()
        }
    }

    override suspend fun deleteParkirHarianMobil(idParkirHarianMobil: String): Result<Unit, DataError> {
        return safeCall {
            db.collection(Constant.PARKIR_HARIAN_MOBIL_COLLECTION)
                .document(idParkirHarianMobil)
                .delete()
                .await()
        }
    }

    override suspend fun addParkirHarianMobil(tambahParkirHarianMobil: TambahParkirHarianMobil): Result<Unit, DataError> {
        return safeCall {
            db.collection(Constant.PARKIR_HARIAN_MOBIL_COLLECTION)
                .add(tambahParkirHarianMobil)
                .await()
        }
    }

    override fun getAllParkirHarianByIdPemakaiStream(idPemakai: String): Flow<Result<List<ParkirHarianMobil>, DataError>> {
        return db.collection(Constant.PARKIR_HARIAN_MOBIL_COLLECTION)
            .whereEqualTo(Constant.ID_PEMAKAI_FIELD,idPemakai)
            .asCollectionFlow<ParkirHarianMobilDto, ParkirHarianMobil>(
                mapper = { it.toParkirHarianMobil() },
                logTag = "Parkir Harian Mobil Repo",
            )
    }

}