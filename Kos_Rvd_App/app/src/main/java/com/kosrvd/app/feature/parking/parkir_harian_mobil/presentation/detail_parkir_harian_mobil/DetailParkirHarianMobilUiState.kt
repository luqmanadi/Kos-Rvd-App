package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.detail_parkir_harian_mobil

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.DetailParkirHarianMobilUi

@Immutable
data class DetailParkirHarianMobilUiState(
    val isLoading: Boolean = true,
    val idParkirHarianMobil: String = "",
    val role: Role = Role.EMPTY,
    val dataDetailParkirHarianMobil: DetailParkirHarianMobilUi? = null,
    val loadError: String? = null,
    val isButtonKonfirmasiSudahBayarLoading: Boolean = false,
    val isButtonHapusLoading: Boolean = false,
    val isButtonKeluarkanMobilLoading: Boolean = false,
    val isKonfirmasiSudahBayarDialogVisible: Boolean = false,
    val isKonfirmasiKeluarkanMobilDialogVisible: Boolean = false,
    val isHapusDialogVisible: Boolean = false
)
