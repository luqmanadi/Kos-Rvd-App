package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.pengaturan_parkir_harian

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.core.domain.repository.PengaturanRepository
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PengaturanParkirHarianMobilEvents {
    data object NavigateBack: PengaturanParkirHarianMobilEvents
    data class ShowSnackBar(val message: String, val isRedColor: Boolean): PengaturanParkirHarianMobilEvents
}

sealed interface PengaturanParkirHarianMobilActions {
    data object NavigateBack: PengaturanParkirHarianMobilActions
    data object TryAgain: PengaturanParkirHarianMobilActions
    data class UpdateSwitchUseAutoReminderPayParking(val useAutoReminder: Boolean): PengaturanParkirHarianMobilActions
}

@HiltViewModel
class PengaturanParkirHarianViewModel @Inject constructor(
    private val pengaturanRepository: PengaturanRepository,
    private val checkNetworkUseCase: CheckNetworkUseCase
): ViewModel() {
    private val _state = MutableStateFlow(PengaturanParkirHarianUiState())
    val state = _state
        .onStart { loadPengaturanParkirHarianMobil() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000L),
            initialValue = PengaturanParkirHarianUiState()
        )

    private val _events = Channel<PengaturanParkirHarianMobilEvents>()
    val events = _events.receiveAsFlow()

    fun onActions(actions: PengaturanParkirHarianMobilActions){
        when(actions){
            PengaturanParkirHarianMobilActions.NavigateBack -> navigateBack()
            PengaturanParkirHarianMobilActions.TryAgain -> loadPengaturanParkirHarianMobil()
            is PengaturanParkirHarianMobilActions.UpdateSwitchUseAutoReminderPayParking -> updateSwitchUseAutoReminderPayParking(actions.useAutoReminder)
        }
    }

    private fun navigateBack(){
        viewModelScope.launch {
            _events.send(PengaturanParkirHarianMobilEvents.NavigateBack)
        }
    }

    private fun loadPengaturanParkirHarianMobil(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            pengaturanRepository.getPengaturanTagihan()
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            useAutoReminderPayParking = result.useAutoReminderPayParking,
                            isSwitchUseAutoReminderPayParkingEnabled = true
                        )
                    }
                }
                .onError { result ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
        }
    }

    private fun updateSwitchUseAutoReminderPayParking(newValue: Boolean) {
        viewModelScope.launch {
            val oldValue = !newValue

            _state.update { it.copy(useAutoReminderPayParking = newValue, isSwitchUseAutoReminderPayParkingEnabled = false) }

            if (!checkNetworkUseCase()){
                _state.update {
                    it.copy(
                        useAutoReminderPayParking = oldValue, isSwitchUseAutoReminderPayParkingEnabled = true
                    )
                }
                _events.send(PengaturanParkirHarianMobilEvents.ShowSnackBar(
                    "Gagal perbarui pengaturan pengingat pembayaran parkir otomatis dikarenakan Tidak ada koneksi internet. Mohon cek kembali jaringan Anda.",
                    isRedColor = true)
                )
                return@launch
            }

            pengaturanRepository.updateAutoReminderPayParking(newValue)
                .onSuccess {
                    _state.update { it.copy(isSwitchUseAutoReminderPayParkingEnabled = true) }
                    _events.send(PengaturanParkirHarianMobilEvents.ShowSnackBar("Auto Reminder Pembayaran Parkir diperbarui", isRedColor = false))
                }
                .onError { result ->
                    _state.update { it.copy(useAutoReminderPayParking = oldValue, isSwitchUseAutoReminderPayParkingEnabled = true) }
                    _events.send(PengaturanParkirHarianMobilEvents.ShowSnackBar(result.message, isRedColor = true))
                }
        }
    }
}