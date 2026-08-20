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
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.mappers.toInfoZonaParkir
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.repository.ZonaParkiranMobilRepository
import com.kosrvd.app.feature.rental.domain.model.InfoPakaiParkirMobilBulanan
import com.kosrvd.app.feature.rental.domain.repository.PenyewaanRepository
import com.kosrvd.app.presentation.navigation.NavigationScreen
import com.kosrvd.app.presentation.navigation.models.CustomNavTypes
import com.kosrvd.app.presentation.navigation.models.InfoPakaiParkirMobilBulananSerialize
import com.kosrvd.app.presentation.navigation.models.toInfoPakaiParkirMobilBulanan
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
    data object AddPemakaianParkirMobil : EditPemakaianParkirMobilActions
    data object TryAgain : EditPemakaianParkirMobilActions
}

@HiltViewModel
class EditPemakaianParkirMobilViewModel @Inject constructor(
    private val penyewaanRepository: PenyewaanRepository,
    savedStateHandle: SavedStateHandle,
    private val zonaParkiranMobilRepository: ZonaParkiranMobilRepository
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

            val hasChanged = if (currentState.parkingCarNowInUsed != null) {
                // Mode Edit Data: Harus valid DAN ada perubahan dari data awal
                name != currentState.oldCarName ||
                brand != currentState.oldCarBrand ||
                plate != currentState.oldNumberPlate ||
                notesText != currentState.oldNotes
            } else {
                // Mode Tambah Data: Harus valid DAN kuota masih ada
                currentState.infoZonaParkirNow?.isPenuh == false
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
            EditPemakaianParkirMobilActions.SaveEditPemakaianParkirMobil -> saveEditPemakaianParkirMobil()
            EditPemakaianParkirMobilActions.AddPemakaianParkirMobil -> addPemakaianParkirMobil()
            EditPemakaianParkirMobilActions.TryAgain -> loadDataZonaParkirNewest()
        }
    }

    private var dataZonaParkirJob: Job? = null
    private fun loadDataZonaParkirNewest() {
        dataZonaParkirJob?.cancel()
        dataZonaParkirJob = viewModelScope.launch {
            val currentState = _state.value
            if (currentState.infoZonaParkirNow == null) {
                _state.update { it.copy(isLoadingLoadData = true) }
            }

            zonaParkiranMobilRepository.getZonaParkirStream().collect { result ->
                result.onSuccess { data ->
                    val isBecameFull = data.isPenuh
                    val isModeAdd = _state.value.parkingCarNowInUsed == null
                    
                    _state.update {
                        it.copy(
                            isLoadingLoadData = false,
                            infoZonaParkirNow = data,
                            loadDataError = null
                        )
                    }

                    if (isModeAdd && isBecameFull) {
                        _events.send(EditPemakaianParkirMobilEvents.ShowSnackBarError("Mohon maaf, kuota parkir mobil baru saja penuh."))
                    }
                }.onError { error ->
                    _state.update {
                        it.copy(
                            isLoadingLoadData = false,
                            loadDataError = error.message
                        )
                    }
                }
            }
        }
    }

    private fun addPemakaianParkirMobil() {
        viewModelScope.launch {
            val currentState = _state.value
            
            // Guard: Cek ketersediaan kuota tepat sebelum submit
            if (currentState.infoZonaParkirNow == null || currentState.infoZonaParkirNow.isPenuh) {
                _events.send(EditPemakaianParkirMobilEvents.ShowSnackBarError("Mohon maaf, kuota parkir mobil sudah penuh."))
                return@launch
            }

            _state.update { it.copy(isButtonSubmitLoading = true) }

            val modelInfoParkirMobilBulanan = InfoPakaiParkirMobilBulanan(
                carName = carNameState.text.toString(),
                numberPlate = numberPlateState.text.toString(),
                carBrand = carBrandState.text.toString(),
                notes = notesState.text.toString().ifEmpty { null },
                zonaParkir = currentState.infoZonaParkirNow.toInfoZonaParkir()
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
        }
    }

    private fun saveEditPemakaianParkirMobil() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonSubmitLoading = true) }
            val currentState = _state.value

            if (currentState.parkingCarNowInUsed != null) {
                val dataInfoParkirTerbaru = InfoPakaiParkirMobilBulanan(
                    carName = carNameState.text.toString(),
                    numberPlate = numberPlateState.text.toString(),
                    carBrand = carBrandState.text.toString(),
                    notes = notesState.text.toString().ifEmpty { null },
                    zonaParkir = currentState.parkingCarNowInUsed.zonaParkir
                )

                penyewaanRepository.editPemakaianParkirMobilBulanan(
                    idPenyewaan = currentState.idPenyewaan,
                    pakaiParkirMobilBulanan = dataInfoParkirTerbaru,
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
                _events.send(EditPemakaianParkirMobilEvents.ShowSnackBarError("Data Pemakaian Parkir Anda Saat Ini Tidak Ada. Solusi Akhiri Sewa"))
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
        pemakaianParkirMobilBulananSerialize: InfoPakaiParkirMobilBulananSerialize?
    ) {
        if (pemakaianParkirMobilBulananSerialize != null){
            _state.update {
                it.copy(
                    loadDataError = null,
                    isLoadingLoadData = false,
                    idPenyewaan = idPenyewaan,
                    parkingCarNowInUsed = pemakaianParkirMobilBulananSerialize.toInfoPakaiParkirMobilBulanan(),
                    oldCarName = pemakaianParkirMobilBulananSerialize.carName,
                    oldCarBrand = pemakaianParkirMobilBulananSerialize.carBrand,
                    oldNumberPlate = pemakaianParkirMobilBulananSerialize.numberPlate,
                    oldNotes = pemakaianParkirMobilBulananSerialize.notes ?: "",
                )
            }

            carNameState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulananSerialize.carName)
            carBrandState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulananSerialize.carBrand)
            numberPlateState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulananSerialize.numberPlate)
            notesState.setTextAndPlaceCursorAtEnd(pemakaianParkirMobilBulananSerialize.notes ?: "")
        } else{
            _state.update { it.copy(idPenyewaan = idPenyewaan) }
            loadDataZonaParkirNewest()
        }
    }
}
