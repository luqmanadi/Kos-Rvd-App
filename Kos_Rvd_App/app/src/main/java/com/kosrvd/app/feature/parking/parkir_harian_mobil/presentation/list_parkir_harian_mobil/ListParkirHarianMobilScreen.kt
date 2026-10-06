package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.list_parkir_harian_mobil

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.card.DataEmptyCard
import com.kosrvd.app.core.presentation.designsystem.component.card.ErrorCard
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.organism.card.InfoTotalAndCreateSection
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.shimmerEffect
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.ActiveParkirPenghuniCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.AdminParkirCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.HistoryParkirPenghuniCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.ParkirHarianItemUi

@Composable
fun ListParkirHarianMobilScreen(
    listParkirHarianMobilUiState: ListParkirHarianMobilUiState,
    listParkirHarianMobilActions: (ListParkirHarianMobilActions) -> Unit,
    customToastHostState: CustomToastHostState,
    colorToast: Color
) {
    val topBarTiitle = if (listParkirHarianMobilUiState.role == Role.ADMIN) {
        stringResource(R.string.title_top_bar_list_parking_admin)
    } else {
        stringResource(R.string.title_usage_parking_daily)
    }

    Scaffold(
        topBar = {
            TopBarLeftTitle(
                title = topBarTiitle,
                onBackClick = { listParkirHarianMobilActions(ListParkirHarianMobilActions.OnBackClicked) },
                actionsRow = {
                    if (listParkirHarianMobilUiState.role == Role.ADMIN) {
                        IconButton(
                            onClick = { listParkirHarianMobilActions(ListParkirHarianMobilActions.OnSettingsClicked) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (listParkirHarianMobilUiState.role == Role.ADMIN) {
                InfoTotalAndCreateSection(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                    total = listParkirHarianMobilUiState.totalPemakaiCount,
                    create = { listParkirHarianMobilActions(ListParkirHarianMobilActions.OnCheckInOrCatatManualClicked) },
                    isNeedCreateButton = true,
                    titleButton = stringResource(R.string.note_parking_manually),
                    titleTotal = stringResource(R.string.wearer)
                )
            } else if (listParkirHarianMobilUiState.role == Role.PENGHUNI) {
                ListParkirPenghuniFooter(
                    onClick = { listParkirHarianMobilActions(ListParkirHarianMobilActions.OnCheckInOrCatatManualClicked) },
                    enable = listParkirHarianMobilUiState.checkInButtonEnabled
                )
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .clipToBounds()
        ) {
            when {
                listParkirHarianMobilUiState.isLoading -> {
                    ListParkirHarianLoading()
                }

                listParkirHarianMobilUiState.loadError != null -> {
                    val scrollState = rememberScrollState()
                    ErrorCard(
                        modifier = Modifier.verticalScroll(scrollState).align(Alignment.Center),
                        message = listParkirHarianMobilUiState.loadError,
                        onRetry = { listParkirHarianMobilActions(ListParkirHarianMobilActions.TryAgain) },
                    )
                }

                listParkirHarianMobilUiState.role == Role.ADMIN -> {
                    AdminListParkirContent(
                        listParkirHarianMobilUiState = listParkirHarianMobilUiState,
                        listParkirHarianMobilActions = listParkirHarianMobilActions
                    )
                }

                listParkirHarianMobilUiState.role == Role.PENGHUNI -> {
                    PenghuniListParkirContent(
                        listParkirHarianMobilUiState = listParkirHarianMobilUiState,
                        listParkirHarianMobilActions = listParkirHarianMobilActions
                    )
                }
            }

            CustomToastHost(
                modifier = Modifier.align(Alignment.BottomCenter),
                hostState = customToastHostState,
                color = colorToast,
                enter = slideInVertically(
                    // Enters by sliding in from offset fullHeight to 0.
                    initialOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = 150, easing = LinearOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    // Exits by sliding out from offset 0 to fullHeight.
                    targetOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                )
            )
        }

    }
}

@Composable
private fun ListParkirHarianLoading() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        items(10) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(79.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmerEffect()
            )
        }
    }
}

@Composable
private fun PenghuniListParkirContent(
    listParkirHarianMobilUiState: ListParkirHarianMobilUiState,
    listParkirHarianMobilActions: (ListParkirHarianMobilActions) -> Unit,
) {
    if (listParkirHarianMobilUiState.activeParking == null && listParkirHarianMobilUiState.historyList.isEmpty()) {
        val scrollState = rememberScrollState()
        Box(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
            contentAlignment = Alignment.Center
        ) {
            DataEmptyCard(
                title = stringResource(R.string.title_no_data_parking_penghuni),
                image = painterResource(R.drawable.ic_zone_parking_empty),
            )
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            if (listParkirHarianMobilUiState.activeParking != null) {
                val id = listParkirHarianMobilUiState.activeParking.idParkirHarianMobil
                item(key = "active_parking_penghuni") {
                    ActiveParkirPenghuniCard(
                        item = listParkirHarianMobilUiState.activeParking,
                        onClick = {
                            listParkirHarianMobilActions(
                                ListParkirHarianMobilActions.OnCardClicked(
                                    id
                                )
                            )
                        },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }

            item(key = "history_parking_previously") {
                Text(
                    text = stringResource(R.string.history_parking_previously),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (listParkirHarianMobilUiState.historyList.isNotEmpty()) {
                items(
                    items = listParkirHarianMobilUiState.historyList,
                    key = { item -> item.idParkirHarianMobil }
                ) { parkirItem ->
                    HistoryParkirPenghuniCard(
                        item = parkirItem,
                        onClick = {
                            listParkirHarianMobilActions(
                                ListParkirHarianMobilActions.OnCardClicked(
                                    parkirItem.idParkirHarianMobil
                                )
                            )
                        }
                    )
                }
            } else {
                item(key = "data_empty") {
                    Box(
                        modifier = Modifier.fillParentMaxHeight(0.55f),
                        contentAlignment = Alignment.Center
                    ) {
                        DataEmptyCard(
                            title = stringResource(R.string.title_no_data_parking_penghuni),
                            image = painterResource(R.drawable.ic_zone_parking_empty),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminListParkirContent(
    listParkirHarianMobilUiState: ListParkirHarianMobilUiState,
    listParkirHarianMobilActions: (ListParkirHarianMobilActions) -> Unit,
) {
    val titleNoData = when (listParkirHarianMobilUiState.selectedFilterChip) {
        FilterChipParkirHarian.ALL -> stringResource(R.string.title_no_data_all_parking)
        FilterChipParkirHarian.PARKING_ACTIVE -> stringResource(R.string.title_no_data_parking_active)
        FilterChipParkirHarian.PARKING_COMPLETED -> stringResource(R.string.title_no_data_parking_completed)
        FilterChipParkirHarian.UNPAID -> stringResource(R.string.title_no_data_unpaid_parking)
        FilterChipParkirHarian.PAID -> stringResource(R.string.title_no_data_paid_parking)
        FilterChipParkirHarian.REJECTED -> stringResource(R.string.title_no_data_rejected_parking)
    }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item(key = "filter_chip") {
            FilterChipsRow(
                allCount = listParkirHarianMobilUiState.allParkingCount,
                activeCount = listParkirHarianMobilUiState.parkingActiveCount,
                completedCount = listParkirHarianMobilUiState.parkingCompletedCount,
                paidCount = listParkirHarianMobilUiState.parkingPaidCount,
                unpaidCount = listParkirHarianMobilUiState.parkingUnpaidCount,
                rejectedCount = listParkirHarianMobilUiState.parkingRejectedCount,
                selectedFilterChip = listParkirHarianMobilUiState.selectedFilterChip,
                onFilterChipClicked = { filter ->
                    listParkirHarianMobilActions(
                        ListParkirHarianMobilActions.OnFilterChipSelected(
                            filter
                        )
                    )
                }
            )
        }
        if (listParkirHarianMobilUiState.filteredAdminList.isNotEmpty()) {
            items(
                items = listParkirHarianMobilUiState.filteredAdminList,
                key = { item -> item.idParkirHarianMobil }
            ) { parkirItem ->
                AdminParkirCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = {
                        listParkirHarianMobilActions(
                            ListParkirHarianMobilActions.OnCardClicked(
                                parkirItem.idParkirHarianMobil
                            )
                        )
                    },
                    item = parkirItem
                )
            }
        } else {
            item(key = "data_empty") {
                Box(
                    modifier = Modifier
                        .fillParentMaxHeight(0.9f)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DataEmptyCard(
                        title = titleNoData,
                        image = painterResource(R.drawable.ic_zone_parking_empty)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    allCount: Int,
    activeCount: Int,
    completedCount: Int,
    paidCount: Int,
    unpaidCount: Int,
    rejectedCount: Int,
    selectedFilterChip: FilterChipParkirHarian,
    onFilterChipClicked: (FilterChipParkirHarian) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilterChipParkirHarian.entries.forEach { filter ->
            val label = when (filter) {
                FilterChipParkirHarian.ALL -> "Semua (${allCount})"
                FilterChipParkirHarian.PARKING_ACTIVE -> "Sedang Parkir (${activeCount})"
                FilterChipParkirHarian.PARKING_COMPLETED -> "Selesai (${completedCount})"
                FilterChipParkirHarian.PAID -> "Sudah Bayar (${paidCount})"
                FilterChipParkirHarian.UNPAID -> "Belum Bayar (${unpaidCount})"
                FilterChipParkirHarian.REJECTED -> "Ditolak (${rejectedCount})"
            }
            FilterChip(
                selected = selectedFilterChip == filter,
                onClick = { onFilterChipClicked(filter) },
                label = {
                    Text(label)
                },
                shapes = FilterChipDefaults.shapes(),
            )
        }
    }
}

@Composable
private fun ListParkirPenghuniFooter(
    onClick: () -> Unit,
    enable: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.padding(16.dp)) {
            ActionButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.check_in_parking),
                onClick = onClick,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.AddCircleOutline,
                        contentDescription = "Add Icon"
                    )
                },
                height = 50.dp,
                enabled = enable,
                shape = RoundedCornerShape(12.dp),
                disableContainerColor = if (enable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                    alpha = 0.1f
                ),
                disableContentColor = if (enable) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }

}


@Preview(showSystemUi = true)
@Composable
private fun ListParkirHarianMobilScreenPreview() {
    KosRvdAppTheme {
        val dataDummy1 = ParkirHarianItemUi(
            idParkirHarianMobil = "fpk--1-02lafnvdjv",
            idPemakai = "",
            formattedNamaDanKamar = "Agus (Kamar 1)",
            formattedNamaKendaraan = "Toyota Innova ~ AA 777 HH",
            formattedStartDate = "29 Agu, 10:00 WIB",
            formattedCompletionDate = "",
            formattedDurasi = "8 Jam",
            formattedCost = "Rp 100.000",
            parkingStatus = "Sedang Parkir",
            paymentStatus = "Belum Bayar",
            notesRejected = ""
        )
        val dataDummy2 = ParkirHarianItemUi(
            idParkirHarianMobil = "20ncpdapo303",
            idPemakai = "",
            formattedNamaDanKamar = "Agus (Kamar 1)",
            formattedNamaKendaraan = "Toyota Innova ~ AA 777 HH",
            formattedStartDate = "29 Agu, 10:00 WIB",
            formattedCompletionDate = "",
            formattedDurasi = "8 Jam",
            formattedCost = "Rp 100.000",
            parkingStatus = "Selesai Parkir",
            paymentStatus = "Belum Bayar",
            notesRejected = ""
        )
        val dataDummy3 = ParkirHarianItemUi(
            idParkirHarianMobil = "efwefk0290293",
            idPemakai = "",
            formattedNamaDanKamar = "Agus (Kamar 1)",
            formattedNamaKendaraan = "Toyota Innova ~ AA 777 HH",
            formattedStartDate = "29 Agu, 10:00 WIB",
            formattedCompletionDate = "30 Agu, 10:00 WIB",
            formattedDurasi = "8 Jam",
            formattedCost = "Rp 100.000",
            parkingStatus = "Selesai Parkir",
            paymentStatus = "Sudah Bayar",
            notesRejected = ""
        )
        val dataDummy4 = ParkirHarianItemUi(
            idParkirHarianMobil = "03910kefiefj--1",
            idPemakai = "",
            formattedNamaDanKamar = "Agus (Kamar 1)",
            formattedNamaKendaraan = "Toyota Innova ~ AA 777 HH",
            formattedStartDate = "29 Agu, 10:00 WIB",
            formattedCompletionDate = "30 Agus, 10:00 WIB",
            formattedDurasi = "8 Jam",
            formattedCost = "Rp 100.000",
            parkingStatus = "Ditolak",
            paymentStatus = "Tidak Berlaku",
            notesRejected = "Kuota Zona Parkir Penuh"
        )
        val listDataDummy = listOf(
            dataDummy1,
            dataDummy2,
            dataDummy3,
            dataDummy4
        )
        val uiState = ListParkirHarianMobilUiState(
            isLoading = false,
            historyList = emptyList(),
            activeParking = null,
            allParkingList = listDataDummy,
            role = Role.ADMIN,
            selectedFilterChip = FilterChipParkirHarian.ALL,
            loadError = "gijeigj"
        )
        ListParkirHarianMobilScreen(
            listParkirHarianMobilUiState = uiState,
            listParkirHarianMobilActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Red
        )
    }
}