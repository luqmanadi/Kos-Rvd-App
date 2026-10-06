package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.list_parkir_harian_mobil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase.GetParkirHarianMobilListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ListParkirHarianMobilEvents {
    data object NavigateBack: ListParkirHarianMobilEvents
    data object NavigateToCheckInOrCatatParkir: ListParkirHarianMobilEvents
    data class NavigateToDetailParkirHarianMobil(val idParkirHarianMobil: String): ListParkirHarianMobilEvents
    data object NavigateToSettings: ListParkirHarianMobilEvents
}

sealed interface ListParkirHarianMobilActions {
    data object OnBackClicked: ListParkirHarianMobilActions
    data object TryAgain: ListParkirHarianMobilActions
    data class OnCardClicked(val idParkirHarianMobil: String): ListParkirHarianMobilActions
    data object OnCheckInOrCatatManualClicked: ListParkirHarianMobilActions
    data object OnSettingsClicked: ListParkirHarianMobilActions
    data class OnFilterChipSelected(val filter: FilterChipParkirHarian): ListParkirHarianMobilActions
}

@HiltViewModel
class ListParkirHarianMobilViewModel @Inject constructor(
    private val getParkirHarianMobilListUseCase: GetParkirHarianMobilListUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ListParkirHarianMobilUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<ListParkirHarianMobilEvents>()
    val events = _events.receiveAsFlow()

    init {
        loadDataListParkirHarianMobil()
    }

    fun onActions(actions: ListParkirHarianMobilActions){
        when(actions){
            ListParkirHarianMobilActions.OnBackClicked -> navigateBack()
            is ListParkirHarianMobilActions.OnCardClicked -> navigateToDetailParkirHarianMobil(actions.idParkirHarianMobil)
            ListParkirHarianMobilActions.OnCheckInOrCatatManualClicked -> navigateToCheckInOrCatatParkir()
            ListParkirHarianMobilActions.TryAgain -> loadDataListParkirHarianMobil()
            ListParkirHarianMobilActions.OnSettingsClicked -> navigateToSettings()
            is ListParkirHarianMobilActions.OnFilterChipSelected -> onFilterChipSelected(actions.filter)
        }
    }

    private fun navigateToSettings() {
        viewModelScope.launch {
            _events.send(ListParkirHarianMobilEvents.NavigateToSettings)
        }
    }

    private fun onFilterChipSelected(filter: FilterChipParkirHarian) {
        _state.update { it.copy(selectedFilterChip = filter) }
    }

    private fun navigateToCheckInOrCatatParkir() {
        viewModelScope.launch {
            _events.send(ListParkirHarianMobilEvents.NavigateToCheckInOrCatatParkir)
        }
    }

    private fun navigateToDetailParkirHarianMobil(idParkirHarianMobil: String) {
        viewModelScope.launch {
            _events.send(ListParkirHarianMobilEvents.NavigateToDetailParkirHarianMobil(idParkirHarianMobil))
        }
    }

    private fun navigateBack() {
        viewModelScope.launch {
            _events.send(ListParkirHarianMobilEvents.NavigateBack)
        }
    }

    private var loadListParkirHarianMobilJob: Job? = null

    private fun loadDataListParkirHarianMobil() {
        loadListParkirHarianMobilJob?.cancel()
        loadListParkirHarianMobilJob = viewModelScope.launch {
            // Tampilkan loading awal jika list masih kosong
            if (_state.value.historyList.isEmpty() && _state.value.allParkingList.isEmpty()) {
                _state.update { it.copy(isLoading = true, loadError = null) }
            }

            getParkirHarianMobilListUseCase().collect { result ->
                result.onSuccess { dataUi ->
                    val isPenghuni = dataUi.role == Role.PENGHUNI
                    val isAdmin = dataUi.role == Role.ADMIN

                    val historyList = if (isPenghuni){
                        dataUi.list.filter { it.parkingStatus != Constant.SEDANG_PARKIR }
                    } else emptyList()
                    val activeParking = if (isPenghuni) {
                        dataUi.list.firstOrNull { it.parkingStatus == Constant.SEDANG_PARKIR }
                    } else null
                    val allParkingList = if (isAdmin) dataUi.list else emptyList()

                    _state.update { state ->
                        state.copy(
                            isLoading = false,
                            historyList = historyList,
                            allParkingList = allParkingList,
                            activeParking = activeParking,
                            role = dataUi.role,
                            loadError = null
                        )
                    }
                }.onError {
                    _state.update { it.copy(isLoading = false, loadError = it.loadError) }
                }
            }
        }
    }
}