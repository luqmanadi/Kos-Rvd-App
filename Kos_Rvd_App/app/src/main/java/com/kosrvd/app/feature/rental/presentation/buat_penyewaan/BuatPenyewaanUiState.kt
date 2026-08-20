package com.kosrvd.app.feature.rental.presentation.buat_penyewaan

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.domain.models.Account
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.core.domain.models.AlatElektronik
import com.kosrvd.app.feature.room.domain.model.Kamar
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran


@Immutable
data class BuatPenyewaanUiState(
    val isListKamarLoading: Boolean = true,
    val loadKamarError: String? = null,
    val listKamar: List<Kamar> = emptyList(),
    val selectedKamar: Kamar? = null,
    val listPenghuni: List<Account?> = emptyList(),
    val selectedPenghuniPertama: Account? = null,
    val selectedPenghuniKedua: Account? = null,
    val infoZonaParkirMobil: ZonaParkiran? = null,
    val isUseMonthlyParking: Boolean = false,
    val listAlatElektronik: List<AlatElektronik> = emptyList(),

    val carName: String = "",
    val carNameError: UiText = UiText.DynamicString(""),
    val isCarNameError: Boolean = false,

    val carBrand: String = "",
    val carBrandError: UiText= UiText.DynamicString(""),
    val isCarBrandError: Boolean = false,

    val numberPlate: String = "",
    val numberPlateError: UiText= UiText.DynamicString(""),
    val isNumberPlateError: Boolean = false,

    val notes: String = "",

    val listNamePenghuni: List<String> = emptyList(),
    val monthlyFeeParkingCar: Long = 0,
    val roomPrice: Long = 0,
    val totalBiaya: Long = 0,
    val currentPage: Int = 1,
    val isButtonAddAlatElektronikEnabled: Boolean = false,
    val isButtonNextEnabled: Boolean = false,
    val isButtonSubmitLoading: Boolean = false,
    val showDialogDatePicker: Boolean = false,
    val selectedStartDateMillis: Long? = null,
    val listNamePage: List<String> = listOf("Kamar", "Penghuni", "Elektronik", "Parkir", "Konfirmasi")
)