package com.kosrvd.app.feature.room.presentation.buat_kamar

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.models.AlatElektronik
import com.kosrvd.app.core.domain.models.Harga
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.RupiahFormatter
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.feature.room.domain.model.BuatKamar
import com.kosrvd.app.feature.room.domain.usecase.BuatKamarUseCase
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

sealed interface BuatKamarEvents {
    data object NavigateBack: BuatKamarEvents
    data class ShowSnackBarError(val message: String): BuatKamarEvents
    data object NavigateBackSuccessBuatKamarBaru: BuatKamarEvents
}

sealed interface BuatKamarActions {
    data object NavigateBack: BuatKamarActions
    data object BuatKamarBaru: BuatKamarActions
    data class UpdateSelectJumlahOrang(val jumlahOrang: Int): BuatKamarActions
    data object AddPemakaianAlatElektronikGratis: BuatKamarActions
    data class RemovePemakaianAlatElektronikGratis(val index: Int): BuatKamarActions
}

@HiltViewModel
class BuatKamarViewModel @Inject constructor(
    private val buatKamarUseCase: BuatKamarUseCase
) : ViewModel() {

    // input state
    val numberRoomState = TextFieldState()
    val namaAlatElektronikState = TextFieldState()
    val tarifSatuOrangState = TextFieldState()
    val tarifDuaOrangState = TextFieldState()

    private val _state = MutableStateFlow(BuatKamarUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<BuatKamarEvents>()
    val events = _events.receiveAsFlow()

    init {
        observeInputValidation()
    }

    private fun observeInputValidation() {
        combine(
            snapshotFlow { numberRoomState.text },
            snapshotFlow { namaAlatElektronikState.text },
            snapshotFlow { tarifSatuOrangState.text },
            snapshotFlow { tarifDuaOrangState.text },
            _state
        ) { number, namaAlat, t1, t2, currentState ->
            val numberText = number.toString().uppercase()
            val t1Raw = RupiahFormatter.parseToRaw(t1.toString())
            val t2Raw = RupiahFormatter.parseToRaw(t2.toString())

            val isNumberValid = PatternValidation.isNomorKamarValid(numberText)
            val isT1Valid = PatternValidation.isTarifValid(t1Raw)
            val isT2Valid = if (currentState.jumlahOrang == 2) PatternValidation.isTarifValid(t2Raw) else true
            val isNamaElektronikValid = PatternValidation.isNamaElektronikValid(namaAlat.toString())

            val isButtonCreateRoomEnabled = isNumberValid && isT1Valid && isT2Valid

            _state.update { it.copy(
                isnumberRoomError = numberText.isNotEmpty() && !isNumberValid,
                numberRoomError = if (numberText.isNotEmpty() && !isNumberValid) PatternValidation.getNomorKamarError(numberText) else null,
                isTarifSatuOrangError = t1Raw.isNotEmpty() && !isT1Valid,
                tarifSatuOrangError = if (t1Raw.isNotEmpty() && !isT1Valid) PatternValidation.getTarifError(t1Raw) else null,
                isTarifDuaOrangError = currentState.jumlahOrang == 2 && t2Raw.isNotEmpty() && !isT2Valid,
                tarifDuaOrangError = if (t2Raw.isNotEmpty() && !isT2Valid) PatternValidation.getTarifError(t2Raw) else null,
                addButtonToolEnabled = isNamaElektronikValid,
                isButtonCreateRoomEnabled = isButtonCreateRoomEnabled && !it.isButtonLoading
            ) }
        }.launchIn(viewModelScope)
    }

    fun onActions(actions: BuatKamarActions){
        when(actions){
            BuatKamarActions.NavigateBack -> navigateBack()
            BuatKamarActions.AddPemakaianAlatElektronikGratis -> addPemakaianAlatElektronikGratis()
            BuatKamarActions.BuatKamarBaru -> buatKamarBaru()
            is BuatKamarActions.RemovePemakaianAlatElektronikGratis -> removePemakaianAlatElektronikGratis(actions.index)
            is BuatKamarActions.UpdateSelectJumlahOrang -> updateSelectJumlahOrang(actions.jumlahOrang)
        }
    }

    private fun updateSelectJumlahOrang(jumlahOrang: Int) {
        _state.update { it.copy(jumlahOrang = jumlahOrang) }
    }

    private fun removePemakaianAlatElektronikGratis(index: Int) {
        val currentList = _state.value.layananElektronikGratisKamar
        if (index in currentList.indices) {
            val newList = currentList.toMutableList().apply { removeAt(index) }
            _state.update { it.copy(layananElektronikGratisKamar = newList) }
        }
    }

    private fun addPemakaianAlatElektronikGratis() {
        val namaAlat = namaAlatElektronikState.text.toString()
        val newItem = AlatElektronik(
            toolName = namaAlat,
            cost = 0,
            origin = Constant.ORIGIN_KAMAR_DEFAULT
        )
        _state.update { it.copy(layananElektronikGratisKamar = it.layananElektronikGratisKamar + newItem) }
        namaAlatElektronikState.clearText()
    }

    private fun buatKamarBaru() {
        viewModelScope.launch {
            val currentState = _state.value
            _state.update { it.copy(isButtonLoading = true) }

            val numberText = numberRoomState.text.toString().uppercase()
            val t1Raw = RupiahFormatter.parseToRaw(tarifSatuOrangState.text.toString())
            val t2Raw = RupiahFormatter.parseToRaw(tarifDuaOrangState.text.toString())

            val isNumberValid = PatternValidation.isNomorKamarValid(numberText)
            val isT1Valid = PatternValidation.isTarifValid(t1Raw)
            val isT2Valid = if (currentState.jumlahOrang == 2) PatternValidation.isTarifValid(t2Raw) else true

            if (!isNumberValid || !isT1Valid || !isT2Valid) {
                _state.update { it.copy(
                    isButtonLoading = false,
                    isnumberRoomError = !isNumberValid,
                    shakeTriggerNomorKamarError = if (!isNumberValid) it.shakeTriggerNomorKamarError + 1 else it.shakeTriggerNomorKamarError,
                    isTarifSatuOrangError = !isT1Valid,
                    shakeTriggerTarifSatuOrangError = if (!isT1Valid) it.shakeTriggerTarifSatuOrangError + 1 else it.shakeTriggerTarifSatuOrangError,
                    isTarifDuaOrangError = !isT2Valid,
                    shakeTriggerTarifDuaOrangError = if (!isT2Valid) it.shakeTriggerTarifDuaOrangError + 1 else it.shakeTriggerTarifDuaOrangError
                ) }
                return@launch
            }

            val buatKamarFormat = BuatKamar(
                numberRoom = numberText,
                price = Harga(
                    onePerson = t1Raw.toLongOrNull() ?: 0L,
                    twoPersons = if (currentState.jumlahOrang == 2) t2Raw.toLongOrNull() else null
                ),
                freeService = currentState.layananElektronikGratisKamar,
                status = "Kosong"
            )

            buatKamarUseCase(buatKamarFormat)
                .onSuccess {
                    _state.update { it.copy(isButtonLoading = false) }
                    _events.send(BuatKamarEvents.NavigateBackSuccessBuatKamarBaru)
                }.onError { result ->
                    _state.update { it.copy(
                        isButtonLoading = false,
                        isnumberRoomError = result == DataError.NOMOR_KAMAR_TERPAKAI,
                        numberRoomError = if (result == DataError.NOMOR_KAMAR_TERPAKAI) UiText.DynamicString("Nomor kamar sudah terpakai") else null,
                        shakeTriggerNomorKamarError = if (result == DataError.NOMOR_KAMAR_TERPAKAI) it.shakeTriggerNomorKamarError + 1 else it.shakeTriggerNomorKamarError
                    ) }
                    _events.send(BuatKamarEvents.ShowSnackBarError(result.message))
                }
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(BuatKamarEvents.NavigateBack)
        }
    }
}
