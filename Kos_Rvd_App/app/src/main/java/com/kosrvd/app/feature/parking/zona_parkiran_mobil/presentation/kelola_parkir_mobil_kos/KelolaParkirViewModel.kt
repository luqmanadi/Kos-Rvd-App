package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.kelola_parkir_mobil_kos

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.RupiahFormatter
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface KelolaParkirEvents {
    data object NavigateBack : KelolaParkirEvents
    data class ShowSnackBar(val message: String, val isRedColor: Boolean) : KelolaParkirEvents
    data class NavigateToPreviewImageScreen(val imageUrl: String): KelolaParkirEvents

}

sealed interface KelolaParkirActions {
    data object NavigateBack : KelolaParkirActions
    data object SaveEditTarifParkirMobil : KelolaParkirActions
    data object SaveEditSlotDipakaiOlehTamuHomestay : KelolaParkirActions
    data object DismissDialogSaveSlotDipakaiOlehTamuHomestay : KelolaParkirActions
    data object ShowDialogSaveSlotDipakaiOlehTamuHomestay : KelolaParkirActions
    data object TryAgain : KelolaParkirActions
    data object DismissBottomSheetSaveTarif : KelolaParkirActions
    data object ShowBottomSheetSaveTarif : KelolaParkirActions
    data object IncreaseSlotDipakaiOlehTamuHomestay : KelolaParkirActions
    data object DecreaseSlotDipakaiOlehTamuHomestay : KelolaParkirActions
    data class NavigateToPreviewZonaParkiranMobil(val packageName: String): KelolaParkirActions
}

@HiltViewModel
class KelolaParkirViewModel @Inject constructor(
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository,
    private val checkNetworkUseCase: CheckNetworkUseCase
) : ViewModel() {

    val biayaBulananState = TextFieldState()
    val biayaHarianState = TextFieldState()

    private val _state = MutableStateFlow(KelolaParkirUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<KelolaParkirEvents>()
    val events = _events.receiveAsFlow()

    init {
        loadZonaParkiranMobil()
        observeInputChanges()
    }

    private var loadZonaJob: Job? = null
    private fun loadZonaParkiranMobil() {
        loadZonaJob?.cancel()
        loadZonaJob = viewModelScope.launch {
            if (_state.value.zonaParkiran == null) {
                _state.update { it.copy(isLoading = true, loadError = null) }
            }

            if (!checkNetworkUseCase()){
                _state.update {
                    it.copy(
                        isLoading = false,
                        loadError = "Tidak ada koneksi internet. Mohon cek kembali jaringan Anda.",
                        zonaParkiran = null,
                        tempSlotTamu = 0
                    )
                }
                return@launch
            }

            zonaParkiranMobilRepository.getZonaParkirStream().collect { result ->
                when (result) {
                    is Result.Success -> {
                        val data = result.data
                        _state.update { currentState ->
                            val maxAllowed = data.slotTersedia + data.slotDipakaiOlehTamuHomestay

                            // Pertahankan input admin, batasi agar tidak melebihi kuota baru
                            val updatedTempSlot = if (currentState.zonaParkiran == null) {
                                data.slotDipakaiOlehTamuHomestay
                            } else {
                                currentState.tempSlotTamu.coerceAtMost(maxAllowed)
                            }

                            biayaBulananState.setTextAndPlaceCursorAtEnd(RupiahFormatter.format(data.monthlyFee.toString()))
                            biayaHarianState.setTextAndPlaceCursorAtEnd(RupiahFormatter.format(data.dailyCosts.toString()))

                            currentState.copy(
                                isLoading = false,
                                zonaParkiran = data,
                                tempSlotTamu = updatedTempSlot
                            )
                        }
                    }

                    is Result.Error -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                loadError = result.error.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun observeInputChanges() {
        combine(
            snapshotFlow { biayaBulananState.text },
            snapshotFlow { biayaHarianState.text },
        ) { monthlyText, dailyText ->
            val monthlyRaw = RupiahFormatter.parseToRaw(monthlyText.toString())
            val dailyRaw = RupiahFormatter.parseToRaw(dailyText.toString())

            _state.update {
                it.copy(
                    tempBiayaBulanan = monthlyRaw,
                    tempBiayaHarian = dailyRaw,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onActions(actions: KelolaParkirActions) {
        when (actions) {
            KelolaParkirActions.DecreaseSlotDipakaiOlehTamuHomestay -> decreaseSlotDipakaiOlehTamuHomestay()
            KelolaParkirActions.DismissBottomSheetSaveTarif -> dismissBottomSheetSaveTarif()
            KelolaParkirActions.DismissDialogSaveSlotDipakaiOlehTamuHomestay -> dismissDialogSaveSlotDipakaiOlehTamuHomestay()
            KelolaParkirActions.IncreaseSlotDipakaiOlehTamuHomestay -> increaseSlotDipakaiOlehTamuHomestay()
            KelolaParkirActions.NavigateBack -> navigateBack()
            KelolaParkirActions.SaveEditSlotDipakaiOlehTamuHomestay -> saveEditSlotDipakaiOlehTamuHomestay()
            KelolaParkirActions.SaveEditTarifParkirMobil -> saveEditTarifParkirMobil()
            KelolaParkirActions.ShowBottomSheetSaveTarif -> showBottomSheetSaveTarif()
            KelolaParkirActions.ShowDialogSaveSlotDipakaiOlehTamuHomestay -> showDialogSaveSlotDipakaiOlehTamuHomestay()
            KelolaParkirActions.TryAgain -> loadZonaParkiranMobil()
            is KelolaParkirActions.NavigateToPreviewZonaParkiranMobil -> navigateToPreviewZonaParkiranMobil(actions.packageName)
        }
    }

    private fun navigateToPreviewZonaParkiranMobil(packageName: String) {
        viewModelScope.launch {
            val drawableResId = R.drawable.denah_parkir
            val drawableUriString = "android.resource://$packageName/$drawableResId"
            _events.send(KelolaParkirEvents.NavigateToPreviewImageScreen(drawableUriString))
        }
    }

    private fun navigateBack() {
        viewModelScope.launch { _events.send(KelolaParkirEvents.NavigateBack) }
    }

    private fun showBottomSheetSaveTarif() {
        _state.update { it.copy(isBottomSheetOpen = true) }
    }

    private fun dismissBottomSheetSaveTarif() {
        _state.update { it.copy(isBottomSheetOpen = false) }
    }

    private fun showDialogSaveSlotDipakaiOlehTamuHomestay() {
        _state.update { it.copy(isDialogSaveSlotDipakaiOlehTamuHomestayOpen = true) }
    }

    private fun dismissDialogSaveSlotDipakaiOlehTamuHomestay() {
        _state.update { it.copy(isDialogSaveSlotDipakaiOlehTamuHomestayOpen = false) }
    }

    private fun decreaseSlotDipakaiOlehTamuHomestay() {
        if (_state.value.decreaseSlotDipakaiOlehTamuHomestayEnabled) {
            _state.update { it.copy(tempSlotTamu = it.tempSlotTamu - 1) }
        }
    }

    private fun increaseSlotDipakaiOlehTamuHomestay() {
        if (_state.value.increaseSlotDipakaiOlehTamuHomestayEnabled) {
            _state.update { it.copy(tempSlotTamu = it.tempSlotTamu + 1) }
        }
    }

    private fun saveEditSlotDipakaiOlehTamuHomestay() {
        val currentState = _state.value

        // 🛡️ GUARD: Cek apakah data masih valid saat tombol "Ya" di dialog diklik
        if (!currentState.isSaveSlotDipakaiOlehTamuHomestayEnabled) {
            _state.update { it.copy(isDialogSaveSlotDipakaiOlehTamuHomestayOpen = false) }
            viewModelScope.launch {
                _events.send(
                    KelolaParkirEvents.ShowSnackBar(
                        "Gagal menyimpan. Kuota parkir telah berubah dari server.",
                        true
                    )
                )
            }
            return
        }

        // Jika lolos guard, baru eksekusi ke database
        viewModelScope.launch {
            _state.update { it.copy(buttonSaveEditSlotDipakaiOlehTamuHomestayLoading = true) }
            val slotDipakaiOlehTamuHomestay = _state.value.tempSlotTamu

            zonaParkiranMobilRepository.updateSlotTamu(slotDipakaiOlehTamuHomestay)
                .onSuccess {
                    _state.update {
                        it.copy(
                            buttonSaveEditSlotDipakaiOlehTamuHomestayLoading = false,
                            isDialogSaveSlotDipakaiOlehTamuHomestayOpen = false
                        )
                    }
                    _events.send(
                        KelolaParkirEvents.ShowSnackBar(
                            "SLOT TAMU DIPERBARUI",
                            false
                        )
                    )
                }.onError { result ->
                    _state.update {
                        it.copy(
                            buttonSaveEditSlotDipakaiOlehTamuHomestayLoading = false,
                            isDialogSaveSlotDipakaiOlehTamuHomestayOpen = false
                        )
                    }
                    _events.send(
                        KelolaParkirEvents.ShowSnackBar(
                            result.message,
                            true
                        )
                    )
                }
        }
    }

    private fun saveEditTarifParkirMobil() {
        if (!_state.value.isSaveTarifEnabled) return

        viewModelScope.launch {
            _state.update { it.copy(buttonSaveEditTarifLoading = true) }

            val isBiayaBulananError = _state.value.isBiayaBulananError
            val isBiayaHarianError = _state.value.isBiayaHarianError

            if (isBiayaBulananError || isBiayaHarianError){
                _state.update {
                    it.copy(
                        shakeTriggerBiayaBulananError = if (isBiayaBulananError) it.shakeTriggerBiayaBulananError + 1 else it.shakeTriggerBiayaBulananError,
                        shakeTriggerBiayaHarianError = if (isBiayaHarianError) it.shakeTriggerBiayaHarianError + 1 else it.shakeTriggerBiayaHarianError,
                        buttonSaveEditTarifLoading = false
                    )
                }
                return@launch
            }

            val bulanan = _state.value.tempBiayaBulanan.toLongOrNull() ?: 0L
            val harian = _state.value.tempBiayaHarian.toLongOrNull() ?: 0L

            zonaParkiranMobilRepository.updateTarif(bulanan, harian)
                .onSuccess {
                    _state.update {
                        it.copy(
                            buttonSaveEditTarifLoading = false,
                            isBottomSheetOpen = false
                        )
                    }
                    _events.send(
                        KelolaParkirEvents.ShowSnackBar(
                            "TARIF PARKIR DIPERBARUI",
                            false
                        )
                    )
                }.onError { result ->
                    _state.update {
                        it.copy(
                            buttonSaveEditTarifLoading = false,
                            isBottomSheetOpen = false
                        )
                    }
                    _events.send(
                        KelolaParkirEvents.ShowSnackBar(
                            result.message,
                            true
                        )
                    )
                }
        }
    }

}