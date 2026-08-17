package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.tambah_zona_parkiran_mobil

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.presentation.utils.UiText

@Immutable
data class TambahZonaParkiranMobilUiState(
    val isButtonLoading: Boolean = false,
    val isButtonEnabled: Boolean = false,
    val zoneName: String = "",
    val zoneNameError: UiText? = null,
    val isZoneNameError: Boolean = false,
    val shakeTriggerZoneNameError: Int = 0,
    val biayaBulanan: String = "",
    val biayaBulananError: UiText? = null,
    val isBiayaBulananError: Boolean = false,
    val shakeTriggerBiayaBulananError: Int = 0,
    val biayaHarian: String = "",
    val biayaHarianError: UiText? = null,
    val isBiayaHarianError: Boolean = false,
    val shakeTriggerBiayaHarianError: Int = 0
)
