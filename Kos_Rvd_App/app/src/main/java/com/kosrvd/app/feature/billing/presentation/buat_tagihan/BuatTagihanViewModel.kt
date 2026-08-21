package com.kosrvd.app.feature.billing.presentation.buat_tagihan

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.TypeResult
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.core.presentation.utils.convertMillisToTimeStamp
import com.kosrvd.app.feature.billing.data.mappers.toResultTagihan
import com.kosrvd.app.feature.billing.domain.model.Diskon
import com.kosrvd.app.feature.billing.domain.usecase.BuatTagihanUseCase
import com.kosrvd.app.feature.billing.domain.usecase.CalculateTotalBillUseCase
import com.kosrvd.app.feature.rental.domain.model.Penyewaan
import com.kosrvd.app.feature.rental.domain.repository.PenyewaanRepository
import com.kosrvd.app.presentation.navigation.models.ResultTagihan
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

sealed interface BuatTagihanEvents{
    data class NavigateToResult(val typeResult: TypeResult, val resultBuatTagihan: ResultTagihan): BuatTagihanEvents
    data object NavigateBack: BuatTagihanEvents
    data class ShowErrorBanner(val message: String): BuatTagihanEvents
}

sealed interface BuatTagihanActions{
    data object BuatTagihan: BuatTagihanActions
    data class UpdateItemSelected(val item: Penyewaan?): BuatTagihanActions
    data class UpdateMaintenanceFee(val maintenanceFee: Boolean): BuatTagihanActions
    data object NavigateBack: BuatTagihanActions
    data object TryAgain: BuatTagihanActions
    data class UpdatePeriod(val periodStart: Long, val periodEnd: Long, val periodString: String): BuatTagihanActions
    data class UpdateUseDiscount(val useDiscount: Boolean): BuatTagihanActions
    data class UpdateUsePenaltyFee(val usePenaltyFee: Boolean): BuatTagihanActions
    data object ShowDateRangePickerDialog: BuatTagihanActions
    data object HideDateRangePickerDialog: BuatTagihanActions
}


@HiltViewModel
class BuatTagihanViewModel @Inject constructor(
    private val buatTagihanUseCase: BuatTagihanUseCase,
    private val penyewaanRepository: PenyewaanRepository,
    private val calculateTotalBillUseCase: CalculateTotalBillUseCase,
    private val checkNetworkUseCase: CheckNetworkUseCase
): ViewModel() {

    val percentageDiscountState = TextFieldState()
    val descriptionDiscountState = TextFieldState()
    
    private val _state = MutableStateFlow(BuatTagihanUiState())
    val state = _state.asStateFlow()

    private val _events = Channel<BuatTagihanEvents>()
    val events = _events.receiveAsFlow()

    init {
        loadPenyewaan()
        observeValidation()
    }

    private fun observeValidation(){
        combine(
            snapshotFlow { percentageDiscountState.text.toString() },
            snapshotFlow { descriptionDiscountState.text.toString() }
        ){ percentDiscText, descDiscText ->
            val isError = if (percentDiscText.isEmpty()) false else !PatternValidation.isPercentageDiscountValid(percentDiscText)
            val errorText = if (percentDiscText.isEmpty()) null else PatternValidation.getPercentageDiscountError(percentDiscText)

            val descriptionDiscountError = if (descDiscText.isEmpty()) null else PatternValidation.getDescriptionDiscountError(descDiscText)
            val isDescriptionDiscountError = if (descDiscText.isEmpty()) false else !PatternValidation.isDescriptionDiscountValid(descDiscText)

            _state.update {
                it.copy(
                    percentageDiscount = percentDiscText,
                    isPercentageDiscountError = isError,
                    percentageDiscountError = errorText,
                    descriptionDiscount = descDiscText,
                    isDescriptionDiscountError = isDescriptionDiscountError,
                    descriptionDiscountError = descriptionDiscountError
                )
            }

            calculateLivePreview()
        }.launchIn(viewModelScope)
    }

    fun onActions(actions: BuatTagihanActions){
        when(actions) {
            BuatTagihanActions.BuatTagihan -> buatTagihan()
            BuatTagihanActions.NavigateBack -> navigateBack()
            BuatTagihanActions.TryAgain -> loadPenyewaan()
            is BuatTagihanActions.UpdateMaintenanceFee -> updateMaintenanceFee(actions.maintenanceFee)
            is BuatTagihanActions.UpdateItemSelected -> updateItemSelected(actions.item)
            is BuatTagihanActions.UpdatePeriod -> updatePeriod(actions.periodStart, actions.periodEnd, actions.periodString)
            is BuatTagihanActions.UpdateUseDiscount -> updateUseDiscount(actions.useDiscount)
            BuatTagihanActions.HideDateRangePickerDialog -> hideDateRangePickerDialog()
            BuatTagihanActions.ShowDateRangePickerDialog -> showDateRangePickerDialog()
            is BuatTagihanActions.UpdateUsePenaltyFee -> updateUsePenaltyFee(actions.usePenaltyFee)
        }
    }

    private fun showDateRangePickerDialog() {
        _state.update { it.copy(showDialogDatePickerRange = true) }
    }

    private fun hideDateRangePickerDialog() {
        _state.update { it.copy(showDialogDatePickerRange = false) }
    }

    private fun calculateLivePreview() {
        val currentState = _state.value

        if (currentState.itemSelected == null || currentState.selectedPeriodStart == null || currentState.selectedPeriodEnd == null) {
            _state.update { it.copy(totalBill = 0L, priceDiscount = 0L, isShowContent = false) }
            return
        }

        val roomRentalFee = if (currentState.itemSelected.listResident.size == 2) {
            currentState.itemSelected.infoKamar.currentRoomRentalCost.twoPersons
        } else {
            currentState.itemSelected.infoKamar.currentRoomRentalCost.onePerson
        } ?: 0

        val parkingFee = currentState.itemSelected.pemakaianParkirMobilBulanan?.zonaParkir?.monthlyFee
        val electronics = currentState.itemSelected.pemakaianAlatElektronikBulanan

        val result = calculateTotalBillUseCase(
            roomRentalFee = roomRentalFee,
            parkingFee = parkingFee,
            electronics = electronics,
            maintenanceFee = currentState.maintenanceFee,
            periodStart = currentState.selectedPeriodStart,
            periodEnd = currentState.selectedPeriodEnd,
            useDiscount = currentState.useDiscount,
            percentageDiscount = currentState.percentageDiscount,
            usePenaltyFee = currentState.usePenaltyFee
        )

        val discount = if (!currentState.useDiscount) null else Diskon(
            percent = if (currentState.percentageDiscount.isEmpty()) 0 else currentState.percentageDiscount.toInt(),
            price = result.priceDiscount,
            description = currentState.descriptionDiscount
        )

        _state.update {
            it.copy(
                totalBill = result.finalBill,
                priceDiscount = result.priceDiscount,
                isShowContent = true,
                currentRentalCostBySumResident = roomRentalFee,
                discount = discount,
                sumDayPeriodeBill = result.sumDayPeriodeBill,
                prorataDetail = result.prorataDetail
            )
        }
    }

    private fun updatePeriod(periodStart: Long, periodEnd: Long, periodString: String) {
        _state.update {
            it.copy(
                selectedPeriodStart = periodStart,
                selectedPeriodEnd = periodEnd,
                selectedPeriod = periodString,
                isSelectedPeriodError = false,
                selectedPeriodError = null,
                showDialogDatePickerRange = false
            )
        }
        calculateLivePreview()
    }

    private fun updateUseDiscount(useDiscount: Boolean) {
        _state.update {
            it.copy(
                useDiscount = useDiscount,
                isPercentageDiscountError = if (!useDiscount) false else it.isPercentageDiscountError,
                isDescriptionDiscountError = if (!useDiscount) false else it.isDescriptionDiscountError
            )
        }
        calculateLivePreview()
    }

    private fun updateItemSelected(item: Penyewaan?) {
        _state.update { it.copy(itemSelected = item)}
        calculateLivePreview()
    }

    private fun updateMaintenanceFee(maintenanceFee: Boolean) {
        _state.update { it.copy(maintenanceFee = maintenanceFee) }
        calculateLivePreview()
    }

    private fun updateUsePenaltyFee(usePenaltyFee: Boolean) {
        _state.update { it.copy(usePenaltyFee = usePenaltyFee) }
        calculateLivePreview()
    }

    private fun loadPenyewaan() {
        viewModelScope.launch {
            _state.update { it.copy(isButtonErrorLoading = true) }

            if (!checkNetworkUseCase()){
                _state.update {
                    it.copy(
                        isButtonErrorLoading = false,
                        loadError = "Gagal ambil data penyewa dikarenakan Tidak ada koneksi internet. Mohon cek kembali jaringan Anda.",
                        listPenyewaan = emptyList()
                    )
                }
                return@launch
            }

            penyewaanRepository.getAllPenyewaanActive()
                .onSuccess { result ->
                    _state.update { it.copy(listPenyewaan = result, loadError = null, isButtonErrorLoading = false) } }
                .onError { result ->
                    _state.update { it.copy(listPenyewaan = emptyList(), loadError = result.message, isButtonErrorLoading = false) }
                }
        }
    }

    private fun navigateBack() {
        viewModelScope.launch { _events.send(BuatTagihanEvents.NavigateBack) }
    }

    private fun buatTagihan() {
        viewModelScope.launch {
            val currentState = _state.value
            _state.update { it.copy(isButtonLoading = true) }

            val itemSelected = currentState.itemSelected
            val maintenanceFee = currentState.maintenanceFee
            val periodStart = currentState.selectedPeriodStart
            val periodEnd = currentState.selectedPeriodEnd
            val isUseDiscount = currentState.useDiscount
            val percentageDiscount = currentState.percentageDiscount
            val descriptionDiscount = currentState.descriptionDiscount
            val priceDiscount = currentState.priceDiscount
            val isUsePenaltyFee = currentState.usePenaltyFee

            if (itemSelected == null) {
                _state.update { it.copy(isButtonLoading = false) }
                _events.send(BuatTagihanEvents.ShowErrorBanner("Belum Memilih Penyewa Kamar"))
                return@launch
            }

            if (periodStart == null || periodEnd == null) {
                _state.update {
                    it.copy(
                        isButtonLoading = false,
                        isSelectedPeriodError = true,
                        selectedPeriodError = UiText.DynamicString("Pilih tanggal periode tagihan")
                    )
                }
                return@launch
            }

            if (isUseDiscount){
                val isPercentageValid = PatternValidation.isPercentageDiscountValid(percentageDiscount)
                val isDescriptionValid = PatternValidation.isDescriptionDiscountValid(descriptionDiscount)

                if (!isPercentageValid || !isDescriptionValid) {
                    _state.update {
                        it.copy(
                            isButtonLoading = false,
                            isPercentageDiscountError = !isPercentageValid,
                            percentageDiscountError = if (!isPercentageValid) PatternValidation.getPercentageDiscountError(percentageDiscount) else null,
                            shakeTriggerPercentageDiscountError = if (!isPercentageValid) it.shakeTriggerPercentageDiscountError + 1 else it.shakeTriggerPercentageDiscountError,
                            isDescriptionDiscountError = !isDescriptionValid,
                            descriptionDiscountError = if (!isDescriptionValid) PatternValidation.getDescriptionDiscountError(descriptionDiscount) else null,
                            shakeTriggerDescriptionDiscountError = if (!isDescriptionValid) it.shakeTriggerDescriptionDiscountError + 1 else it.shakeTriggerDescriptionDiscountError
                        )
                    }
                    return@launch
                }
            }

            val totalBill = currentState.totalBill
            val diskon = if (isUseDiscount){
                Diskon(
                    percent = percentageDiscount.toInt(),
                    price = priceDiscount,
                    description = descriptionDiscount
                )
            } else { null }
            val periodStartConvert = convertMillisToTimeStamp(periodStart)
            val periodEndConvert = convertMillisToTimeStamp(periodEnd)
            val sumDayPeriodeBill = currentState.sumDayPeriodeBill
            val prorataDetail = currentState.prorataDetail

            buatTagihanUseCase(
                item = itemSelected,
                maintenanceFee = maintenanceFee,
                periodStart = periodStartConvert,
                periodEnd = periodEndConvert,
                diskon = diskon,
                totalBill = totalBill,
                sumDayPeriodeBill = sumDayPeriodeBill,
                prorataDetail = prorataDetail,
                usePenaltyFee = isUsePenaltyFee
            )
                .onSuccess { result->
                    _state.update { it.copy(isButtonLoading = false) }
                    navigateToResult(resultBuatTagihan = result.toResultTagihan())
                }
                .onError { result->
                    _state.update { it.copy(isButtonLoading = false) }
                    _events.send(BuatTagihanEvents.ShowErrorBanner(result.message))
                }
        }
    }

    private fun navigateToResult(resultBuatTagihan: ResultTagihan) {
        viewModelScope.launch { _events.send(BuatTagihanEvents.NavigateToResult(TypeResult.PEMBUATAN_TAGIHAN, resultBuatTagihan)) }
    }
}
