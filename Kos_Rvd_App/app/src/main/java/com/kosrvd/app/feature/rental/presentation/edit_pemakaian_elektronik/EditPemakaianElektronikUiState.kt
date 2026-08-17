package com.kosrvd.app.feature.rental.presentation.edit_pemakaian_elektronik

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.domain.models.AlatElektronik

@Immutable
data class EditPemakaianElektronikUiState(
    val idPenyewaan: String = "",
    val isButtonLoading: Boolean = false,
    val isButtonSubmitEnabled: Boolean = false,
    val isButtonAddAlatElektronikEnabled: Boolean = false,
    val listAlatElektronik: List<AlatElektronik> = emptyList(),
    val oldListAlatElektronik: List<AlatElektronik> = emptyList(),
)
