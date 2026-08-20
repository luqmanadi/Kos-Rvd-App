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
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.core.presentation.utils.calculateTotalBill
import com.kosrvd.app.core.presentation.utils.convertMillisToTimeStamp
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

    data class OnChooseIsUseParkingCarMonthly(val optionSelected: Boolean) : BuatPenyewaanActions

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

            is BuatPenyewaanActions.OnChooseIsUseParkingCarMonthly -> onChooseIsUseParkingCarMonthly(
                actions.optionSelected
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

    private fun observeStep4ValidationAndSync() {
        combine(
            snapshotFlow { carNameState.text },
            snapshotFlow { carBrandState.text },
            snapshotFlow { numberPlateState.text },
            snapshotFlow { notesState.text },
            _state // Reaksi saat isUseMonthlyParking berubah
        ) { carNameText, carBrandText, numPlateText, notesText, currentState ->
            val carName = carNameText.toString()
            val carBrand = carBrandText.toString()
            val numPlate = numPlateText.toString()
            val notes = notesText.toString()
            val isUseParkingCarMonthly = currentState.isUseMonthlyParking

            val isCarNameError = !PatternValidation.isCarNameValid(carName)
            val carNameMessageError = if (isUseParkingCarMonthly) PatternValidation.getCarNameError(carName) else UiText.DynamicString("")

            val isCarBrandError = !PatternValidation.isCarBrandValid(carBrand)
            val carBrandMessageError = if (isUseParkingCarMonthly) PatternValidation.getCarBrandError(carBrand) else UiText.DynamicString("")

            val isNumbPlateError = !PatternValidation.isNumberPlateValid(numPlate)
            val numbPlateMessageError = if (isUseParkingCarMonthly) PatternValidation.getNumberPlateError(numPlate) else UiText.DynamicString("")

            _state.update {
                it.copy(
                    isCarNameError = isCarNameError,
                    carNameError = carNameMessageError,
                    isCarBrandError = isCarBrandError,
                    carBrandError = carBrandMessageError,
                    isNumberPlateError = isNumbPlateError,
                    numberPlateError = numbPlateMessageError,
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
                    if (currentState.isUseMonthlyParking) {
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

    private fun onChooseIsUseParkingCarMonthly(optionSelected: Boolean) {
        val currentMonthlyFee = if (optionSelected) _state.value.infoZonaParkirMobil?.monthlyFee ?: 0L else 0L
        _state.update { it.copy(
            isUseMonthlyParking = optionSelected,
            monthlyFeeParkingCar = currentMonthlyFee
        ) }

        // observeStep4ValidationAndSync() dihapus dari sini karena sudah reaktif di init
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

            // Guard terakhir sebelum submit: cek apakah parkir tiba-tiba penuh
            if (currentState.isUseMonthlyParking && currentState.infoZonaParkirMobil?.isPenuh == true) {
                _events.send(BuatPenyewaanEvents.ShowSnackBarError("Kuota parkir penuh. Pilihan parkir dibatalkan otomatis."))
                _state.update { it.copy(isUseMonthlyParking = false, monthlyFeeParkingCar = 0L) }
                calculateBill()
                return@launch
            }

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

            val pemakaianParkirMobil = if (currentState.isUseMonthlyParking){
                currentState.infoZonaParkirMobil?.let { zone ->
                    InfoPakaiParkirMobilBulanan(
                        carName = currentState.carName,
                        numberPlate = currentState.numberPlate,
                        carBrand = currentState.carBrand,
                        notes = currentState.notes.ifEmpty { null },
                        zonaParkir = InfoZonaParkir(
                            idZonaParkir = zone.idZonaParkir,
                            monthlyFee = zone.monthlyFee
                        )
                    )
                }
            } else null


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
            hargaSewaParkirMobil = currentState.monthlyFeeParkingCar,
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

            getDataInitalBuatPenyewaanUseCase().collect { result ->
                result.onSuccess { initialData ->
                    val isParkingNowFull = initialData.infoZoneParking.isPenuh
                    val wasUsingParking = _state.value.isUseMonthlyParking
                    
                    _state.update {
                        var newState = it.copy(
                            isListKamarLoading = false,
                            listKamar = initialData.listKamar,
                            listPenghuni = if (initialData.listPenghuni.isNotEmpty()) listOf(null) + initialData.listPenghuni else emptyList(),
                            infoZonaParkirMobil = initialData.infoZoneParking,
                            loadKamarError = null
                        )

                        // Guard: Jika parkir tiba-tiba penuh saat admin sedang mengisi atau sudah memilih
                        if (isParkingNowFull && wasUsingParking) {
                            newState = newState.copy(
                                isUseMonthlyParking = false,
                                monthlyFeeParkingCar = 0L,
                                carName = "",
                                carBrand = "",
                                numberPlate = "",
                                notes = ""
                            )
                            // Reset TextField form parkir
                            carNameState.clearText()
                            carBrandState.clearText()
                            numberPlateState.clearText()
                            notesState.clearText()
                            
                            viewModelScope.launch {
                                _events.send(BuatPenyewaanEvents.ShowSnackBarError("Mohon maaf, kuota parkir mobil baru saja penuh. Pilihan parkir otomatis dibatalkan."))
                            }
                        }
                        newState
                    }
                    calculateBill()
                    updateButtonNextEnabled()
                }.onError { result ->
                    _state.update {
                        it.copy(
                            isListKamarLoading = false,
                            loadKamarError = result.message,
                            listKamar = emptyList(),
                            listPenghuni = emptyList(),
                            infoZonaParkirMobil = null,
                        )
                    }
                }
            }
        }
    }
}
