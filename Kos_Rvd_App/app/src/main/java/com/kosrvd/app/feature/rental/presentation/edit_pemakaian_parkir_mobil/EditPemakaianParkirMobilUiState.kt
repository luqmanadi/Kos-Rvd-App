package com.kosrvd.app.feature.rental.presentation.edit_pemakaian_parkir_mobil

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.feature.rental.domain.model.InfoZonaParkir
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import com.kosrvd.app.feature.rental.domain.model.InfoPakaiParkirMobilBulanan

@Immutable
data class EditPemakaianParkirMobilUiState(
    val isLoadingLoadData: Boolean = false,
    val idPenyewaan: String = "",
    val isButtonSubmitLoading: Boolean = false,
    val isButtonEndRentalLoading: Boolean = false,
    val isButtonSubmitEnabled: Boolean = false,
    
    val numberPlateError: UiText? = null,
    val isNumberPlateError: Boolean = false,
    
    val carBrandError: UiText? = null,
    val isCarBrandError: Boolean = false,
    
    val carNameError: UiText? = null,
    val isCarNameError: Boolean = false,

    val infoZonaParkirNow: ZonaParkiran? = null,
    val parkingCarNowInUsed: InfoPakaiParkirMobilBulanan? = null,
    val loadDataError: String? = null,

    val oldCarBrand: String = "",
    val oldCarName: String = "",
    val oldNumberPlate: String = "",
    val oldNotes: String = ""
)
