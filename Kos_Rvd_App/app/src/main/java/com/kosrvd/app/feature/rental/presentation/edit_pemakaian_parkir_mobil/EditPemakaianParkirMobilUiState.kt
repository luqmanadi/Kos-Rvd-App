package com.kosrvd.app.feature.rental.presentation.edit_pemakaian_parkir_mobil

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.feature.rental.domain.model.InfoZonaParkir
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran

@Immutable
data class EditPemakaianParkirMobilUiState(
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
    
    val listZonaParkir: List<ZonaParkiran> = emptyList(),
    val newSelectedZoneParking: ZonaParkiran? = null,
    val oldSelectedZoneParking: InfoZonaParkir? = null,

    val oldCarBrand: String = "",
    val oldCarName: String = "",
    val oldNumberPlate: String = "",
    val oldNotes: String = ""
)
