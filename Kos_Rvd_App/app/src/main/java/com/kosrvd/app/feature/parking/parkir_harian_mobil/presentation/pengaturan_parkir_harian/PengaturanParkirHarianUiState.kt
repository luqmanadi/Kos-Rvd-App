package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.pengaturan_parkir_harian

data class PengaturanParkirHarianUiState(
    val isLoading : Boolean = true,
    val errorMessage : String? = null,
    val useAutoReminderPayParking: Boolean = false,
    val isSwitchUseAutoReminderPayParkingEnabled: Boolean = true
)
