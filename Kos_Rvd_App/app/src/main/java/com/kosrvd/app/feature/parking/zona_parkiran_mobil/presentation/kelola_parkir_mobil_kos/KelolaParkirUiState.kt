package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.kelola_parkir_mobil_kos

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.presentation.utils.PatternValidation
import com.kosrvd.app.core.presentation.utils.UiText
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran

@Immutable
data class KelolaParkirUiState(
    val isLoading: Boolean = true,
    val zonaParkiran: ZonaParkiran? = null,
    val tempSlotTamu: Int = 0,
    val tempBiayaBulanan: String = "",
    val shakeTriggerBiayaBulananError: Int = 0,
    val tempBiayaHarian: String = "",
    val shakeTriggerBiayaHarianError: Int = 0,
    val loadError: String? = null,
    val isBottomSheetOpen: Boolean = false,
    val isDialogSaveSlotDipakaiOlehTamuHomestayOpen: Boolean = false,
    val buttonSaveEditSlotDipakaiOlehTamuHomestayLoading: Boolean = false,
    val buttonSaveEditTarifLoading: Boolean = false
){
    // Batas Max Slot Tamu yang bisa diisi (Slot Kosong + Slot Tamu Firestore)
    val maxSlotTamuAllowed: Int
        get() = (zonaParkiran?.slotTersedia ?: 0) + (zonaParkiran?.slotDipakaiOlehTamuHomestay ?: 0)
    val isBiayaBulananError: Boolean
        get() = tempBiayaBulanan.isNotEmpty() && !PatternValidation.isBiayaBulananValid(tempBiayaBulanan)

    val biayaBulananError: UiText
        get() = PatternValidation.getBiayaBulananError(tempBiayaBulanan)

    val isBiayaHarianError : Boolean
        get() = tempBiayaHarian.isNotEmpty() && !PatternValidation.isBiayaHarianValid(tempBiayaHarian)

    val biayaHarianError: UiText
        get() = PatternValidation.getBiayaHarianError(tempBiayaHarian)


    val isSaveSlotDipakaiOlehTamuHomestayEnabled: Boolean
        get() {
            val zona = zonaParkiran ?: return false
            val isDataChanged = tempSlotTamu != zona.slotDipakaiOlehTamuHomestay
            val isValidQuota = tempSlotTamu in 0..maxSlotTamuAllowed
            val isNotLoading = !buttonSaveEditSlotDipakaiOlehTamuHomestayLoading

            return isDataChanged && isValidQuota && isNotLoading
        }

    val isSaveTarifEnabled: Boolean
        get()  {
            if (zonaParkiran==null) return false

            val bulananInput = tempBiayaBulanan.toLongOrNull() ?: 0L
            val harianInput = tempBiayaHarian.toLongOrNull() ?: 0L

            val isDataChanged = bulananInput != zonaParkiran.monthlyFee ||
                    harianInput != zonaParkiran.dailyCosts

            val isValidInput = bulananInput > 0 && harianInput > 0 && !isBiayaBulananError && !isBiayaHarianError

            return isDataChanged && isValidInput
        }

    val increaseSlotDipakaiOlehTamuHomestayEnabled: Boolean
        get() = zonaParkiran != null && tempSlotTamu < maxSlotTamuAllowed

    val decreaseSlotDipakaiOlehTamuHomestayEnabled: Boolean
        get() = zonaParkiran != null && tempSlotTamu > 0
}
