package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.tambah_parkir_harian_mobil

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.InfoPenghuniParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.CheckLocationAndGpsStatusUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.GetDataPrimaryInitialParkingCarUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.ObserveParkingLocationValidationUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.TambahParkirHarianMobilUseCase
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ActivePicker
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ConditionParkingCar
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ParkingLocationValidation
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.PaymentParkingStatus
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.TypeDateTime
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

sealed interface CheckInOrCatatParkirHarianMobilEvents {
    data object NavigateBack: CheckInOrCatatParkirHarianMobilEvents
    data object NavigateBackSuccessAddParkirHarianMobil: CheckInOrCatatParkirHarianMobilEvents
    data class ShowSnackBarErrorMessage(val message: String): CheckInOrCatatParkirHarianMobilEvents
    data object NavigateToSettingGps: CheckInOrCatatParkirHarianMobilEvents
}

sealed interface CheckInOrCatatParkirHarianMobilActions {
    data object NavigateBack: CheckInOrCatatParkirHarianMobilActions
    data object SubmitParking: CheckInOrCatatParkirHarianMobilActions
    data class UpdateSelectedPenghuni(val selectedPenghuni: InfoPenghuniParking?): CheckInOrCatatParkirHarianMobilActions
    data class UpdateSelectedConditionParking(val selectedConditionParking: ConditionParkingCar): CheckInOrCatatParkirHarianMobilActions
    data class UpdateSelectedPaymentStatus(val selectedPaymentStatus: PaymentParkingStatus): CheckInOrCatatParkirHarianMobilActions
    data class UpdateSelectedDate(val selectedDate: Long?, val typeDateTime: TypeDateTime): CheckInOrCatatParkirHarianMobilActions
    data class UpdateSelectedTime(val selectedHourTime: Int?, val selectedMinuteTime: Int?, val typeDateTime: TypeDateTime): CheckInOrCatatParkirHarianMobilActions
    data class OpenPicker(val picker: ActivePicker) : CheckInOrCatatParkirHarianMobilActions
    data object ClosePicker : CheckInOrCatatParkirHarianMobilActions
    data object UpdatePermissionChange: CheckInOrCatatParkirHarianMobilActions
    data object OpenGPSSetting: CheckInOrCatatParkirHarianMobilActions
    data object TryAgainPrimary: CheckInOrCatatParkirHarianMobilActions
    data object TryAgainGetLocation: CheckInOrCatatParkirHarianMobilActions
}

@HiltViewModel
class CheckInOrCatatParkirHarianMobilViewModel @Inject constructor(
    private val tambahParkirHarianMobilUseCase: TambahParkirHarianMobilUseCase,
    private val getDataPrimaryInitialParkingCarUseCase: GetDataPrimaryInitialParkingCarUseCase,
    private val checkLocationAndGpsStatusUseCase: CheckLocationAndGpsStatusUseCase,
    private val observerParkingLocationValidationUseCase: ObserveParkingLocationValidationUseCase
): ViewModel() {
    val carNameState = TextFieldState()
    val carBrandState = TextFieldState()
    val numberPlateState = TextFieldState()
    val notesState = TextFieldState()
    private val _state = MutableStateFlow(CheckInOrCatatParkirHarianMobilUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<CheckInOrCatatParkirHarianMobilEvents>()
    val events = _events.receiveAsFlow()

    private var collectDataJob: Job? = null
    private var collectValidationJob: Job? = null


    init {
        initialLoad()
        observeValidationAndSync()
    }

    fun onActions(actions: CheckInOrCatatParkirHarianMobilActions){
        when(actions){
            CheckInOrCatatParkirHarianMobilActions.NavigateBack -> navigateBack()
            CheckInOrCatatParkirHarianMobilActions.SubmitParking -> handleSubmitParking()
            CheckInOrCatatParkirHarianMobilActions.TryAgainPrimary -> initialLoad()
            is CheckInOrCatatParkirHarianMobilActions.UpdateSelectedDate -> updateSelectedDate(actions.selectedDate, actions.typeDateTime)
            is CheckInOrCatatParkirHarianMobilActions.UpdateSelectedTime -> updateSelectedTime(actions.selectedHourTime, actions.selectedMinuteTime, actions.typeDateTime)
            is CheckInOrCatatParkirHarianMobilActions.UpdateSelectedPenghuni -> updateInfoPenghuniParking(actions.selectedPenghuni)
            is CheckInOrCatatParkirHarianMobilActions.UpdateSelectedConditionParking -> updateSelectedConditionParking(actions.selectedConditionParking)
            is CheckInOrCatatParkirHarianMobilActions.UpdateSelectedPaymentStatus -> updateSelectedPaymentStatus(actions.selectedPaymentStatus)
            CheckInOrCatatParkirHarianMobilActions.OpenGPSSetting -> navigateToSettingGps()
            CheckInOrCatatParkirHarianMobilActions.UpdatePermissionChange -> checkLocationAndGpsStatus()
            CheckInOrCatatParkirHarianMobilActions.TryAgainGetLocation -> observeParkingLocationValidation()
            CheckInOrCatatParkirHarianMobilActions.ClosePicker -> closePicker()
            is CheckInOrCatatParkirHarianMobilActions.OpenPicker -> openPicker(actions.picker)
        }
    }

    private fun openPicker(picker: ActivePicker) {
        _state.update { it.copy(activePicker = picker) }
    }

    private fun navigateToSettingGps() {
        viewModelScope.launch {
            _events.send(CheckInOrCatatParkirHarianMobilEvents.NavigateToSettingGps)
        }
    }

    private fun closePicker() {
        _state.update { it.copy(activePicker = null) }
    }
    private fun updateSelectedPaymentStatus(selectedPaymentStatus: PaymentParkingStatus) {
        _state.update { it.copy(selectedPaymentStatus = selectedPaymentStatus) }
    }

    private fun updateSelectedConditionParking(selectedConditionParking: ConditionParkingCar) {
        _state.update { it.copy(selectedStatusParking = selectedConditionParking) }
    }

    private fun initialLoad(){
        // 1. Load Data Primary
        loadFirstData()

        // 2. Check Status GPS & Location
        val role = _state.value.role
        if (role == Role.PENGHUNI){
            checkLocationAndGpsStatus()
        }
    }

    private fun loadFirstData(){
        collectDataJob?.cancel()
        collectDataJob = viewModelScope.launch {
            _state.update { it.copy(isLoadingPage = true, loadError = null) }

            getDataPrimaryInitialParkingCarUseCase().collect { result ->
                result.onSuccess { data ->
                    _state.update {
                        it.copy(
                            isLoadingPage = false,
                            loadError = null,
                            zonaParkiran = data.zonaParkiran,
                            role = data.role,
                            dataRolePenghuni = data.infoPenghuni,
                            listDataPenghuni = data.listPenghuni
                        )
                    }
                }.onError { error ->
                    _state.update { it.copy(isLoadingPage = false, loadError = error.message) }
                }
            }
        }
    }

    private fun checkLocationAndGpsStatus(){
        viewModelScope.launch {
            _state.update { it.copy(locationBannerState = LocationBannerState.LoadingPermissionOrGps) }

            checkLocationAndGpsStatusUseCase()
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            hasLocationAccess = result.isPermissionGranted,
                            hasGpsActive = result.isGpsEnabled
                        )
                    }

                    if (result.isGpsEnabled && result.isPermissionGranted){
                        observeParkingLocationValidation()
                    }

                }.onError { result ->
                    _state.update {
                        it.copy(
                            locationBannerState = LocationBannerState.Error(result.message)
                        )
                    }
                }
        }
    }

    private fun observeParkingLocationValidation(){
        collectValidationJob?.cancel()
        collectValidationJob = viewModelScope.launch {
            _state.update { it.copy(locationBannerState = LocationBannerState.Checking) }

            observerParkingLocationValidationUseCase().collect { result ->
                result.onSuccess { data ->
                    val bannerState = when(data){
                        is ParkingLocationValidation.AccuracyTooLow -> {
                            LocationBannerState.Error(
                                message = $$"Sinyal GPS kurang presisi (±$${data.accuracyMeters.toInt()}m). Silakan coba di area yang lebih terbuka."
                            )
                        }
                        is ParkingLocationValidation.InsideRadius -> {
                            LocationBannerState.InsideRadius(
                                distanceMeters = data.distanceMeters.toInt(),
                                accuracyMeters = data.accuracyMeters.toInt()
                            )
                        }
                        is ParkingLocationValidation.OutsideRadius -> {
                            LocationBannerState.OutsideRadius(
                                distanceMeters = data.distanceMeters.toInt(),
                                accuracyMeters = data.accuracyMeters.toInt()
                            )
                        }
                    }
                    _state.update { it.copy(locationBannerState = bannerState) }
                }.onError { error ->
                    _state.update { it.copy(locationBannerState = LocationBannerState.Error(error.message)) }
                }
            }
        }
    }

    private fun observeValidationAndSync() {
        combine(
            snapshotFlow { carNameState.text },
            snapshotFlow { carBrandState.text },
            snapshotFlow { numberPlateState.text },
            snapshotFlow { notesState.text }
        ) { carNameText, carBrandText, numPlateText, notesText ->
            val carName = carNameText.toString()
            val carBrand = carBrandText.toString()
            val numPlate = numPlateText.toString()
            val notes = notesText.toString()

            val isCarNameError = !PatternValidation.isCarNameValid(carName)
            val carNameMessageError = PatternValidation.getCarNameError(carName)

            val isCarBrandError = !PatternValidation.isCarBrandValid(carBrand)
            val carBrandMessageError = PatternValidation.getCarBrandError(carBrand)

            val isNumbPlateError = !PatternValidation.isNumberPlateValid(numPlate)
            val numbPlateMessageError = PatternValidation.getNumberPlateError(numPlate)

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
        }.launchIn(viewModelScope)
    }

    private fun updateInfoPenghuniParking(dataPenghuni: InfoPenghuniParking?) {
        val isError = dataPenghuni == null
        val errorText = if (!isError) null else UiText.StringResource(R.string.please_selected_resident_parking_car)
        _state.update {
            it.copy(
                selectedPenghuni = dataPenghuni,
                isSelectedPenghuniError = isError,
                selectedPenghuniError = errorText
            )
        }
    }

    private fun updateSelectedTime(selectedHourTime: Int?, selectedMinuteTime: Int?, typeDateTime: TypeDateTime) {
        when(typeDateTime){
            TypeDateTime.WAKTU_MULAI -> {
                _state.update { it.copy(selectedStartHour = selectedHourTime, selectedStartMinute = selectedMinuteTime, activePicker = null) }
            }
            TypeDateTime.WAKTU_AKHIR -> {
                _state.update { it.copy(selectedCompletionHour = selectedHourTime, selectedCompletionMinute = selectedMinuteTime, activePicker = null) }
            }
        }
    }

    private fun updateSelectedDate(selectedDate: Long?, typeDateTime: TypeDateTime) {
        when(typeDateTime){
            TypeDateTime.WAKTU_MULAI -> {
                _state.update { it.copy(selectedStartDate = selectedDate, activePicker = null) }
            }
            TypeDateTime.WAKTU_AKHIR -> {
                _state.update { it.copy(selectedCompletionDate = selectedDate, activePicker = null) }
            }
        }
    }

    private fun handleSubmitParking() {
        val currentState = _state.value

        // Validasi tambahan: Pastikan tombol memang aktif
        if (!currentState.isButtonSubmitEnabled || currentState.isButtonSubmitLoading) return

        when (currentState.role) {
            Role.PENGHUNI -> executePenghuniCheckIn()
            Role.ADMIN -> executeAdminCatatParkir()
            Role.EMPTY -> return
        }
    }

    private fun executeAdminCatatParkir(){

    }

    private fun executePenghuniCheckIn(){

    }
    private fun submitParking() {
//        viewModelScope.launch {
//            _state.update { it.copy(isButtonSubmitLoading = true) }
//
//            val selectedParkingZone = _state.value.selectedZoneParking
//            val userName = _state.value.userName
//            val numberPlate = _state.value.numberPlate
//            val carBrand = _state.value.carBrand
//            val carName = _state.value.carName
//            val notes = _state.value.notes
//            val startDate = _state.value.selectedStartDate
//            val completionDate = _state.value.selectedCompletionDate
//            val totalCost = _state.value.totalCost
//
//            if (selectedParkingZone == null) {
//                _state.update { it.copy(isButtonSubmitLoading = false) }
//                _events.send(CheckInOrCatatParkirHarianMobilEvents.ShowSnackBarErrorMessage("Pilih Zona Parkir Terlebih Dahulu"))
//                return@launch
//            }
//
//            if (userName.isEmpty() || numberPlate.isEmpty() || carBrand.isEmpty() || carName.isEmpty()) {
//                _state.update { it.copy(isButtonSubmitLoading = false) }
//                _events.send(CheckInOrCatatParkirHarianMobilEvents.ShowSnackBarErrorMessage("Semua data harus diisi"))
//                return@launch
//            }
//
//            if (startDate == null || completionDate == null) {
//                _state.update { it.copy(isButtonSubmitLoading = false) }
//                _events.send(CheckInOrCatatParkirHarianMobilEvents.ShowSnackBarErrorMessage("Semua tanggal harus diisi"))
//                return@launch
//            }
//
//            val dataPrimary = DataParking(
//                numberPlate = numberPlate,
//                carBrand = carBrand,
//                carName = carName,
//                notes = notes
//            )
//
//            val infoPenghuniParking = InfoPenghuniParking(
//                idPemakai = TODO() ,
//                namaPemakai = TODO(),
//                kamarPemakai = TODO()
//            )
//
//            tambahParkirHarianMobilUseCase(
//                idZonaParkir = selectedParkingZone.idZonaParkir,
//                startDate = startDate,
//                completionDate = completionDate,
//                totalCost = totalCost
//            ).onSuccess {
//                _state.update { it.copy(isButtonSubmitLoading = false) }
//                _events.send(CheckInOrCatatParkirHarianMobilEvents.NavigateBackSuccessAddParkirHarianMobil)
//            }.onError { result ->
//                _state.update { it.copy(isButtonSubmitLoading = false) }
//                _events.send(CheckInOrCatatParkirHarianMobilEvents.ShowSnackBarErrorMessage(result.message))
//            }
//
//        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(CheckInOrCatatParkirHarianMobilEvents.NavigateBack)
        }
    }

}
