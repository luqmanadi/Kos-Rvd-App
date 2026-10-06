package com.kosrvd.app.feature.rental.presentation.detail_penyewaan

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AirlineSeatFlat
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.util.fastJoinToString
import com.google.firebase.Timestamp
import com.kosrvd.app.R
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.models.AlatElektronik
import com.kosrvd.app.core.domain.models.Harga
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionDangerButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionOutlineButton
import com.kosrvd.app.core.presentation.designsystem.component.card.ErrorCard
import com.kosrvd.app.core.presentation.designsystem.component.date_picker.DatePickerModal
import com.kosrvd.app.core.presentation.designsystem.component.dialog.GeneralDialogConfirmationDanger
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.organism.card.InfoSectionCard
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.CardAction
import com.kosrvd.app.core.presentation.utils.ZonaParkirFormatter
import com.kosrvd.app.core.presentation.utils.shimmerEffect
import com.kosrvd.app.core.presentation.utils.toDayMonthAndYear
import com.kosrvd.app.core.presentation.utils.toRupiahFormat
import com.kosrvd.app.feature.rental.domain.model.InfoKamarSewa
import com.kosrvd.app.feature.rental.domain.model.InfoPenghuni
import com.kosrvd.app.feature.rental.presentation.models.PenyewaUi

@Composable
fun DetailPenyewaanScreen(
    detailPenyewaanUiState: DetailPenyewaanUiState,
    detailPenyewaActions: (DetailPenyewaActions) -> Unit,
    customToastHostState: CustomToastHostState,
    colorToast: Color
) {
    Scaffold(
        topBar = {
            TopBarLeftTitle(
                title = stringResource(R.string.detail_rent),
                onBackClick = { detailPenyewaActions(DetailPenyewaActions.NavigateBack) },
                actionsRow = {
                    if (detailPenyewaanUiState.penyewaUi?.rentalStatus == Constant.NON_ACTIVE){
                        IconButton(
                            onClick = {
                                detailPenyewaActions(DetailPenyewaActions.ShowDialogDeleteRental)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.delete)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                detailPenyewaanUiState.isLoading -> {
                    LoadingDetailPenyewa()
                }

                detailPenyewaanUiState.loadError != null -> {
                    val scrollState = rememberScrollState()
                    ErrorCard(
                        modifier = Modifier.verticalScroll(scrollState).align(Alignment.Center),
                        message = detailPenyewaanUiState.loadError,
                        onRetry = { detailPenyewaActions(DetailPenyewaActions.TryAgain) }
                    )
                }

                detailPenyewaanUiState.penyewaUi != null -> {
                    DetailPenyewaMainContent(
                        penyewaUi = detailPenyewaanUiState.penyewaUi,
                        detailPenyewaActions = detailPenyewaActions
                    )
                }
            }

            CustomToastHost(
                modifier = Modifier.align(Alignment.TopCenter),
                hostState = customToastHostState,
                color = colorToast,
                enter = slideInVertically(
                    // Enters by sliding in from offset -fullHeight to 0.
                    initialOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 150, easing = LinearOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    // Exits by sliding out from offset 0 to -fullHeight.
                    targetOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                )
            )
        }

        if (detailPenyewaanUiState.showDialogEndRental) {
            DatePickerModal(
                title = {
                    Column(
                        modifier = Modifier.padding(top = 20.dp, bottom = 10.dp).padding(horizontal = 20.dp),
                    ) {
                        Text(
                            "Konfirmasi Akhiri Sewa",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Silakan Pilih Tanggal akhiri sewa!",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                },
                headline = "Tanggal Dipilih",
                initialSelectedDateMillis = null,
                onDismiss = {
                    detailPenyewaActions(DetailPenyewaActions.DismissDialogEndRental)
                },
                confirmButton = { enabled , dateSelected ->
                    ActionButton(
                        text = stringResource(R.string.save),
                        onClick = {
                            detailPenyewaActions(DetailPenyewaActions.EndRental(dateSelected))
                        },
                        enabled = enabled,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 10.dp, bottom = 10.dp)
                            .width(120.dp)
                            .height(50.dp),
                        isLoading = detailPenyewaanUiState.isButtonLoadingEndRental,
                        disableContentColor = MaterialTheme.colorScheme.onSurface,
                        disableContainerColor = MaterialTheme.colorScheme.surfaceDim
                    )
                },
                dismissButton = {
                    ActionOutlineButton(
                        text = stringResource(R.string.cancel),
                        onClick = it,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(120.dp, 50.dp),
                        enabled = !detailPenyewaanUiState.isButtonLoadingEndRental
                    )
                },
            )
        }

        if (detailPenyewaanUiState.showDialogDeleteRental){
            GeneralDialogConfirmationDanger(
                onConfirm = {
                    detailPenyewaActions(DetailPenyewaActions.DeleteRental)
                },
                onDismiss = {
                    detailPenyewaActions(DetailPenyewaActions.DismissDialogDeleteRental)
                },
                title = stringResource(R.string.dialog_confirmation_delete_rental),
                description = stringResource(R.string.description_dialog_confirmation_delete_rental),
                isLoadingButton = detailPenyewaanUiState.isButtonLoadingDeleteRental,
                buttonCancelEnabled = !detailPenyewaanUiState.isButtonLoadingDeleteRental
            )
        }
    }
}

@Composable
private fun LoadingDetailPenyewa() {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 25.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(7) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(73.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmerEffect()
            )
        }
    }
}

@Composable
private fun DetailPenyewaMainContent(
    penyewaUi: PenyewaUi,
    detailPenyewaActions: (DetailPenyewaActions) -> Unit
) {
    val sumTentant = penyewaUi.listResident.size
    val iconPeople = if (sumTentant > 1) Icons.Filled.Group else Icons.Filled.Person
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 25.dp),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(key = "Info Penghuni Kamar Card") {
            InfoSectionCard(
                icon = iconPeople,
                title = stringResource(R.string.resident_room),
                action = CardAction.None,
                content = {
                    Text(
                        text = penyewaUi.listResident.map { it.name }
                            .fastJoinToString(separator = " & "),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
        item(key = "Info Nomor Kamar Card") {
            InfoSectionCard(
                icon = Icons.Filled.AirlineSeatFlat,
                title = stringResource(R.string.room_number_completed),
                action = CardAction.None,
                content = {
                    val cost = if (sumTentant > 1 &&
                        penyewaUi.infoKamar.currentRoomRentalCost.twoPersons != null
                    ) {
                        penyewaUi.infoKamar.currentRoomRentalCost.twoPersons
                    } else {
                        penyewaUi.infoKamar.currentRoomRentalCost.onePerson
                    }
                    Text(
                        text = "kamar No ${penyewaUi.infoKamar.numberRoom} - ${cost.toRupiahFormat()} ($sumTentant Orang)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
        item(key = "Info Pemakaian Alat Elektronik Card") {
            val usageElectronic = penyewaUi.pemakaianAlatElektronikBulanan
            val action = if (penyewaUi.rentalStatus == Constant.ACTIVE) {
                CardAction.NavigationIconFooter {
                    detailPenyewaActions(DetailPenyewaActions.NavigateToEditPemakaianElektronik)
                }
            } else {
                CardAction.None
            }
            InfoSectionCard(
                icon = Icons.Filled.ElectricalServices,
                title = stringResource(R.string.monthly_electronic_device_use),
                action = action,
                content = {
                    if (usageElectronic.isNotEmpty()) {
                        usageElectronic.fastForEachIndexed { index, electronic ->
                            val isGratis = electronic.cost == 0L
                            val textFront =
                                if (isGratis) "${electronic.toolName} Gratis" else electronic.toolName
                            Text(
                                text = "${index + 1}. $textFront - ${electronic.cost.toRupiahFormat()}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.not_usage_tools),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                footer = if (penyewaUi.rentalStatus == Constant.ACTIVE) {
                    {
                        val footerText = if (usageElectronic.isEmpty()) stringResource(R.string.add_usage) else stringResource(R.string.edit_usage)
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = footerText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Detail",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }
        item(key = "Info Pemakaian Parkir Mobil Bulanan Card") {
            val usageParking = penyewaUi.pemakaianParkirMobilBulanan
            val contentText = if (usageParking != null) {
                buildString {
                    append(usageParking.carBrand)
                    append(" ")
                    append(usageParking.carName)
                    append(" ")
                    append("(${usageParking.numberPlate})")
                    append(" - ")
                    append("Zona Parkir Kos")
                    append(" - ")
                    append("${usageParking.zonaParkir.monthlyFee.toRupiahFormat()}/bulan")
                }
            } else {
                stringResource(R.string.no_parking_usage)
            }
            val action = if (penyewaUi.rentalStatus == Constant.ACTIVE) {
                CardAction.NavigationIconFooter {
                    detailPenyewaActions(DetailPenyewaActions.NavigateToEditPemakaianParkirMobil)
                }
            } else {
                CardAction.None
            }
            InfoSectionCard(
                icon = Icons.Filled.Garage,
                title = stringResource(R.string.monthly_parking_car_use),
                action = action,
                content = {
                    Text(
                        text = contentText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                footer = if (penyewaUi.rentalStatus == Constant.ACTIVE) {
                    {
                        val footerText = if (usageParking == null) stringResource(R.string.add_usage) else stringResource(R.string.edit_usage)
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = footerText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Detail",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }
        item(key = "Kapasitas Kamar Card") {
            InfoSectionCard(
                icon = iconPeople,
                title = stringResource(R.string.capacity_room),
                action = CardAction.None,
                content = {
                    val capacityRoom =
                        if (penyewaUi.infoKamar.currentRoomRentalCost.twoPersons != null) 2 else 1
                    Text(
                        text = "$capacityRoom Orang",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
        item(key = "Total Tagihan Card") {
            InfoSectionCard(
                icon = Icons.Filled.Paid,
                title = stringResource(R.string.total_bill),
                action = CardAction.None,
                content = {
                    Text(
                        text = "${penyewaUi.totalMonthlyBill}/bulan",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
        item(key = "Status Penyewa Card") {
            InfoSectionCard(
                icon = Icons.Filled.Circle,
                title = stringResource(R.string.status),
                action = CardAction.None,
                isRedBackgroundIcon = penyewaUi.rentalStatus == Constant.NON_ACTIVE,
                content = {
                    Text(
                        text = penyewaUi.rentalStatus,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
        item(key = "Tanggal Mulai Sewa Card") {
            InfoSectionCard(
                icon = Icons.Filled.CalendarMonth,
                title = stringResource(R.string.start_rental_date),
                action = CardAction.None,
                content = {
                    Text(
                        text = penyewaUi.rentalStartDate.toDayMonthAndYear(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
        item(key = "Tanggal Selesai Sewa Card") {
            InfoSectionCard(
                icon = Icons.Filled.EventAvailable,
                title = stringResource(R.string.end_rental_date),
                action = CardAction.None,
                content = {
                    val tanggalAkhir = if (penyewaUi.rentalCompletionDate != null) {
                        penyewaUi.rentalCompletionDate.toDayMonthAndYear()
                    } else {
                        "-"
                    }
                    Text(
                        text = tanggalAkhir,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
        if (penyewaUi.rentalStatus == Constant.ACTIVE) {
            item(key = "Button Akhiri Sewa") {
                ActionDangerButton(
                    modifier = Modifier.fillMaxWidth(),
                    height = 43.dp,
                    onClick = { detailPenyewaActions(DetailPenyewaActions.ShowDialogEndRental) },
                    text = stringResource(R.string.end_the_lease),
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailPenyewaanScreenPreview() {
    KosRvdAppTheme {
        val listResident = listOf(
            InfoPenghuni("efefef", "Aji"),
        )

        // Mock UiState diset ke halaman konfirmasi (Step 5)
        val mockUiState = DetailPenyewaanUiState(
            idPenyewa = "ffefefe",
            isLoading = false,
            penyewaUi = PenyewaUi(
                idPenyewa = "efefefef",
                listResident = listResident,
                infoKamar = InfoKamarSewa(
                    idKamar = "eefefe",
                    currentRoomRentalCost = Harga(5000000L, null),
                    numberRoom = "1"
                ),
                pemakaianAlatElektronikBulanan = emptyList(),
                pemakaianParkirMobilBulanan = null,
                rentalStartDate = Timestamp.now(),
                rentalCompletionDate = null,
                rentalStatus = "Aktif",
                totalMonthlyBill = "Rp400.0000"
            ),
            loadError = null,
            showDialogEndRental = false,
            isButtonLoadingEndRental = false,
            showDialogDeleteRental = false,
            isButtonLoadingDeleteRental = false
        )

        DetailPenyewaanScreen(
            detailPenyewaanUiState = mockUiState,
            detailPenyewaActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Red
        )
    }
}
