package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.edit_zona_parkiran_mobil

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.RupiahFormatter
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.utils.TypeEditZonaParkir
import com.kosrvd.app.presentation.navigation.NavigationScreen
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

sealed interface EditZonaParkiranMobilEvents {
    data object NavigateBack: EditZonaParkiranMobilEvents
    data class ShowSnackBarError(val message: String): EditZonaParkiranMobilEvents
    data class NavigateBackSuccessEditZonaParkiranMobil(val typeEditZonaParkiranMobil: TypeEditZonaParkir): EditZonaParkiranMobilEvents
}

sealed interface EditZonaParkiranMobilActions {
    data object NavigateBack: EditZonaParkiranMobilActions
    data object SaveEditZonaParkiranMobil: EditZonaParkiranMobilActions
}

@HiltViewModel
class EditZonaParkiranMobilViewModel @Inject constructor(
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository,
    private val savedStateHandle: SavedStateHandle,
    private val checkNetworkUseCase: CheckNetworkUseCase
): ViewModel() {

    val namaZonaState = TextFieldState()
    val biayaBulananState = TextFieldState()
    val biayaHarianState = TextFieldState()
    
    private val _state = MutableStateFlow(EditZonaParkiranMobilUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<EditZonaParkiranMobilEvents>()
    val events = _events.receiveAsFlow()

    init {
        val arguments = savedStateHandle.toRoute<NavigationScreen.EditZonaParkirScreen>()
        
        initialDataState(
            idZonaParkiran = arguments.idZonaParkir,
            typeEditZonaParkir = arguments.typeEditZonaParkir,
            biayaBulanan = arguments.biayaBulanan.toString(),
            biayaHarian = arguments.biayaHarian.toString(),
            namaZona = arguments.namaZona ?: ""
        )

        observeInputChanges()
    }

    private fun observeInputChanges() {
        combine(
            snapshotFlow { namaZonaState.text },
            snapshotFlow { biayaBulananState.text },
            snapshotFlow { biayaHarianState.text },
            _state
        ) { nameText, monthlyText, dailyText, currentState ->
            val name = nameText.toString()
            val monthlyRaw = RupiahFormatter.parseToRaw(monthlyText.toString())
            val dailyRaw = RupiahFormatter.parseToRaw(dailyText.toString())

            // Validation
            val isNameValid = PatternValidation.isNamaZonaValid(name)
            val isMonthlyValid = PatternValidation.isBiayaBulananValid(monthlyRaw)
            val isDailyValid = PatternValidation.isBiayaHarianValid(dailyRaw)

            // Button Enabled Logic
            val hasChanged = when (currentState.typeEditZonaParkir) {
                TypeEditZonaParkir.EDIT_BIAYA_BULANAN -> {
                    monthlyRaw != currentState.oldBiayaBulanan && monthlyRaw.isNotBlank()
                }
                TypeEditZonaParkir.EDIT_BIAYA_HARIAN -> {
                    dailyRaw != currentState.oldBiayaHarian && dailyRaw.isNotBlank()
                }
                TypeEditZonaParkir.EDIT_NAMA_ZONA -> {
                    name != currentState.oldZoneName && name.isNotBlank()
                }
                null -> false
            }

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
                buttonEnabled = hasChanged && !it.isButtonLoading
            ) }
        }.launchIn(viewModelScope)
    }

    fun onActions(actions: EditZonaParkiranMobilActions){
        when(actions){
            EditZonaParkiranMobilActions.SaveEditZonaParkiranMobil -> editZonaParkiranMobil()
            EditZonaParkiranMobilActions.NavigateBack -> navigateBack()
        }
    }

    private fun editZonaParkiranMobil() {
        viewModelScope.launch {
            val currentState = _state.value
            _state.update { it.copy(isButtonLoading = true) }
            
            if (!checkNetworkUseCase()){
                val typeEdit = when(currentState.typeEditZonaParkir){
                    TypeEditZonaParkir.EDIT_BIAYA_BULANAN -> "Biaya Bulanan"
                    TypeEditZonaParkir.EDIT_NAMA_ZONA -> "Nama Zona"
                    TypeEditZonaParkir.EDIT_BIAYA_HARIAN -> "Biaya Harian"
                    null -> "Type Edit Kosong"
                }
                _state.update { it.copy(isButtonLoading = false) }
                _events.send(
                    EditZonaParkiranMobilEvents.ShowSnackBarError("Gagal Perbarui $typeEdit dikarenakan Tidak ada koneksi internet. Mohon cek kembali jaringan Anda.")
                )
                return@launch
            }
            
            val idZonaParkiran = currentState.idZonaParkir
            when(val typeEdit = currentState.typeEditZonaParkir){
                TypeEditZonaParkir.EDIT_BIAYA_BULANAN -> {
                    val biayaBulanan = currentState.biayaBulanan
                    val isBiayaBulananValid = PatternValidation.isBiayaBulananValid(biayaBulanan)

                    if (!isBiayaBulananValid){
                        _state.update { it.copy(
                            isButtonLoading = false,
                            isBiayaBulananError = true,
                            shakeTriggerBiayaBulananError = it.shakeTriggerBiayaBulananError + 1,
                            biayaBulananError = PatternValidation.getBiayaBulananError(biayaBulanan)
                        ) }
                        return@launch
                    }

                    zonaParkiranMobilRepository.updateMonthlyFee(
                        idZonaParkir = idZonaParkiran,
                        monthlyFeeBaru = biayaBulanan.toLongOrNull() ?: 0L
                    )
                        .onSuccess {
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditZonaParkiranMobilEvents.NavigateBackSuccessEditZonaParkiranMobil(typeEdit))
                        }
                        .onError { result ->
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditZonaParkiranMobilEvents.ShowSnackBarError(result.message))
                        }
                }
                TypeEditZonaParkir.EDIT_BIAYA_HARIAN -> {
                    val biayaHarian = currentState.biayaHarian
                    val isBiayaHarianValid = PatternValidation.isBiayaHarianValid(biayaHarian)

                    if (!isBiayaHarianValid){
                        _state.update { it.copy(
                            isButtonLoading = false,
                            isBiayaHarianError = true,
                            shakeTriggerBiayaHarianError = it.shakeTriggerBiayaHarianError + 1,
                            biayaHarianError = PatternValidation.getBiayaHarianError(biayaHarian)
                        ) }
                        return@launch
                    }

                    zonaParkiranMobilRepository.updateDailyCosts(
                        idZonaParkir = idZonaParkiran,
                        dailyCostsBaru = biayaHarian.toLongOrNull() ?: 0L
                    )
                        .onSuccess {
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditZonaParkiranMobilEvents.NavigateBackSuccessEditZonaParkiranMobil(typeEdit))
                        }
                        .onError { result ->
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditZonaParkiranMobilEvents.ShowSnackBarError(result.message))
                        }
                }
                TypeEditZonaParkir.EDIT_NAMA_ZONA -> {
                    val namaZona = currentState.zoneName
                    val isNamaZonaValid = PatternValidation.isNamaZonaValid(namaZona)

                    if (!isNamaZonaValid){
                        _state.update { it.copy(
                            isButtonLoading = false,
                            isZoneNameError = true,
                            shakeTriggerZoneNameError = it.shakeTriggerZoneNameError + 1,
                            zoneNameError = PatternValidation.getNamaZonaError(namaZona)
                        ) }
                        return@launch
                    }

                    zonaParkiranMobilRepository.updateZoneName(
                        idZonaParkir = idZonaParkiran,
                        zoneNameBaru = namaZona
                    )
                        .onSuccess {
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditZonaParkiranMobilEvents.NavigateBackSuccessEditZonaParkiranMobil(typeEdit))
                        }
                        .onError { result ->
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditZonaParkiranMobilEvents.ShowSnackBarError(result.message))
                        }
                }
                null -> {
                    _state.update { it.copy(isButtonLoading = false) }
                    _events.send(EditZonaParkiranMobilEvents.ShowSnackBarError("Type Edit Zona Parkiran Kosong"))
                }
            }
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(EditZonaParkiranMobilEvents.NavigateBack)
        }
    }

    private fun initialDataState(idZonaParkiran: String, typeEditZonaParkir: TypeEditZonaParkir, biayaBulanan: String, biayaHarian: String, namaZona: String){
        viewModelScope.launch {
            when (typeEditZonaParkir) {
                TypeEditZonaParkir.EDIT_BIAYA_BULANAN -> {
                    biayaBulananState.setTextAndPlaceCursorAtEnd(RupiahFormatter.format(biayaBulanan))
                    _state.update {
                        it.copy(
                            idZonaParkir = idZonaParkiran,
                            typeEditZonaParkir = typeEditZonaParkir,
                            oldBiayaBulanan = biayaBulanan,
                            oldZoneName = namaZona,
                        )
                    }
                }
                TypeEditZonaParkir.EDIT_BIAYA_HARIAN -> {
                    biayaHarianState.setTextAndPlaceCursorAtEnd(RupiahFormatter.format(biayaHarian))
                    _state.update {
                        it.copy(
                            idZonaParkir = idZonaParkiran,
                            typeEditZonaParkir = typeEditZonaParkir,
                            oldBiayaHarian = biayaHarian,
                            oldZoneName = namaZona,
                        )
                    }
                }
                TypeEditZonaParkir.EDIT_NAMA_ZONA -> {
                    namaZonaState.setTextAndPlaceCursorAtEnd(namaZona)
                    _state.update {
                        it.copy(
                            idZonaParkir = idZonaParkiran,
                            typeEditZonaParkir = typeEditZonaParkir,
                            oldZoneName = namaZona,
                        )
                    }
                }
            }
        }
    }
}
