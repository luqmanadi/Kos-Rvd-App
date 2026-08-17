package com.kosrvd.app.feature.billing.domain.usecase

import com.google.firebase.firestore.FieldValue
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.repository.StorageRepository
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.feature.billing.domain.repository.TagihanRepository
import com.kosrvd.app.feature.billing.presentation.components.PaymentType
import com.kosrvd.app.presentation.navigation.models.ResultTagihan
import javax.inject.Inject

class BayarTagihanMethodTunaiLangsungLunasUseCase @Inject constructor(
    private val tagihanRepository: TagihanRepository,
    private val checkNetworkUseCase: CheckNetworkUseCase,
    private val storageRepository: StorageRepository
) {
    suspend operator fun invoke(
        idTagihan: String,
        periodStart: String,
        periodEnd: String,
        jumlahDibayar: Long,
        nomorKamar: String,
        buktiPembayaranSebelumnya: String? = null
    ): Result<ResultTagihan, DataError>{
        if (!checkNetworkUseCase()){
            return Result.Error(DataError.NETWORK_NO_INTERNET)
        }
        if (buktiPembayaranSebelumnya != null){
            storageRepository.deleteImageReferenceUrlImage(buktiPembayaranSebelumnya).onError { return Result.Error(it) }
        }

        val updatePaymentBill = mapOf(
            Constant.PAYMENT_STATUS_FIELD to Constant.LUNAS,
            Constant.VERIFICATION_DATE_FIELD to FieldValue.serverTimestamp(),
            Constant.DATE_PAID_OFF_FIELD to FieldValue.serverTimestamp(),
            Constant.REJECTION_STATEMENT_FIELD to null,
            Constant.PROOF_OF_PAYMENT_FIELD to null,
            Constant.DATE_UPLOAD_PROOF_FIELD to null,
            Constant.PAYMENT_METHOD to PaymentType.CASH
        )

        tagihanRepository.updatePaymentBill(
            idTagihan = idTagihan,
            updatePaymentBill = updatePaymentBill
        ).onError { return Result.Error(it)  }

        val resultTagihan = ResultTagihan(
            idTagihan = idTagihan,
            periodStart = periodStart,
            periodEnd = periodEnd,
            jumlahDibayar = jumlahDibayar,
            nomorKamar = nomorKamar,
            statusTagihan = Constant.LUNAS
        )

        return Result.Success(resultTagihan)
    }
}