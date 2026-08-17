package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.tambah_zona_parkiran_mobil

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.RupiahFormatter
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.usecase.TambahZonaParkiranMobilUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface TambahZonaParkiranMobilEvents {
    data object NavigateBack : TambahZonaParkiranMobilEvents
    data class ShowSnackBarError(val message: String) : TambahZonaParkiranMobilEvents
    data object NavigateBackSendSuccessTambahZonaParkiranMobil : TambahZonaParkiranMobilEvents
}

sealed interface TambahZonaParkiranMobilActions {
    data object NavigateBack : TambahZonaParkiranMobilActions
    data object TambahZonaParkiranMobil: TambahZonaParkiranMobilActions
}

@HiltViewModel
class TambahZonaParkiranMobilViewModel @Inject constructor(
    private val tambahZonaParkiranMobilUseCase: TambahZonaParkiranMobilUseCase
) : ViewModel() {

    val namaZonaState = TextFieldState()
    val biayaBulananState = TextFieldState()
    val biayaHarianState = TextFieldState()
    
    private val _state = MutableStateFlow(TambahZonaParkiranMobilUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<TambahZonaParkiranMobilEvents>()
    val events = _events.receiveAsFlow()

    init {
        observeInputChanges()
    }

    private fun observeInputChanges() {
        combine(
            snapshotFlow { namaZonaState.text },
            snapshotFlow { biayaBulananState.text },
            snapshotFlow { biayaHarianState.text }
        ) { nameText, monthlyText, dailyText ->
            val name = nameText.toString()
            val monthlyRaw = RupiahFormatter.parseToRaw(monthlyText.toString())
            val dailyRaw = RupiahFormatter.parseToRaw(dailyText.toString())

            val isNameValid = PatternValidation.isNamaZonaValid(name)
            val isMonthlyValid = PatternValidation.isBiayaBulananValid(monthlyRaw)
            val isDailyValid = PatternValidation.isBiayaHarianValid(dailyRaw)

            _state.update { it.copy(
                zoneName = name,
                biayaBulanan = monthlyRaw,
                biayaHarian = dailyRaw,
                isZoneNameError = name.isNotEmpty() && !isNameValid,
                zoneNameError = if (name.isNotEmpty() && !isNameValid) PatternValidation.getNamaZonaError(name) else null,
                isBiayaBulananError = monthlyRaw.isNotEmpty() && !isMonthlyValid,
                biayaBulananError = if (monthlyRaw.isNotEmpty() && !isMonthlyValid) PatternValidation.getBiayaBulananError(monthlyRaw) else null,
                isBiayaHarianError = dailyRaw.isNotEmpty() && !isDailyValid,
                biayaHarianError = if (dailyRaw.isNotEmpty() && !isDailyValid) PatternValidation.getBiayaHarianError(dailyRaw) else null,
                isButtonEnabled = isNameValid && isMonthlyValid && isDailyValid
            ) }
        }.launchIn(viewModelScope)
    }

    fun onActions(actions: TambahZonaParkiranMobilActions){
        when(actions){
            TambahZonaParkiranMobilActions.NavigateBack -> navigateBack()
            TambahZonaParkiranMobilActions.TambahZonaParkiranMobil -> tambahZonaParkiranMobil()
        }
    }

    private fun tambahZonaParkiranMobil() {
        viewModelScope.launch {
            val currentState = _state.value
            _state.update { it.copy(isButtonLoading = true) }

            val namaZona = currentState.zoneName
            val biayaBulanan = currentState.biayaBulanan
            val biayaHarian = currentState.biayaHarian

            val isNamaZonaValid = PatternValidation.isNamaZonaValid(namaZona)
            val isBiayaBulananValid = PatternValidation.isBiayaBulananValid(biayaBulanan)
            val isBiayaHarianValid = PatternValidation.isBiayaHarianValid(biayaHarian)

            if (!isNamaZonaValid || !isBiayaBulananValid || !isBiayaHarianValid){
                _state.update {
                    it.copy(
                        isButtonLoading = false,
                        zoneNameError = PatternValidation.getNamaZonaError(namaZona),
                        isZoneNameError = !isNamaZonaValid,
                        shakeTriggerZoneNameError = if (!isNamaZonaValid) it.shakeTriggerZoneNameError + 1 else it.shakeTriggerZoneNameError,
                        biayaBulananError = PatternValidation.getBiayaBulananError(biayaBulanan),
                        isBiayaBulananError = !isBiayaBulananValid,
                        shakeTriggerBiayaBulananError = if (!isBiayaBulananValid) it.shakeTriggerBiayaBulananError + 1 else it.shakeTriggerBiayaBulananError,
                        biayaHarianError = PatternValidation.getBiayaHarianError(biayaHarian),
                        isBiayaHarianError = !isBiayaHarianValid,
                        shakeTriggerBiayaHarianError = if (!isBiayaHarianValid) it.shakeTriggerBiayaHarianError + 1 else it.shakeTriggerBiayaHarianError
                    )
                }
                return@launch
            }

            tambahZonaParkiranMobilUseCase(
                zoneName = namaZona,
                monthlyFee = biayaBulanan.toLongOrNull() ?: 0L,
                dailyCosts = biayaHarian.toLongOrNull() ?: 0L
            ).onSuccess {
                _state.update { it.copy(isButtonLoading = false) }
                _events.send(TambahZonaParkiranMobilEvents.NavigateBackSendSuccessTambahZonaParkiranMobil)
            }.onError { error ->
                _state.update { it.copy(isButtonLoading = false) }
                _events.send(TambahZonaParkiranMobilEvents.ShowSnackBarError(error.message))
            }
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(TambahZonaParkiranMobilEvents.NavigateBack)
        }
    }
}
