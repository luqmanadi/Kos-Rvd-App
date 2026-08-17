package com.kosrvd.app.feature.rental.presentation.detail_penyewaan

import androidx.compose.runtime.Immutable
import com.kosrvd.app.feature.rental.presentation.models.PenyewaUi

@Immutable
data class DetailPenyewaanUiState(
    val idPenyewa: String = "",
    val isLoading: Boolean = true,
    val penyewaUi: PenyewaUi? = null,
    val loadError: String? = null,
    val showDialogEndRental: Boolean = false,
    val isButtonLoadingEndRental: Boolean = false,
    val showDialogDeleteRental: Boolean = false,
    val isButtonLoadingDeleteRental: Boolean = false
)
