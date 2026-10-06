package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.list_parkir_harian_mobil

import androidx.compose.runtime.Immutable
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.ParkirHarianItemUi

@Immutable
data class ListParkirHarianMobilUiState(
    val isLoading: Boolean = false,
    val historyList: List<ParkirHarianItemUi> = emptyList(),
    val activeParking: ParkirHarianItemUi? = null,
    val allParkingList: List<ParkirHarianItemUi> = emptyList(),
    val role: Role = Role.EMPTY,
    val selectedFilterChip: FilterChipParkirHarian = FilterChipParkirHarian.ALL,
    val loadError: String? = null
){
    val totalPemakaiCount: Int
        get() = allParkingList.size

    val checkInButtonEnabled: Boolean
        get() = role != Role.PENGHUNI || activeParking == null

    // List Terpisah berdasarkan Status
    val parkingCompletedList: List<ParkirHarianItemUi>
        get() = allParkingList.filter { it.parkingStatus == Constant.SELESAI_PARKIR }

    val parkingPaidList: List<ParkirHarianItemUi>
        get() = allParkingList.filter { it.paymentStatus == Constant.SUDAH_BAYAR }

    val parkingUnpaidList: List<ParkirHarianItemUi>
        get() = allParkingList.filter { it.paymentStatus == Constant.BELUM_BAYAR }

    val parkingRejectedList: List<ParkirHarianItemUi>
        get() = allParkingList.filter { it.parkingStatus == Constant.DITOLAK }
    val parkingActiveList: List<ParkirHarianItemUi>
        get() = allParkingList.filter { it.parkingStatus == Constant.SEDANG_PARKIR }

    val allParkingCount : Int get() = allParkingList.size
    val parkingActiveCount: Int  get() = parkingActiveList.size
    val parkingCompletedCount: Int get() =  parkingCompletedList.size
    val parkingPaidCount: Int get() =  parkingPaidList.size
    val parkingUnpaidCount: Int get() =  parkingUnpaidList.size
    val parkingRejectedCount: Int get() = parkingRejectedList.size

    // Result List Khusus Tampilan Admin (Mengikuti Chip yang Dipilih)
    val filteredAdminList: List<ParkirHarianItemUi>
        get() = when (selectedFilterChip) {
            FilterChipParkirHarian.ALL -> allParkingList
            FilterChipParkirHarian.PARKING_ACTIVE -> parkingActiveList
            FilterChipParkirHarian.PARKING_COMPLETED -> parkingCompletedList
            FilterChipParkirHarian.PAID -> parkingPaidList
            FilterChipParkirHarian.UNPAID -> parkingUnpaidList
            FilterChipParkirHarian.REJECTED -> parkingRejectedList
        }
}

enum class FilterChipParkirHarian {
    ALL, PARKING_ACTIVE, PARKING_COMPLETED, PAID, UNPAID, REJECTED
}
