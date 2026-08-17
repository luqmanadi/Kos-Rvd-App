package com.kosrvd.app.feature.billing.presentation.detail_tagihan

import android.net.Uri
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.kosrvd.app.core.data.source.local.SessionStorage
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.ImageCompressor
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.TypeResult
import com.kosrvd.app.core.presentation.utils.toDayMonthShortAndYear
import com.kosrvd.app.feature.billing.domain.repository.TagihanRepository
import com.kosrvd.app.feature.billing.domain.usecase.BayarTagihanMethodTransferLangsungLunasUseCase
import com.kosrvd.app.feature.billing.domain.usecase.BayarTagihanMethodTunaiLangsungLunasUseCase
import com.kosrvd.app.feature.billing.domain.usecase.BayarTagihanUseCase
import com.kosrvd.app.feature.billing.domain.usecase.TolakTagihanUseCase
import com.kosrvd.app.feature.billing.domain.usecase.VerifikasiTagihanUseCase
import com.kosrvd.app.feature.billing.presentation.components.PaymentType
import com.kosrvd.app.feature.billing.presentation.models.toDetailTagihanUi
import com.kosrvd.app.presentation.navigation.NavigationScreen
import com.kosrvd.app.presentation.navigation.models.ResultTagihan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DetailTagihanEvents{
    data object NavigateBack: DetailTagihanEvents
    data class NavigateToPreviewImage(val imageUri: Uri): DetailTagihanEvents
    data class NavigateToResult (val typeResult: TypeResult, val resultTagihan: ResultTagihan) : DetailTagihanEvents
    data class ShowSnackBarError(val message: String) : DetailTagihanEvents
    data object NavigateBackToSendDeleteSnackBar: DetailTagihanEvents
}

sealed interface DetailTagihanActions {
    data object NavigateBack: DetailTagihanActions
    data class UpdateProofOfPayment(val imageUri: Uri): DetailTagihanActions
    data object TryAgain: DetailTagihanActions
    data class NavigateToPreviewImage(val imageUri: Uri): DetailTagihanActions
    data object BayarOrKirimTagihan: DetailTagihanActions
    data object VerifikasiPembayaranTagihan: DetailTagihanActions
    data object KirimTolakPembayaranTagihan: DetailTagihanActions
    data object HapusTagihan: DetailTagihanActions
    data object ShowHapusDialog: DetailTagihanActions
    data object DismissHapusDialog: DetailTagihanActions
    data object ShowTolakDialog: DetailTagihanActions
    data object DismissTolakDialog: DetailTagihanActions
    data class OnSelectedPaymentMethod(val paymentMethod: PaymentType): DetailTagihanActions
    data object OpenConfirmPaymentCashDialog: DetailTagihanActions
    data object CloseConfirmPaymentCashDialog: DetailTagihanActions
    data object BayarTagihanCash: DetailTagihanActions
}

@HiltViewModel
class DetailTagihanViewModel @Inject constructor(
    private val tagihanRepository: TagihanRepository,
    private val imageCompressor: ImageCompressor,
    private val bayarTagihanUseCase: BayarTagihanUseCase,
    private val bayarTagihanMethodTunaiLangsungLunasUseCase: BayarTagihanMethodTunaiLangsungLunasUseCase,
    private val bayarTagihanMethodTransferLangsungLunasUseCase: BayarTagihanMethodTransferLangsungLunasUseCase,
    private val verifikasiTagihanUseCase: VerifikasiTagihanUseCase,
    private val tolakTagihanUseCase: TolakTagihanUseCase,
    private val sessionStorage: SessionStorage,
    private val checkNetworkUseCase: CheckNetworkUseCase,
    private val savedStateHandle: SavedStateHandle
): ViewModel() {

    val alasanPenolakanState = TextFieldState()
    private val _state = MutableStateFlow(DetailTagihanUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<DetailTagihanEvents>()
    val events = _events.receiveAsFlow()

    init {
        val idTagihan = savedStateHandle.toRoute<NavigationScreen.DetailTagihan>().idTagihan
        _state.update { it.copy(idTagihan = idTagihan) }
        getRole()
        loadDetailTagihan()
        observeAlasanPenolakanValidation()
    }

    fun onActions(actions: DetailTagihanActions){
        when(actions){
            DetailTagihanActions.DismissHapusDialog -> {
                _state.update { it.copy(isHapusDialogVisible = false) }
            }
            DetailTagihanActions.DismissTolakDialog -> {
                _state.update { it.copy(isTolakBottomSheetVisible = false) }
            }
            DetailTagihanActions.ShowHapusDialog -> {
                _state.update { it.copy(isHapusDialogVisible = true) }
            }
            DetailTagihanActions.ShowTolakDialog -> {
                _state.update { it.copy(isTolakBottomSheetVisible = true) }
            }
            DetailTagihanActions.BayarOrKirimTagihan -> {
                bayarOrKirimTagihan()
            }
            DetailTagihanActions.NavigateBack -> {
                navigateBack()
            }
            DetailTagihanActions.HapusTagihan -> {
                hapusTagihan()
            }
            DetailTagihanActions.KirimTolakPembayaranTagihan -> {
                kirimTolakPembayaranTagihan()
            }
            DetailTagihanActions.VerifikasiPembayaranTagihan -> {
                verifikasiPembayaranTagihan()
            }
            is DetailTagihanActions.NavigateToPreviewImage -> {
                navigateToPreviewImage(actions.imageUri)
            }
            is DetailTagihanActions.TryAgain -> {
                loadDetailTagihan()
            }
            is DetailTagihanActions.UpdateProofOfPayment -> {
                updateProofOfPayment(actions.imageUri)
            }

            is DetailTagihanActions.OnSelectedPaymentMethod -> {
                updateOnSelectedPaymentMethod(actions.paymentMethod)
            }

            DetailTagihanActions.CloseConfirmPaymentCashDialog -> {
                _state.update { it.copy(isConfirmPaymentMethodCashDialogVisible = false) }
            }
            DetailTagihanActions.OpenConfirmPaymentCashDialog -> {
                _state.update { it.copy(isConfirmPaymentMethodCashDialogVisible = true) }
            }

            DetailTagihanActions.BayarTagihanCash -> bayarTagihanCash()
        }
    }

    private fun updateOnSelectedPaymentMethod(paymentMethod: PaymentType) {
        _state.update { it.copy(selectedPaymentMethod = paymentMethod) }
    }

    private fun observeAlasanPenolakanValidation() {
        snapshotFlow { alasanPenolakanState.text.toString() }
            .onEach { alasanText ->
                val isError = alasanText.isNotEmpty() && !PatternValidation.isAlasanPenolakanValid(alasanText)
                _state.update {
                    it.copy(
                        alasanPenolakanError = if (isError) PatternValidation.getAlasanPenolakanError(alasanText) else null,
                        isAlasanPenolakanError = isError
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun getRole(){
        viewModelScope.launch {
            val role = sessionStorage.getAuthInfo().role
            _state.update { it.copy(role = role) }
        }
    }

    private fun verifikasiPembayaranTagihan() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonVerifikasiLoading = true) }

            val idTagihan = _state.value.detailTagihanUi?.idTagihan ?: ""
            val periodStart = _state.value.detailTagihanUi?.periodStart?.toDayMonthShortAndYear() ?: ""
            val periodEnd = _state.value.detailTagihanUi?.periodEnd?.toDayMonthShortAndYear() ?: ""
            val jumlahDibayar = _state.value.detailTagihanUi?.billAmount ?: 0
            val nomorKamar = _state.value.detailTagihanUi?.numberRoom ?: ""

            verifikasiTagihanUseCase(
                idTagihan = idTagihan,
                periodStart = periodStart,
                periodEnd = periodEnd,
                jumlahDibayar = jumlahDibayar,
                nomorKamar = nomorKamar
            ).onSuccess { resultTagihan ->
                _state.update {
                    it.copy(isButtonVerifikasiLoading = false)
                }
                navigateToResultScreen(TypeResult.BERHASIL_VERIFIKASI_PEMBAYARAN_TAGIHAN, resultTagihan)
            }.onError { resultTagihan ->
                _state.update {
                    it.copy(isButtonVerifikasiLoading = false)
                }
                _events.send(DetailTagihanEvents.ShowSnackBarError(resultTagihan.message))
            }
        }
    }

    private fun kirimTolakPembayaranTagihan() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonKirimTolakLoading = true) }

            val alasanPenolakan = alasanPenolakanState.text.toString()
            val isAlasanPenolakanValid = PatternValidation.isAlasanPenolakanValid(alasanPenolakan)

            if (!isAlasanPenolakanValid){
                _state.update {
                    it.copy(
                        isButtonKirimTolakLoading = false,
                        alasanPenolakanError = PatternValidation.getAlasanPenolakanError(alasanPenolakan),
                        isAlasanPenolakanError = true,
                        alasanPenolakanShakeTrigger = it.alasanPenolakanShakeTrigger + 1
                    )
                }
                return@launch
            }

            val idTagihan = _state.value.detailTagihanUi?.idTagihan ?: ""
            val periodStart = _state.value.detailTagihanUi?.periodStart?.toDayMonthShortAndYear() ?: ""
            val periodEnd = _state.value.detailTagihanUi?.periodEnd?.toDayMonthShortAndYear() ?: ""
            val jumlahDibayar = _state.value.detailTagihanUi?.billAmount ?: 0
            val nomorKamar = _state.value.detailTagihanUi?.numberRoom ?: ""

            tolakTagihanUseCase(
                idTagihan = idTagihan,
                periodStart = periodStart,
                periodEnd = periodEnd,
                jumlahDibayar = jumlahDibayar,
                nomorKamar = nomorKamar,
                alasanPenolakan = alasanPenolakan
            ).onSuccess { resultTagihan ->
                _state.update {
                    it.copy(
                        isTolakBottomSheetVisible = false,
                        isButtonKirimTolakLoading = false,
                        loadError = null
                    )
                }
                alasanPenolakanState.clearText()
                navigateToResultScreen(TypeResult.MENOLAK_PEMBAYARAN_TAGIHAN, resultTagihan)
            }.onError { resultTagihan ->
                _state.update {
                    it.copy(
                        isButtonKirimTolakLoading = false,
                        loadError = null,
                        isTolakBottomSheetVisible = false
                    )
                }
                _events.send(DetailTagihanEvents.ShowSnackBarError(resultTagihan.message))
            }
        }
    }

    private fun hapusTagihan() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonHapusLoading = true) }

            if (!checkNetworkUseCase()){
                _state.update {
                    it.copy(
                        isButtonHapusLoading = false,
                        isHapusDialogVisible = false,
                    )
                }
                _events.send(
                    DetailTagihanEvents.ShowSnackBarError("Gagal hapus tagihan ini dikarenakan Tidak ada koneksi internet. Mohon cek kembali jaringan Anda.")
                )
                return@launch
            }

            val idTagihan = _state.value.detailTagihanUi?.idTagihan ?: ""

            tagihanRepository.deteleTagihan(idTagihan)
                .onSuccess { _ ->
                    _state.update {
                        it.copy(
                            isButtonHapusLoading = false,
                            isHapusDialogVisible = false
                        )
                    }
                    _events.send(DetailTagihanEvents.NavigateBackToSendDeleteSnackBar)
                }.onError { resultTagihan ->
                    _state.update {
                        it.copy(
                            isButtonHapusLoading = false,
                            isHapusDialogVisible = false
                        )
                    }
                    _events.send(DetailTagihanEvents.ShowSnackBarError(resultTagihan.message))
                }
        }
    }

    private fun updateProofOfPayment(imageUri: Uri) {
        _state.update { it.copy(proofOfPayment = imageUri) }
    }

    fun loadDetailTagihan() {
        viewModelScope.launch {
            val idTagihan = _state.value.idTagihan
            if (_state.value.detailTagihanUi != null && _state.value.detailTagihanUi?.idTagihan == idTagihan) {
                return@launch
            }
            _state.update {
                it.copy(
                    isLoading = true,
                    loadError = null,
                )
            }
            tagihanRepository.getDetailTagihan(idTagihan)
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            detailTagihanUi = result.toDetailTagihanUi(),
                            loadError = null
                        )
                    }
                }
                .onError { result ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            loadError = result.message,
                            detailTagihanUi = null
                        )
                    }
                }
        }
    }

    private fun navigateToPreviewImage(imageUri: Uri) {
        viewModelScope.launch { _events.send(DetailTagihanEvents.NavigateToPreviewImage(imageUri)) }
    }

    private fun navigateBack() {
        viewModelScope.launch { _events.send(DetailTagihanEvents.NavigateBack) }
    }

    private fun bayarOrKirimTagihan() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isButtonKirimOrBayarLoading = true,
                    loadError = null
                )
            }
            val idTagihan = _state.value.detailTagihanUi?.idTagihan ?: ""
            val periodStart = _state.value.detailTagihanUi?.periodStart?.toDayMonthShortAndYear() ?: ""
            val periodEnd = _state.value.detailTagihanUi?.periodEnd?.toDayMonthShortAndYear() ?: ""
            val jumlahDibayar = _state.value.detailTagihanUi?.billAmount ?: 0
            val nomorKamar = _state.value.detailTagihanUi?.numberRoom ?: ""
            val proofOfPayment = _state.value.proofOfPayment
            val role = _state.value.role

            if (proofOfPayment == Uri.EMPTY){
                _events.send(DetailTagihanEvents.ShowSnackBarError("Bukti pembayaran belum ada"))
                _state.update {
                    it.copy(
                        isButtonKirimOrBayarLoading = false,
                        loadError = null
                    )
                }
                return@launch
            }

            val compressedResult = if (proofOfPayment != Uri.EMPTY) {
                imageCompressor.compressImage(imageUri = proofOfPayment, compressionThreshold = 200 * 1024L)
            } else { null}

            val buktiPembayaranSebelumnya = _state.value.detailTagihanUi?.proofOfPayment

            if (role != Role.ADMIN){
                bayarTagihanUseCase(
                    idTagihan = idTagihan,
                    compressedResult = compressedResult,
                    periodStart = periodStart,
                    periodEnd = periodEnd,
                    jumlahDibayar = jumlahDibayar,
                    nomorKamar = nomorKamar,
                    buktiPembayaranSebelumnya = buktiPembayaranSebelumnya
                ).onSuccess { resultTagihan ->
                    _state.update {
                        it.copy(
                            isButtonKirimOrBayarLoading = false,
                            loadError = null,
                        )
                    }
                    navigateToResultScreen(TypeResult.BAYAR_TAGIHAN, resultTagihan)
                }.onError { resultTagihan ->
                    _state.update {
                        it.copy(
                            isButtonKirimOrBayarLoading = false,
                            loadError = null
                        )
                    }
                    _events.send(DetailTagihanEvents.ShowSnackBarError(resultTagihan.message))
                }
            } else{
                bayarTagihanMethodTransferLangsungLunasUseCase(
                    idTagihan = idTagihan,
                    compressedResult = compressedResult,
                    periodStart = periodStart,
                    periodEnd = periodEnd,
                    jumlahDibayar = jumlahDibayar,
                    nomorKamar = nomorKamar,
                    buktiPembayaranSebelumnya = buktiPembayaranSebelumnya
                ).onSuccess { resultTagihan ->
                    _state.update {
                        it.copy(
                            isButtonKirimOrBayarLoading = false,
                            loadError = null,
                        )
                    }
                    navigateToResultScreen(TypeResult.BAYAR_TAGIHAN_LANGSUNG_LUNAS, resultTagihan)
                }.onError { resultTagihan ->
                    _state.update {
                        it.copy(
                            isButtonKirimOrBayarLoading = false,
                            loadError = null
                        )
                    }
                    _events.send(DetailTagihanEvents.ShowSnackBarError(resultTagihan.message))
                }
            }
        }
    }

    private fun bayarTagihanCash(){
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isButtonConfirmPaymentCashLoading = true,
                    loadError = null
                )
            }

            val selectedPaymentMethod = _state.value.selectedPaymentMethod
            val idTagihan = _state.value.detailTagihanUi?.idTagihan ?: ""
            val periodStart = _state.value.detailTagihanUi?.periodStart?.toDayMonthShortAndYear() ?: ""
            val periodEnd = _state.value.detailTagihanUi?.periodEnd?.toDayMonthShortAndYear() ?: ""
            val jumlahDibayar = _state.value.detailTagihanUi?.billAmount ?: 0
            val nomorKamar = _state.value.detailTagihanUi?.numberRoom ?: ""
            val buktiPembayaranSebelumnya = _state.value.detailTagihanUi?.proofOfPayment

            if (selectedPaymentMethod != PaymentType.CASH){
                _events.send(DetailTagihanEvents.ShowSnackBarError("Metode Pembayaran Bukan Tunai"))
                _state.update {
                    it.copy(
                        isButtonConfirmPaymentCashLoading = false,
                        loadError = null,
                        isConfirmPaymentMethodCashDialogVisible = false
                    )
                }
                return@launch
            }

            bayarTagihanMethodTunaiLangsungLunasUseCase(
                idTagihan = idTagihan,
                periodStart = periodStart,
                periodEnd = periodEnd,
                jumlahDibayar = jumlahDibayar,
                nomorKamar = nomorKamar,
                buktiPembayaranSebelumnya = buktiPembayaranSebelumnya
            ).onSuccess { resultTagihan ->
                _state.update {
                    it.copy(
                        isButtonConfirmPaymentCashLoading = false,
                        loadError = null,
                        isConfirmPaymentMethodCashDialogVisible = false
                    )
                }
                navigateToResultScreen(TypeResult.BAYAR_TAGIHAN_LANGSUNG_LUNAS, resultTagihan)
            }.onError { resultTagihan ->
                _state.update {
                    it.copy(
                        isButtonConfirmPaymentCashLoading = false,
                        loadError = null,
                        isConfirmPaymentMethodCashDialogVisible = false
                    )
                }
                _events.send(DetailTagihanEvents.ShowSnackBarError(resultTagihan.message))
            }
        }
    }

    private fun navigateToResultScreen(typeResult: TypeResult, resultTagihan: ResultTagihan) {
        viewModelScope.launch { _events.trySend(DetailTagihanEvents.NavigateToResult(typeResult, resultTagihan)) }
    }
}
