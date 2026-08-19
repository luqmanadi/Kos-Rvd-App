package com.kosrvd.app.feature.rental.presentation.buat_penyewaan

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.util.fastJoinToString
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.models.Account
import com.kosrvd.app.core.domain.models.AlatElektronik
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.RupiahFormatter
import com.kosrvd.app.core.presentation.utils.calculateTotalBill
import com.kosrvd.app.core.presentation.utils.convertMillisToTimeStamp
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import com.kosrvd.app.feature.rental.domain.model.BuatPenyewaan
import com.kosrvd.app.feature.rental.domain.model.InfoKamarSewa
import com.kosrvd.app.feature.rental.domain.model.InfoPakaiParkirMobilBulanan
import com.kosrvd.app.feature.rental.domain.model.InfoPenghuni
import com.kosrvd.app.feature.rental.domain.model.InfoZonaParkir
import com.kosrvd.app.feature.rental.domain.repository.PenyewaanRepository
import com.kosrvd.app.feature.rental.domain.usecase.GetDataInitalBuatPenyewaanUseCase
import com.kosrvd.app.feature.room.domain.model.Kamar
import com.kosrvd.app.presentation.navigation.models.ResultCreatePenyewaan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface BuatPenyewaanEvents {
    data object NavigateBack : BuatPenyewaanEvents
    data class NavigateToResultScreen(val resultCreatePenyewaan: ResultCreatePenyewaan) :
        BuatPenyewaanEvents

    data class ShowSnackBarError(val message: String) : BuatPenyewaanEvents
}

sealed interface BuatPenyewaanActions {
    data object NavigateBack : BuatPenyewaanActions
    data object AddPenyewaan : BuatPenyewaanActions
    data object NextPage : BuatPenyewaanActions
    data object BackPage : BuatPenyewaanActions
    data object TryAgain : BuatPenyewaanActions
    data class OnSelectedKamarChange(val selectedKamar: Kamar) : BuatPenyewaanActions
    data class OnSelectedPenghuniPertamaChange(val selectedPenghuniPertama: Account?) :
        BuatPenyewaanActions

    data class OnSelectedPenghuniKeduaChange(val selectedPenghuniKedua: Account?) :
        BuatPenyewaanActions

    data class OnSelectedZoneParkingChange(val selectedZoneParking: ZonaParkiran?) :
        BuatPenyewaanActions

    data object AddAlatElektronik : BuatPenyewaanActions
    data class RemoveAlatElektronik(val index: Int) : BuatPenyewaanActions
    data object OpenDatePickerDialog: BuatPenyewaanActions
    data object CloseDatePickerDialog: BuatPenyewaanActions
    data class SaveDatePicker(val selectedStartDateMillis: Long): BuatPenyewaanActions
}

@HiltViewModel
class BuatPenyewaanViewModel @Inject constructor(
    private val getDataInitalBuatPenyewaanUseCase: GetDataInitalBuatPenyewaanUseCase,
    private val penyewaanRepository: PenyewaanRepository,
    private val checkNetworkUseCase: CheckNetworkUseCase
) : ViewModel() {

    // input state form
    val namaAlatElektronikState = TextFieldState()
    val hargaPemakaianAlatState = TextFieldState()

    val carNameState = TextFieldState()
    val carBrandState = TextFieldState()
    val numberPlateState = TextFieldState()
    val notesState = TextFieldState()

    private val _state = MutableStateFlow(BuatPenyewaanUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<BuatPenyewaanEvents>()
    val events = _events.receiveAsFlow()

    init {
        loadInitalDataPenyewaan()
        observeStep3Validation()
        observeStep4ValidationAndSync()
    }

    fun onActions(actions: BuatPenyewaanActions) {
        when (actions) {
            BuatPenyewaanActions.AddAlatElektronik -> addAlatElektronik()
            BuatPenyewaanActions.AddPenyewaan -> addPenyewaan()
            BuatPenyewaanActions.NavigateBack -> navigateBack()
            BuatPenyewaanActions.NextPage -> nextPage()
            BuatPenyewaanActions.BackPage -> backPage()
            BuatPenyewaanActions.TryAgain -> loadInitalDataPenyewaan()
            is BuatPenyewaanActions.OnSelectedKamarChange -> onSelectedKamarChange(actions.selectedKamar)
            is BuatPenyewaanActions.OnSelectedPenghuniKeduaChange -> onSelectedPenghuniKeduaChange(
                actions.selectedPenghuniKedua
            )

            is BuatPenyewaanActions.OnSelectedPenghuniPertamaChange -> onSelectedPenghuniPertamaChange(
                actions.selectedPenghuniPertama
            )

            is BuatPenyewaanActions.OnSelectedZoneParkingChange -> onSelectedZoneParkingChange(
                actions.selectedZoneParking
            )
            is BuatPenyewaanActions.RemoveAlatElektronik -> removeAlatElektronik(actions.index)
            BuatPenyewaanActions.CloseDatePickerDialog -> closeDatePickerDialog()
            BuatPenyewaanActions.OpenDatePickerDialog -> openDatePickerDialog()
            is BuatPenyewaanActions.SaveDatePicker -> saveDatePicker(actions.selectedStartDateMillis)
        }
    }

    private fun saveDatePicker(date: Long) {
        _state.update { it.copy(selectedStartDateMillis = date, showDialogDatePicker = false) }
        updateButtonNextEnabled()
    }

    private fun closeDatePickerDialog() {
        _state.update { it.copy(showDialogDatePicker = false) }
    }

    private fun openDatePickerDialog(){
        _state.update { it.copy(showDialogDatePicker = true) }
    }

    private fun observeStep3Validation(){
        combine(
            snapshotFlow { namaAlatElektronikState.text },
            snapshotFlow { hargaPemakaianAlatState.text }
        ){ namaText, hargaText ->
            val namaAlat = namaText.toString()
            val rawPriceString = RupiahFormatter.parseToRaw(hargaText.toString())

            val isNamaValid = PatternValidation.isNamaElektronikValid(namaAlat)
            val isPriceValid = PatternValidation.isHargaSewaValid(rawPriceString)

            _state.update { it.copy(isButtonAddAlatElektronikEnabled = isNamaValid && isPriceValid) }
        }.launchIn(viewModelScope)
    }

    private fun observeStep4ValidationAndSync(){
        combine(
            snapshotFlow { carNameState.text },
            snapshotFlow { carBrandState.text },
            snapshotFlow { numberPlateState.text },
            snapshotFlow { notesState.text }
        ){ carNameText, carBrandText, numPlateText, notesText ->
            val carName = carNameText.toString()
            val carBrand = carBrandText.toString()
            val numPlate = numPlateText.toString()
            val notes = notesText.toString()
            val selectedZoneParking = _state.value.selectedZoneParking

            val isCarNameError = !PatternValidation.isCarNameValid(carName)
            val carNameMessageError = if (selectedZoneParking != null) PatternValidation.getCarNameError(carName) else null

            val isCarBrandError = !PatternValidation.isCarBrandValid(carBrand)
            val carBrandMessageError = if (selectedZoneParking != null) PatternValidation.getCarBrandError(carBrand) else null

            val isNumbPlateError = !PatternValidation.isNumberPlateValid(numPlate)
            val numbPlateMessageError = if (selectedZoneParking != null) PatternValidation.getNumberPlateError(numPlate) else null

            _state.update {
                it.copy(
                    isCarNameError = isCarNameError,
                    carNameError = carNameMessageError,
                    isCarBrandError = isCarBrandError,
                    carBrandError = carBrandMessageError,
                    isNumberPlateError = isNumbPlateError,
                    numberPlateError = numbPlateMessageError,
                    // Sync values for summary
                    carName = carName,
                    carBrand = carBrand,
                    numberPlate = numPlate,
                    notes = notes
                )
            }
            updateButtonNextEnabled()
        }.launchIn(viewModelScope)
    }

    private fun backPage() {
        _state.update {
            val currentPage = it.currentPage
            if (currentPage > 1) {
                var newState = it.copy(currentPage = currentPage - 1)
                // Reset input elektronik jika meninggalkan halaman 3
                if (currentPage == 3) {
                    namaAlatElektronikState.clearText()
                    hargaPemakaianAlatState.clearText()
                }
                // Update roomPrice jika mau ke page 1
                else if (currentPage == 2) {
                    newState = newState.updateRoomPrice()
                }
                newState
            } else it
        }
        updateButtonNextEnabled()
    }

    private fun nextPage() {
        _state.update {
            val sizePage = it.listNamePage.size
            val currentPage = it.currentPage
            if (currentPage < sizePage) {
                var newState = it.copy(currentPage = currentPage + 1)
                // Reset input elektronik jika meninggalkan halaman 3
                if (currentPage == 3) {
                    namaAlatElektronikState.clearText()
                    hargaPemakaianAlatState.clearText()
                } else if (currentPage == 2) {
                    val names = mutableListOf<String>()
                    it.selectedPenghuniPertama?.let { p1 -> names.add(p1.name) }
                    it.selectedPenghuniKedua?.let { p2 -> names.add(p2.name) }

                    newState = newState.copy(listNamePenghuni = names).updateRoomPrice()
                }
                newState
            } else it
        }
        updateButtonNextEnabled()
        calculateBill()
    }

    private fun BuatPenyewaanUiState.updateRoomPrice(): BuatPenyewaanUiState {
        val price =
            if (this.selectedPenghuniKedua != null && this.selectedKamar?.price?.twoPersons != null) {
                this.selectedKamar.price.twoPersons
            } else {
                this.selectedKamar?.price?.onePerson ?: 0L
            }
        return this.copy(roomPrice = price)
    }

    private fun updateButtonNextEnabled() {
        _state.update { currentState ->
            val isEnabled = when (currentState.currentPage) {
                1 -> currentState.selectedKamar != null
                2 -> {
                    currentState.selectedPenghuniPertama != null &&
                            currentState.selectedPenghuniPertama != currentState.selectedPenghuniKedua
                            && currentState.selectedStartDateMillis != null
                }
                3 -> true
                4 -> {
                    if (currentState.selectedZoneParking != null) {
                        !currentState.isCarNameError &&
                                !currentState.isCarBrandError &&
                                !currentState.isNumberPlateError
                    } else true
                }
                5 -> true
                else -> false
            }
            currentState.copy(isButtonNextEnabled = isEnabled)
        }
    }

    private fun onSelectedZoneParkingChange(selectedZoneParking: ZonaParkiran?) {
        if (selectedZoneParking == null) {
            carNameState.clearText()
            carBrandState.clearText()
            numberPlateState.clearText()
            notesState.clearText()

            _state.update {
                it.copy(
                    selectedZoneParking = null,
                    carNameError = null,
                    isCarNameError = false,
                    carBrandError = null,
                    isCarBrandError = false,
                    numberPlateError = null,
                    isNumberPlateError = false,
                    carName = "",
                    carBrand = "",
                    numberPlate = "",
                    notes = ""
                )
            }
        } else {
            _state.update { it.copy(selectedZoneParking = selectedZoneParking) }
        }

        observeStep4ValidationAndSync()
        calculateBill()
    }

    private fun onSelectedPenghuniPertamaChange(selectedPenghuniPertama: Account?) {
        _state.update { it.copy(selectedPenghuniPertama = selectedPenghuniPertama) }
        updateButtonNextEnabled()
    }

    private fun onSelectedPenghuniKeduaChange(selectedPenghuniKedua: Account?) {
        _state.update { it.copy(selectedPenghuniKedua = selectedPenghuniKedua) }
        updateButtonNextEnabled()
    }

    private fun onSelectedKamarChange(selectedKamar: Kamar) {
        _state.update { currentState ->
            val currentAddOns = currentState.listAlatElektronik.filter { it.origin == Constant.ADD_ON }
            val updatedListElektronik = selectedKamar.freeService.map { it.copy(origin = Constant.ORIGIN_KAMAR_DEFAULT) } + currentAddOns

            currentState.copy(
                selectedKamar = selectedKamar,
                listAlatElektronik = updatedListElektronik
            ).updateRoomPrice()
        }
        updateButtonNextEnabled()
        calculateBill()
    }

    private fun removeAlatElektronik(index: Int) {
        val currentList = _state.value.listAlatElektronik
        if (index in currentList.indices) {
            val newList = currentList.toMutableList().apply { removeAt(index) }
            _state.update { it.copy(listAlatElektronik = newList) }
            calculateBill()
        }
    }

    private fun addAlatElektronik() {
        val namaAlat = namaAlatElektronikState.text.toString()
        val hargaAlat = hargaPemakaianAlatState.text.toString()
        val rawPriceString = RupiahFormatter.parseToRaw(hargaAlat)
        val cost = rawPriceString.toLongOrNull() ?: 0L

        val alatBaru = AlatElektronik(
            toolName = namaAlat,
            cost = cost,
            origin = Constant.ADD_ON
        )

        _state.update {
            it.copy(
                listAlatElektronik = it.listAlatElektronik + alatBaru,
                isButtonAddAlatElektronikEnabled = false
            )
        }

        namaAlatElektronikState.clearText()
        hargaPemakaianAlatState.clearText()

        calculateBill()
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(BuatPenyewaanEvents.NavigateBack)
        }
    }

    private fun addPenyewaan() {
        viewModelScope.launch {
            val currentState = _state.value

            if (currentState.selectedKamar == null || currentState.selectedPenghuniPertama == null || currentState.selectedStartDateMillis == null) {
                _events.send(BuatPenyewaanEvents.ShowSnackBarError("Data kamar, penghuni pertama, dan tanggal mulai sewa wajib diisi"))
                return@launch
            }

            _state.update { it.copy(isButtonSubmitLoading = true) }

            if (!checkNetworkUseCase()){
                _state.update { it.copy(isButtonSubmitLoading = false) }
                _events.send(BuatPenyewaanEvents.ShowSnackBarError("Tidak ada koneksi internet. Mohon cek kembali jaringan Anda."))
                return@launch
            }

            val listResident = mutableListOf<InfoPenghuni>()
            listResident.add(InfoPenghuni(idAkun = currentState.selectedPenghuniPertama.idAkun, name = currentState.selectedPenghuniPertama.name))
            currentState.selectedPenghuniKedua?.let { listResident.add(InfoPenghuni(idAkun = it.idAkun, name = it.name)) }

            val infoKamar = InfoKamarSewa(
                idKamar = currentState.selectedKamar.idKamar,
                currentRoomRentalCost = currentState.selectedKamar.price,
                numberRoom = currentState.selectedKamar.numberRoom
            )

            val pemakaianParkirMobil = currentState.selectedZoneParking?.let { zone ->
                InfoPakaiParkirMobilBulanan(
                    carName = currentState.carName,
                    numberPlate = currentState.numberPlate,
                    carBrand = currentState.carBrand,
                    notes = currentState.notes.ifEmpty { null },
                    zonaParkir = InfoZonaParkir(
                        idZonaParkir = zone.idZonaParkir,
                        zoneName = zone.idZonaParkir,
                        monthlyFee = zone.monthlyFee
                    )
                )
            }

            val buatPenyewaanModel = BuatPenyewaan(
                listResident = listResident,
                infoKamar = infoKamar,
                pemakaianAlatElektronikBulanan = currentState.listAlatElektronik,
                pemakaianParkirMobilBulanan = pemakaianParkirMobil,
                rentalStartDate = convertMillisToTimeStamp(currentState.selectedStartDateMillis),
                rentalCompletionDate = null,
                rentalStatus = Constant.ACTIVE
            )

            penyewaanRepository.buatPenyewaan(buatPenyewaanModel)
                .onSuccess { penyewaan ->
                    _state.update { it.copy(isButtonSubmitLoading = false) }
                    _events.send(
                        BuatPenyewaanEvents.NavigateToResultScreen(
                            ResultCreatePenyewaan(
                                idPenyewaan = penyewaan.idPenyewa,
                                status = penyewaan.rentalStatus,
                                nomorKamar = penyewaan.infoKamar.numberRoom,
                                penghuni = penyewaan.listResident.map { it.name }.fastJoinToString(separator = " & "),
                                totalTagihan = calculateTotalBill(
                                    hargaSewaKamar = if (penyewaan.listResident.size == 2 && penyewaan.infoKamar.currentRoomRentalCost.twoPersons != null) penyewaan.infoKamar.currentRoomRentalCost.twoPersons else penyewaan.infoKamar.currentRoomRentalCost.onePerson,
                                    hargaSewaParkirMobil = penyewaan.pemakaianParkirMobilBulanan?.zonaParkir?.monthlyFee,
                                    hargaPemakaianElektronik = penyewaan.pemakaianAlatElektronikBulanan
                                )
                            )
                        )
                    )
                }
                .onError { error ->
                    _state.update { it.copy(isButtonSubmitLoading = false) }
                    _events.send(BuatPenyewaanEvents.ShowSnackBarError(error.message))
                }
        }
    }

    private fun calculateBill() {
        val currentState = _state.value
        val total = calculateTotalBill(
            hargaSewaKamar = currentState.roomPrice,
            hargaSewaParkirMobil = currentState.selectedZoneParking?.monthlyFee,
            hargaPemakaianElektronik = currentState.listAlatElektronik
        )
        _state.update { it.copy(totalBiaya = total) }
    }


    private fun loadInitalDataPenyewaan() {
        viewModelScope.launch {
            _state.update { it.copy(isListKamarLoading = true, loadKamarError = null) }

            if (!checkNetworkUseCase()){
                _state.update {
                    it.copy(
                        isListKamarLoading = false,
                        loadKamarError = "Tidak ada koneksi internet. Mohon cek kembali jaringan Anda.",
                        listKamar = emptyList()
                    )
                }
                return@launch
            }

            getDataInitalBuatPenyewaanUseCase()
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isListKamarLoading = false,
                            listKamar = result.listKamar,
                            listPenghuni = if (result.listPenghuni.isNotEmpty()) listOf(null) + result.listPenghuni else emptyList(),
                            listZoneParking = if (result.listZoneParking.isNotEmpty()) listOf(null) + result.listZoneParking else emptyList(),
                            loadKamarError = null
                        )
                    }
                }
                .onError { result ->
                    _state.update {
                        it.copy(
                            isListKamarLoading = false,
                            loadKamarError = result.message,
                            listKamar = emptyList()
                        )
                    }
                }
        }
    }
}
