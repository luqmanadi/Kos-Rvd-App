package com.kosrvd.app.feature.billing.domain.usecase

import com.google.firebase.firestore.FieldValue
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.presentation.navigation.models.ResultTagihan
import com.kosrvd.app.feature.billing.domain.repository.TagihanRepository
import com.kosrvd.app.feature.billing.presentation.components.PaymentType
import javax.inject.Inject

class TolakTagihanUseCase @Inject constructor(
    private val tagihanRepository: TagihanRepository,
    private val checkNetworkUseCase: CheckNetworkUseCase
) {
    suspend operator fun invoke(
        idTagihan: String,
        periodStart: String,
        periodEnd: String,
        jumlahDibayar: Long,
        nomorKamar: String,
        alasanPenolakan: String
    ): Result<ResultTagihan, DataError> {
        if (!checkNetworkUseCase()){
            return Result.Error(DataError.NETWORK_NO_INTERNET)
        }
        val updatePaymentBill = mapOf(
            Constant.PAYMENT_STATUS_FIELD to Constant.BELUM_LUNAS,
            Constant.VERIFICATION_DATE_FIELD to FieldValue.serverTimestamp(),
            Constant.REJECTION_STATEMENT_FIELD to alasanPenolakan,
            Constant.PAYMENT_METHOD to null
        )
        tagihanRepository.updatePaymentBill(
            idTagihan = idTagihan,
            updatePaymentBill = updatePaymentBill
        ).onError { return Result.Error(it)  }

        val resultTagihan = ResultTagihan(
            idTagihan = idTagihan,
            statusTagihan = Constant.BELUM_LUNAS,
            periodStart = periodStart,
            periodEnd = periodEnd,
            jumlahDibayar = jumlahDibayar,
            nomorKamar = nomorKamar,
            alasanPenolakan = alasanPenolakan
        )

        return Result.Success(resultTagihan)
    }
}