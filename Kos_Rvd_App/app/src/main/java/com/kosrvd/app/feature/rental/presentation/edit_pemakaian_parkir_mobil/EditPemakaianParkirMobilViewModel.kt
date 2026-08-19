package com.kosrvd.app.feature.rental.presentation.edit_pemakaian_parkir_mobil

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.GetDataZonaParkirAvailableForMonthlyParkingUsageUseCase
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import com.kosrvd.app.feature.rental.domain.model.InfoPakaiParkirMobilBulanan
import com.kosrvd.app.feature.rental.domain.model.InfoZonaParkir
import com.kosrvd.app.feature.rental.domain.repository.PenyewaanRepository
import com.kosrvd.app.presentation.navigation.NavigationScreen
import com.kosrvd.app.presentation.navigation.models.CustomNavTypes
import com.kosrvd.app.presentation.navigation.models.InfoPakaiParkirMobilBulananSerialize
import com.kosrvd.app.presentation.navigation.models.toInfoZonaParkir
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
import kotlin.reflect.typeOf

sealed interface EditPemakaianParkirMobilEvents {
    data object NavigateBack : EditPemakaianParkirMobilEvents
    data class ShowSnackBarError(val message: String) : EditPemakaianParkirMobilEvents
    data object NavigateBackSuccessEditPemakaianParkirMobil : EditPemakaianParkirMobilEvents
}

sealed interface EditPemakaianParkirMobilActions {
    data object NavigateBack : EditPemakaianParkirMobilActions
    data object SaveEditPemakaianParkirMobil : EditPemakaianParkirMobilActions
    data object EndPemakaianParkirMobil : EditPemakaianParkirMobilActions
    data class OnSelectedZoneParkingChange(val selectedZoneParking: ZonaParkiran?) :
        EditPemakaianParkirMobilActions
}

@HiltViewModel
class EditPemakaianParkirMobilViewModel @Inject constructor(
    private val penyewaanRepository: PenyewaanRepository,
    private val getDataZonaParkirAvailableForMonthlyParkingUsageUseCase: GetDataZonaParkirAvailableForMonthlyParkingUsageUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Input States
    val carNameState = TextFieldState()
    val carBrandState = TextFieldState()
    val numberPlateState = TextFieldState()
    val notesState = TextFieldState()

    private val _state = MutableStateFlow(EditPemakaianParkirMobilUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<EditPemakaianParkirMobilEvents>()
    val events = _events.receiveAsFlow()

    init {
        // Ambil objek argument dari savedStateHandle
        val arguments =
            savedStateHandle.toRoute<NavigationScreen.EditPemakaianParkirMobilBulananScreen>(
                typeMap = mapOf(
                    typeOf<InfoPakaiParkirMobilBulananSerialize?>() to CustomNavTypes.infoPemakaianParkirMobilBulanan,
                )
            )

        initialData(arguments.idPenyewaan, arguments.pemakaianParkirMobilBulanan)
        loadAllZonaParkir()
        observeReactiveStates()
    }

    private fun observeReactiveStates() {
        combine(
            snapshotFlow { carNameState.text },
            snapshotFlow { carBrandState.text },
            snapshotFlow { numberPlateState.text },
            snapshotFlow { notesState.text },
            _state
        ) { carName, carBrand, numberPlate, notes, currentState ->
            val name = carName.toString()
            val brand = carBrand.toString()
            val plate = numberPlate.toString()
            val notesText = notes.toString()

            val isCarNameValid = PatternValidation.isCarNameValid(name)
            val isCarBrandValid = PatternValidation.isCarBrandValid(brand)
            val isNumberPlateValid = PatternValidation.isNumberPlateValid(plate)

            val isMandatoryFieldsFilled = name.isNotEmpty() && brand.isNotEmpty() && plate.isNotEmpty()
            val isNoValidationErrors = isCarNameValid && isCarBrandValid && isNumberPlateValid
            val isDataValid = isMandatoryFieldsFilled && isNoValidationErrors

            val hasChanged = if (currentState.oldSelectedZoneParking != null) {
                // Mode Edit: Harus valid DAN ada perubahan dari data awal
                currentState.newSelectedZoneParking != null ||
                name != currentState.oldCarName ||
                brand != currentState.oldCarBrand ||
                plate != currentState.oldNumberPlate ||
                notesText != currentState.oldNotes
            } else {
                // Mode Tambah: Harus valid DAN zona parkir sudah dipilih
                currentState.newSelectedZoneParking != null
            }

            _state.update { it.copy(
                isCarNameError = name.isNotEmpty() && !isCarNameValid,
                carNameError = if (name.isNotEmpty() && !isCarNameValid) PatternValidation.getCarNameError(name) else null,
                isCarBrandError = brand.isNotEmpty() && !isCarBrandValid,
                carBrandError = if (brand.isNotEmpty() && !isCarBrandValid) PatternValidation.getCarBrandError(brand) else null,
                isNumberPlateError = plate.isNotEmpty() && !isNumberPlateValid,
                numberPlateError = if (plate.isNotEmpty() && !isNumberPlateValid) PatternValidation.getNumberPlateError(plate) else null,
                isButtonSubmitEnabled = isDataValid && hasChanged && !it.isButtonSubmitLoading && !it.isButtonEndRentalLoading
            ) }
        }.launchIn(viewModelScope)
    }

    fun onActions(actions: EditPemakaianParkirMobilActions) {
        when (actions) {
            EditPemakaianParkirMobilActions.EndPemakaianParkirMobil -> endPemakaianParkirMobil()
            EditPemakaianParkirMobilActions.NavigateBack -> navigateBack()
            is EditPemakaianParkirMobilActions.OnSelectedZoneParkingChange -> onSelectedZoneParkingChange(
                actions.selectedZoneParking
            )
            EditPemakaianParkirMobilActions.SaveEditPemakaianParkirMobil -> saveEditPemakaianParkirMobil()
        }
    }

    private fun loadAllZonaParkir() {
        viewModelScope.launch {
            getDataZonaParkirAvailableForMonthlyParkingUsageUseCase()
                .onSuccess { listZona ->
                    _state.update { it.copy(listZonaParkir = listZona) }
                }
                .onError { error ->
                    _events.send(EditPemakaianParkirMobilEvents.ShowSnackBarError(error.message))
                }
        }
    }

    private fun onSelectedZoneParkingChange(selectedZoneParking: ZonaParkiran?) {
        _state.update { it.copy(newSelectedZoneParking = selectedZoneParking) }
    }

    private fun saveEditPemakaianParkirMobil() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonSubmitLoading = true) }
            val currentState = _state.value
            
            val selectedInfoZona = if (currentState.newSelectedZoneParking != null) {
                InfoZonaParkir(
                    idZonaParkir = currentState.newSelectedZoneParking.idZonaParkir,
                    zoneName = currentState.newSelectedZoneParking.idZonaParkir,
                    monthlyFee = currentState.newSelectedZoneParking.monthlyFee
                )
            } else {
                currentState.oldSelectedZoneParking
            }

            if (selectedInfoZona != null) {
                val modelInfoParkirMobilBulanan = InfoPakaiParkirMobilBulanan(
                    carName = carNameState.text.toString(),
                    numberPlate = numberPlateState.text.toString(),
                    carBrand = carBrandState.text.toString(),
                    notes = notesState.text.toString().ifEmpty { null },
                    zonaParkir = selectedInfoZona
                )

                penyewaanRepository.editPemakaianParkirMobilBulanan(
                    idPenyewaan = currentState.idPenyewaan,
                    pakaiParkirMobilBulanan = modelInfoParkirMobilBulanan,
                ).onSuccess {
                    _state.update { it.copy(isButtonSubmitLoading = false) }
                    _events.send(EditPemakaianParkirMobilEvents.NavigateBackSuccessEditPemakaianParkirMobil)
                }.onError { error ->
                    _state.update { it.copy(isButtonSubmitLoading = false) }
                    _events.send(EditPemakaianParkirMobilEvents.ShowSnackBarError(error.message))
                }
            } else {
                _state.update {
                    it.copy(isButtonSubmitLoading = false)
                }
                _events.send(EditPemakaianParkirMobilEvents.ShowSnackBarError("Zona parkir tidak boleh kosong"))
            }
        }
    }

    private fun endPemakaianParkirMobil() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonEndRentalLoading = true) }
            val idPenyewaan = _state.value.idPenyewaan

            penyewaanRepository.endRentalPemakaianParkirMobilBulanan(idPenyewaan)
                .onSuccess {
                    _state.update { it.copy(isButtonEndRentalLoading = false) }
                    _events.send(EditPemakaianParkirMobilEvents.NavigateBackSuccessEditPemakaianParkirMobil)
                }
                .onError { error ->
                    _state.update { it.copy(isButtonEndRentalLoading = false) }
                    _events.send(EditPemakaianParkirMobilEvents.ShowSnackBarError(error.message))
                }
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(EditPemakaianParkirMobilEvents.NavigateBack)
        }
    }

    private fun initialData(
        idPenyewaan: String,
        pemakaianParkirMobilBulanan: InfoPakaiParkirMobilBulananSerialize?
    ) {
        _state.update {
            it.copy(
                idPenyewaan = idPenyewaan,
                oldSelectedZoneParking = pemakaianParkirMobilBulanan?.zonaParkir?.toInfoZonaParkir(),
                oldCarName = pemakaianParkirMobilBulanan?.carName ?: "",
                oldCarBrand = pemakaianParkirMobilBulanan?.carBrand ?: "",
                oldNumberPlate = pemakaianParkirMobilBulanan?.numberPlate ?: "",
                oldNotes = pemakaianParkirMobilBulanan?.notes ?: "",
            )
        }
        
        carNameState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulanan?.carName ?: "")
        carBrandState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulanan?.carBrand ?: "")
        numberPlateState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulanan?.numberPlate ?: "")
        notesState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulanan?.notes ?: "")
    }
}
