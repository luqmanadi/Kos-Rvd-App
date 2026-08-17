package com.kosrvd.app.feature.room.presentation.buat_kamar

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.core.domain.models.AlatElektronik

@Immutable
data class BuatKamarUiState(
    val isButtonLoading: Boolean = false,
    val isButtonCreateRoomEnabled: Boolean = false,
    val numberRoomError: UiText? = null,
    val isnumberRoomError: Boolean = false,
    val jumlahOrang: Int = 1,
    val tarifSatuOrangError: UiText? = null,
    val isTarifSatuOrangError: Boolean = false,
    val tarifDuaOrangError: UiText? = null,
    val isTarifDuaOrangError: Boolean = false,
    val layananElektronikGratisKamar: List<AlatElektronik> = emptyList(),
    val shakeTriggerNomorKamarError: Int = 0,
    val shakeTriggerTarifDuaOrangError: Int = 0,
    val shakeTriggerTarifSatuOrangError: Int = 0,
    val addButtonToolEnabled: Boolean = false
)
