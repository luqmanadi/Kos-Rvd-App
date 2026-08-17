package com.kosrvd.app.feature.room.presentation.edit_kamar

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.models.AlatElektronik
import com.kosrvd.app.core.domain.models.Harga
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.RupiahFormatter
import com.kosrvd.app.core.presentation.utils.toNumberRoomFormat
import com.kosrvd.app.feature.rental.domain.repository.PenyewaanRepository
import com.kosrvd.app.feature.room.domain.repository.KamarRepository
import com.kosrvd.app.feature.room.domain.usecase.UpdateNomorKamarUseCase
import com.kosrvd.app.feature.room.domain.utils.TypeEditKamar
import com.kosrvd.app.presentation.navigation.NavigationScreen
import com.kosrvd.app.presentation.navigation.models.CustomNavTypes
import com.kosrvd.app.presentation.navigation.models.EditTypeKamar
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

sealed interface EditKamarEvents {
    data object NavigateBack: EditKamarEvents
    data class ShowSnackBarError(val message: String): EditKamarEvents
    data class NavigateBackSuccessEditKamar(val typeEditKamar: TypeEditKamar): EditKamarEvents
}

sealed interface EditKamarActions {
    data object NavigateBack: EditKamarActions
    data class UpdateSelectJumlahOrang(val jumlahOrang: Int): EditKamarActions
    data object AddPemakaianAlatElektronikGratis: EditKamarActions
    data class RemovePemakaianAlatElektronikGratis(val index: Int): EditKamarActions
    data object SaveEditKamar: EditKamarActions
}

@HiltViewModel
class EditKamarViewModel @Inject constructor(
    private val kamarRepository: KamarRepository,
    private val updateNomorKamarUseCase: UpdateNomorKamarUseCase,
    private val penyewaanRepository: PenyewaanRepository,
    private val savedStateHandle: SavedStateHandle,
    private val checkNetworkUseCase: CheckNetworkUseCase
): ViewModel() {

    // input state
    val numberRoomState = TextFieldState()
    val namaAlatElektronikState = TextFieldState()
    val tarifSatuOrangState = TextFieldState()
    val tarifDuaOrangState = TextFieldState()

    private val _state = MutableStateFlow(EditKamarUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<EditKamarEvents>()
    val events = _events.receiveAsFlow()

    private var originalData: EditTypeKamar? = null

    init {
        val arguments = savedStateHandle.toRoute<NavigationScreen.EditKamarScreen>(
            typeMap = mapOf(typeOf<EditTypeKamar>() to CustomNavTypes.EditTypeKamarType)
        )

        initialDataEditShow(arguments.editTypeKamar, arguments.typeEditKamar, arguments.idKamar)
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

            // Validation
            val isNumberValid = PatternValidation.isNomorKamarValid(numberText)
            val isT1Valid = PatternValidation.isTarifValid(t1Raw)
            val isT2Valid = PatternValidation.isTarifValid(t2Raw)
            val isNamaElektronikValid = PatternValidation.isNamaElektronikValid(namaAlat.toString())

            // Check if data changed
            val hasChanged = when (currentState.typeEditKamar) {
                TypeEditKamar.EDIT_NOMOR_KAMAR -> {
                    numberText != originalData?.nomorKamar
                }
                TypeEditKamar.EDIT_TARIF_KAMAR -> {
                    val oldT1 = originalData?.tarifKamar?.onePerson?.toString() ?: ""
                    val oldT2 = originalData?.tarifKamar?.twoPersons?.toString() ?: ""
                    val oldJumlahOrang = if (originalData?.tarifKamar?.twoPersons != null) 2 else 1
                    
                    t1Raw != oldT1 || t2Raw != oldT2 || currentState.jumlahOrang != oldJumlahOrang
                }
                TypeEditKamar.EDIT_LAYANAN_ALAT_ELEKTRONIK_GRATIS -> {
                    currentState.layananElektronikGratisKamar != currentState.oldLayananElektronikGratisKamar
                }
                else -> false
            }

            _state.update { it.copy(
                isnumberRoomError = !isNumberValid,
                numberRoomError = PatternValidation.getNomorKamarError(numberText),
                isTarifSatuOrangError = !isT1Valid,
                tarifSatuOrangError = PatternValidation.getTarifError(t1Raw),
                isTarifDuaOrangError = currentState.jumlahOrang == 2 && !isT2Valid,
                tarifDuaOrangError = PatternValidation.getTarifError(t2Raw),
                addButtonElectronicEnabled = isNamaElektronikValid,
                saveButtonEnabled = hasChanged && !it.isButtonLoading
            ) }
        }.launchIn(viewModelScope)
    }

    fun onActions(actions: EditKamarActions){
        when(actions){
            EditKamarActions.AddPemakaianAlatElektronikGratis -> addPemakaianAlatElektronikGratis()
            EditKamarActions.NavigateBack -> navigateBack()
            is EditKamarActions.RemovePemakaianAlatElektronikGratis -> removePemakaianAlatElektronikGratis(actions.index)
            EditKamarActions.SaveEditKamar -> saveEditKamar()
            is EditKamarActions.UpdateSelectJumlahOrang -> updateSelectJumlahOrang(actions.jumlahOrang)
        }
    }

    private fun updateSelectJumlahOrang(jumlahOrang: Int) {
        _state.update { it.copy(jumlahOrang = jumlahOrang) }
    }

    private fun saveEditKamar() {
        viewModelScope.launch {
            val currentState = _state.value
            _state.update { it.copy(isButtonLoading = true) }
            val idKamar = currentState.idKamar

            if (!checkNetworkUseCase()){
                val typeEdit = when(currentState.typeEditKamar){
                    TypeEditKamar.EDIT_NOMOR_KAMAR -> "Nomor Kamar"
                    TypeEditKamar.EDIT_TARIF_KAMAR -> "Tarif Kamar"
                    TypeEditKamar.EDIT_LAYANAN_ALAT_ELEKTRONIK_GRATIS -> "Layanan Alat Elektronik Gratis"
                    null -> "Type Edit Kosong"
                }
                _state.update { it.copy(isButtonLoading = false) }
                _events.send(EditKamarEvents.ShowSnackBarError("Gagal Perbarui $typeEdit dikarenakan Tidak ada koneksi internet. Mohon cek kembali jaringan Anda."))
                return@launch
            }

            when(val typeEditKamar = currentState.typeEditKamar) {
                TypeEditKamar.EDIT_NOMOR_KAMAR -> {
                    val numberRoom = numberRoomState.text.toString().uppercase()
                    if (!PatternValidation.isNomorKamarValid(numberRoom)){
                        _state.update { it.copy(
                            isButtonLoading = false,
                            isnumberRoomError = true,
                            shakeTriggerNomorKamarError = it.shakeTriggerNomorKamarError + 1
                        ) }
                        return@launch
                    }

                    updateNomorKamarUseCase(idKamar, nomorKamarBaru = numberRoom)
                        .onSuccess {
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditKamarEvents.NavigateBackSuccessEditKamar(typeEditKamar))
                        }.onError { result ->
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditKamarEvents.ShowSnackBarError(result.message))
                        }
                }
                TypeEditKamar.EDIT_TARIF_KAMAR -> {
                    val t1Raw = RupiahFormatter.parseToRaw(tarifSatuOrangState.text.toString())
                    val t2Raw = RupiahFormatter.parseToRaw(tarifDuaOrangState.text.toString())
                    
                    val isT1Valid = PatternValidation.isTarifValid(t1Raw)
                    val isT2Valid = if (currentState.jumlahOrang == 2) PatternValidation.isTarifValid(t2Raw) else true

                    if (!isT1Valid || !isT2Valid) {
                        _state.update { it.copy(
                            isButtonLoading = false,
                            isTarifSatuOrangError = !isT1Valid,
                            isTarifDuaOrangError = !isT2Valid,
                            shakeTriggerTarifSatuOrangError = if (!isT1Valid) it.shakeTriggerTarifSatuOrangError + 1 else it.shakeTriggerTarifSatuOrangError,
                            shakeTriggerTarifDuaOrangError = if (!isT2Valid) it.shakeTriggerTarifDuaOrangError + 1 else it.shakeTriggerTarifDuaOrangError
                        ) }
                        return@launch
                    }

                    val tarifKamarBaru = Harga(
                        onePerson = t1Raw.toLongOrNull() ?: 0L,
                        twoPersons = if (currentState.jumlahOrang == 2) t2Raw.toLongOrNull() else null
                    )

                    kamarRepository.updateTarifKamar(idKamar, tarifKamarBaru)
                        .onSuccess {
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditKamarEvents.NavigateBackSuccessEditKamar(typeEditKamar))
                        }.onError { result ->
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditKamarEvents.ShowSnackBarError(result.message))
                        }
                }
                TypeEditKamar.EDIT_LAYANAN_ALAT_ELEKTRONIK_GRATIS -> {
                    kamarRepository.updateLayananAlatElektronikGratis(idKamar, currentState.layananElektronikGratisKamar)
                        .onSuccess {
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditKamarEvents.NavigateBackSuccessEditKamar(typeEditKamar))
                        }.onError { result ->
                            _state.update { it.copy(isButtonLoading = false) }
                            _events.send(EditKamarEvents.ShowSnackBarError(result.message))
                        }
                }
                null -> {
                    _state.update { it.copy(isButtonLoading = false) }
                    _events.send(EditKamarEvents.ShowSnackBarError("Type Edit Kosong"))
                }
            }
        }
    }

    private fun removePemakaianAlatElektronikGratis(index: Int) {
        val newList = _state.value.layananElektronikGratisKamar.toMutableList().apply { removeAt(index) }
        _state.update { it.copy(layananElektronikGratisKamar = newList) }
    }

    private fun addPemakaianAlatElektronikGratis() {
        val namaAlat = namaAlatElektronikState.text.toString()
        val newItem = AlatElektronik(toolName = namaAlat, cost = 0, origin = Constant.ORIGIN_KAMAR_DEFAULT)
        _state.update { it.copy(layananElektronikGratisKamar = it.layananElektronikGratisKamar + newItem) }
        namaAlatElektronikState.clearText()
    }

    private fun navigateBack() {
        viewModelScope.launch { _events.send(EditKamarEvents.NavigateBack) }
    }

    private fun initialDataEditShow(data: EditTypeKamar, typeEdit: TypeEditKamar, idKamar: String){
        originalData = data
        viewModelScope.launch {
            when(typeEdit){
                TypeEditKamar.EDIT_NOMOR_KAMAR -> {
                    numberRoomState.setTextAndPlaceCursorAtEnd(data.nomorKamar ?: "")
                    _state.update { it.copy(
                        typeEditKamar = typeEdit,
                        nomorKamarConstant = data.nomorKamar?.toNumberRoomFormat() ?: "",
                        idKamar = idKamar
                    ) }
                }
                TypeEditKamar.EDIT_TARIF_KAMAR -> {
                    tarifSatuOrangState.setTextAndPlaceCursorAtEnd(RupiahFormatter.format(data.tarifKamar.onePerson.toString()))
                    tarifDuaOrangState.setTextAndPlaceCursorAtEnd(RupiahFormatter.format(data.tarifKamar.twoPersons?.toString() ?: ""))
                    
                    val initialJumlahOrang = if (data.tarifKamar.twoPersons != null) 2 else 1
                    _state.update { it.copy(
                        idKamar = idKamar,
                        isLoadingTarifKamar = true,
                        typeEditKamar = typeEdit,
                        jumlahOrang = initialJumlahOrang,
                        oldJumlahOrang = initialJumlahOrang,
                        nomorKamarConstant = data.nomorKamar?.toNumberRoomFormat() ?: "",
                        status = data.statusKamar ?: ""
                    ) }

                    if (data.statusKamar == "Dipakai" && initialJumlahOrang == 2) {
                        penyewaanRepository.getJumlahPenghuniByIdKamarAndStatusPenyewaanAktif(idKamar)
                            .onSuccess { result ->
                                _state.update { it.copy(isLoadingTarifKamar = false, enableEditCapacity = result != 2) }
                            }.onError { result ->
                                _events.send(EditKamarEvents.ShowSnackBarError(result.message))
                                _state.update { it.copy(isLoadingTarifKamar = false, enableEditCapacity = true) }
                            }
                    } else {
                        _state.update { it.copy(isLoadingTarifKamar = false, enableEditCapacity = true) }
                    }
                }
                TypeEditKamar.EDIT_LAYANAN_ALAT_ELEKTRONIK_GRATIS -> {
                    val list = data.layananElektronikKamar?.map { AlatElektronik(it.toolName, it.cost, it.origin) } ?: emptyList()
                    _state.update { it.copy(
                        idKamar = idKamar,
                        typeEditKamar = typeEdit,
                        nomorKamarConstant = data.nomorKamar?.toNumberRoomFormat() ?: "",
                        layananElektronikGratisKamar = list,
                        oldLayananElektronikGratisKamar = list
                    ) }
                }
            }
        }
    }
}
