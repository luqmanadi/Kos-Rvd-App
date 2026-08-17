package com.kosrvd.app.feature.billing.presentation.detail_tagihan

import android.net.Uri
import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.feature.billing.presentation.components.PaymentType
import com.kosrvd.app.feature.billing.presentation.models.DetailTagihanUi

@Immutable
data class DetailTagihanUiState(
    val isLoading: Boolean = true,
    val idTagihan: String = "",
    val detailTagihanUi: DetailTagihanUi? = null,
    val loadError: String? = null,
    val isButtonKirimOrBayarLoading: Boolean = false,
    val isButtonHapusLoading: Boolean = false,
    val isButtonVerifikasiLoading: Boolean = false,
    val isButtonKirimTolakLoading: Boolean = false,
    val isHapusDialogVisible: Boolean = false,
    val isConfirmPaymentMethodCashDialogVisible: Boolean = false,
    val isTolakBottomSheetVisible: Boolean = false,
    val isAlasanPenolakanError: Boolean = false,
    val alasanPenolakanError: UiText? = null,
    val alasanPenolakanShakeTrigger: Int = 0,
    val selectedPaymentMethod: PaymentType = PaymentType.BANK_TRANSFER,
    val proofOfPayment: Uri = Uri.EMPTY,
    val role: Role = Role.EMPTY,
    val isButtonConfirmPaymentCashLoading: Boolean = false
)
