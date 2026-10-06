package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.detail_parkir_harian_mobil

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.ConfirmationType
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.DeleteParkirHarianUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.GetDetailParkirHarianUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.KeluarkanMobilUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.KonfirmasiSudahBayarParkirUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.toDetailParkirHarianMobilUi
import com.kosrvd.app.presentation.navigation.NavigationScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

sealed interface DetailParkirHarianMobilEvents {
    data object NavigateBack: DetailParkirHarianMobilEvents
    data class ShowSnackBarMessage(val message: String, val isRed: Boolean): DetailParkirHarianMobilEvents
    data object NavigateBackSuccessDelete: DetailParkirHarianMobilEvents
    data object NavigateToWhatsAppAdmin: DetailParkirHarianMobilEvents
}

sealed interface DetailParkirHarianMobilActions {
    data object NavigateBack: DetailParkirHarianMobilActions
    data object KonfirmasiSudahBayar: DetailParkirHarianMobilActions
    data object DeleteParkirHarianMobil: DetailParkirHarianMobilActions
    data object ShowHapusDialog: DetailParkirHarianMobilActions
    data object DismissHapusDialog: DetailParkirHarianMobilActions
    data object TryAgain: DetailParkirHarianMobilActions
    data object ShowKonfirmasiSudahBayarDialog: DetailParkirHarianMobilActions
    data object DismissKonfirmasiSudahBayarDialog: DetailParkirHarianMobilActions
    data object ShowKeluarkanMobilDialog: DetailParkirHarianMobilActions
    data object DismissKeluarkanMobilDialog: DetailParkirHarianMobilActions
    data object KeluarkanMobil: DetailParkirHarianMobilActions
    data object NavigateToWhatsAppAdmin: DetailParkirHarianMobilActions
}

@HiltViewModel
class DetailParkirHarianMobilViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val deleteParkirHarianUseCase: DeleteParkirHarianUseCase,
    private val getDetailParkirHarianUseCase: GetDetailParkirHarianUseCase,
    private val keluarkanMobilUseCase: KeluarkanMobilUseCase,
    private val konfirmasiSudahBayarParkirUseCase: KonfirmasiSudahBayarParkirUseCase
): ViewModel() {
    private val _state = MutableStateFlow(DetailParkirHarianMobilUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<DetailParkirHarianMobilEvents>()
    val events = _events.receiveAsFlow()

    // Menyimpan data mentah untuk kebutuhan kalkulasi live
    private var rawDomainData: ParkirHarianMobil? = null
    private var currentTarifParkir: Long = 10_000L

    private var liveTickerJob: Job? = null
    private var collectDataJob: Job? = null

    init {
        loadDetailParkirHarianMobil()
    }

    fun onActions(actions: DetailParkirHarianMobilActions){
        when(actions){
            DetailParkirHarianMobilActions.DeleteParkirHarianMobil -> {
                deleteParkirHarianMobil()
            }
            DetailParkirHarianMobilActions.DismissHapusDialog -> {
                dismissHapusDialog()
            }
            DetailParkirHarianMobilActions.NavigateBack -> {
                navigateBack()
            }
            DetailParkirHarianMobilActions.ShowHapusDialog -> {
                showHapusDialog()
            }
            DetailParkirHarianMobilActions.TryAgain -> {
                loadDetailParkirHarianMobil()
            }
            DetailParkirHarianMobilActions.KonfirmasiSudahBayar -> {
                konfirmasiSudahBayarParkir()
            }
            DetailParkirHarianMobilActions.KeluarkanMobil -> {
                keluarkanMobil()
            }
            DetailParkirHarianMobilActions.DismissKonfirmasiSudahBayarDialog -> {
                dismissKonfirmasiSudahBayarDialog()
            }
            DetailParkirHarianMobilActions.ShowKonfirmasiSudahBayarDialog -> {
                showKonfirmasiSudahBayarDialog()
            }
            DetailParkirHarianMobilActions.DismissKeluarkanMobilDialog ->{
                dismissKeluarkanMobilDialog()
            }
            DetailParkirHarianMobilActions.ShowKeluarkanMobilDialog -> {
                showKeluarkanMobilDialog()
            }
            DetailParkirHarianMobilActions.NavigateToWhatsAppAdmin -> {
                navigateToWhatsAppAdmin()
            }
        }
    }

    private fun navigateToWhatsAppAdmin() {
        viewModelScope.launch {
            _events.send(DetailParkirHarianMobilEvents.NavigateToWhatsAppAdmin)
        }
    }

    private fun showKeluarkanMobilDialog() {
        _state.update { it.copy(isKonfirmasiKeluarkanMobilDialogVisible = true) }
    }

    private fun dismissKeluarkanMobilDialog() {
        _state.update { it.copy(isKonfirmasiKeluarkanMobilDialogVisible = false) }
    }

    private fun showKonfirmasiSudahBayarDialog() {
        _state.update { it.copy(isKonfirmasiSudahBayarDialogVisible = true) }
    }

    private fun dismissKonfirmasiSudahBayarDialog() {
        _state.update { it.copy(isKonfirmasiSudahBayarDialogVisible = false) }
    }

    private fun startLiveTickerIfActive() {
        liveTickerJob?.cancel()
        liveTickerJob = viewModelScope.launch {
            while (isActive) {
                delay(1.minutes) // Loop tiap 1 menit
                // Re-trigger update UI State agar durasi & estimasi biaya terhitung ulang
                recalculateLiveEstimates()
            }
        }
    }

    private fun recalculateLiveEstimates() {
        val domain = rawDomainData ?: return
        if (domain.parkingStatus != Constant.SEDANG_PARKIR) return

        val updatedUiData = domain.toDetailParkirHarianMobilUi(currentTarifParkir)
        _state.update {
            it.copy(dataDetailParkirHarianMobil = updatedUiData)
        }
    }

    private fun keluarkanMobil() {
        // 1. Guard Clause: Jika data null, kirim pesan error lalu langsung keluar (Early Return)
        val domainData = rawDomainData ?: run {
            viewModelScope.launch {
                _state.update { it.copy(isKonfirmasiKeluarkanMobilDialogVisible = false, isButtonKeluarkanMobilLoading = false) }
                _events.send(
                    DetailParkirHarianMobilEvents.ShowSnackBarMessage(
                        message = "Data Parkir Harian Tidak Ditemukan",
                        isRed = true,
                    )
                )
            }
            return
        }

        // 2. Alur Utama
        viewModelScope.launch {
            _state.update { it.copy(isButtonKeluarkanMobilLoading = true) }

            val result = keluarkanMobilUseCase(
                idParkirHarianMobil = domainData.idParkirHarianMobil,
                startDate = domainData.startDate
            )

            // Reset loading & sembunyikan dialog 1 kali setelah UseCase selesai
            _state.update {
                it.copy(
                    isButtonKeluarkanMobilLoading = false,
                    isKonfirmasiKeluarkanMobilDialogVisible = false
                )
            }

            // 3. Tangani Feedback Event
            result.onSuccess {
                _events.send(
                    DetailParkirHarianMobilEvents.ShowSnackBarMessage(
                        message = "PARKIR SELESAI (BELUM BAYAR)",
                        isRed = false
                    )
                )
            }.onError { error ->
                _events.send(
                    DetailParkirHarianMobilEvents.ShowSnackBarMessage(
                        message = error.message,
                        isRed = true
                    )
                )
            }
        }
    }

    private fun deleteParkirHarianMobil() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonHapusLoading = true) }

            val idParkirHarianMobil = _state.value.idParkirHarianMobil.ifEmpty { getIdFromSavedStateHandle() }

            deleteParkirHarianUseCase(idParkirHarianMobil)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isButtonHapusLoading = false,
                            isHapusDialogVisible = false
                        )
                    }
                    _events.send(DetailParkirHarianMobilEvents.NavigateBackSuccessDelete)
                }.onError { result ->
                    _state.update {
                        it.copy(
                            isButtonHapusLoading = false,
                            isHapusDialogVisible = false
                        )
                    }
                    _events.send(DetailParkirHarianMobilEvents.ShowSnackBarMessage(message = result.message, isRed = true))
                }
        }
    }

    private fun konfirmasiSudahBayarParkir() {
        // 1. Guard Clause (Early Return)
        val domainData = rawDomainData ?: run {
            viewModelScope.launch {
                _state.update { it.copy(isKonfirmasiSudahBayarDialogVisible = false, isButtonKonfirmasiSudahBayarLoading = false) }
                _events.send(
                    DetailParkirHarianMobilEvents.ShowSnackBarMessage(
                        message = "Data Parkir Harian Tidak Ditemukan",
                        isRed = true
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isButtonKonfirmasiSudahBayarLoading = true, loadError = null) }

            val result = konfirmasiSudahBayarParkirUseCase(
                idParkirHarianMobil = domainData.idParkirHarianMobil,
                startDate = domainData.startDate,
                parkingStatus = domainData.parkingStatus,
                paymentStatus = domainData.paymentStatus
            )

            // Reset Loading & Tutup Dialog 1 kali setelah UseCase selesai
            _state.update {
                it.copy(
                    isButtonKonfirmasiSudahBayarLoading = false,
                    isKonfirmasiSudahBayarDialogVisible = false
                )
            }

            // 2. Tangani Response Teks UI
            result.onSuccess { confirmationType ->
                val message = when (confirmationType) {
                    ConfirmationType.COMPLETED_AND_PAID -> "PARKIR SELESAI DAN SUDAH DIBAYAR"
                    ConfirmationType.PAID_ONLY -> "PARKIR SUDAH DIBAYAR"
                }

                _events.send(
                    DetailParkirHarianMobilEvents.ShowSnackBarMessage(
                        message = message,
                        isRed = false
                    )
                )
            }.onError { error ->
                _events.send(
                    DetailParkirHarianMobilEvents.ShowSnackBarMessage(
                        message = error.message,
                        isRed = true
                    )
                )
            }
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(DetailParkirHarianMobilEvents.NavigateBack)
        }
    }

    private fun showHapusDialog() {
        _state.update { it.copy(isHapusDialogVisible = true) }
    }

    private fun dismissHapusDialog() {
        _state.update { it.copy(isHapusDialogVisible = false) }
    }

    private fun getIdFromSavedStateHandle(): String {
        // Ambil objek argument dari savedStateHandle
        val arguments = savedStateHandle.toRoute<NavigationScreen.DetailParkirHarianMobilScreen>()

        // Ambil idParkirHarianMobil dari argument
        return arguments.idParkirHarianMobil
    }

    private fun loadDetailParkirHarianMobil(){
        collectDataJob?.cancel()
        collectDataJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadError = null) }

            val idParkirHarianMobil = getIdFromSavedStateHandle()

            getDetailParkirHarianUseCase(idParkirHarianMobil).collect { result ->
                result.onSuccess { resultUi ->
                    rawDomainData = resultUi.domainData
                    currentTarifParkir = resultUi.tarifParkir

                    _state.update {
                        it.copy(
                            idParkirHarianMobil = idParkirHarianMobil,
                            dataDetailParkirHarianMobil = resultUi.uiData,
                            role = resultUi.role,
                            isLoading = false,
                            loadError = null
                        )
                    }

                    if (resultUi.uiData.parkingStatus == Constant.SEDANG_PARKIR){
                        startLiveTickerIfActive()
                    } else {
                        liveTickerJob?.cancel()
                    }
                }.onError { data ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            loadError = data.message
                        )
                    }
                }
            }
        }
    }
}