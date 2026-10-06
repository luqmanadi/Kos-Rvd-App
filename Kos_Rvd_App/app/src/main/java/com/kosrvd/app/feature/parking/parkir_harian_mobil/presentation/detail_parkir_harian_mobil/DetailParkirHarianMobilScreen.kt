package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.detail_parkir_harian_mobil

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionOutlinePrimaryButton
import com.kosrvd.app.core.presentation.designsystem.component.card.ErrorCard
import com.kosrvd.app.core.presentation.designsystem.component.dialog.GeneralDialogConfirmationDanger
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.shimmerEffect
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DataKendaraanParkirCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DataPenghuniCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DialogKonfirmasiKeluarkanMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DialogKonfirmasiSudahBayar
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.InstructionCashPaymentParkingCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.PostParkingInstructionCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.SessionInfoParkingCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.StatusBadgeRow
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.DetailParkirHarianMobilUi

@Composable
fun DetailParkirHarianMobilScreen(
    detailParkirHarianMobilUiState: DetailParkirHarianMobilUiState,
    detailParkirHarianMobilActions: (DetailParkirHarianMobilActions) -> Unit,
    customToastHostState: CustomToastHostState,
    colorToast: Color
) {
    val data = detailParkirHarianMobilUiState.dataDetailParkirHarianMobil
    val isDataReady = !detailParkirHarianMobilUiState.isLoading &&
            detailParkirHarianMobilUiState.loadError == null && data != null

    Scaffold(
        topBar = {
            TopBarLeftTitle(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.detail_daily_parking),
                onBackClick = { detailParkirHarianMobilActions(DetailParkirHarianMobilActions.NavigateBack) },
                actionsRow = {
                    if (detailParkirHarianMobilUiState.role == Role.ADMIN && data != null && data.parkingStatus == Constant.SELESAI_PARKIR && data.paymentStatus == Constant.SUDAH_BAYAR){
                        IconButton(
                            onClick = { detailParkirHarianMobilActions(DetailParkirHarianMobilActions.ShowHapusDialog) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.delete)
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (isDataReady) {
                DetailParkirBottomBar(
                    role = detailParkirHarianMobilUiState.role,
                    parkingStatus = data.parkingStatus,
                    paymentStatus = data.paymentStatus,
                    onKeluarkanClick = { detailParkirHarianMobilActions(DetailParkirHarianMobilActions.ShowKeluarkanMobilDialog) },
                    onKonfirmasiClick = { detailParkirHarianMobilActions(DetailParkirHarianMobilActions.ShowKonfirmasiSudahBayarDialog) },
                    onContactAdminClick = { detailParkirHarianMobilActions(DetailParkirHarianMobilActions.NavigateToWhatsAppAdmin) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ){
            when{
                // 1. State Loading
                detailParkirHarianMobilUiState.isLoading -> {
                    LoadingDetailParkirHarianMobil()
                }
                // 2. State Error
                detailParkirHarianMobilUiState.loadError != null -> {
                    val scrollState = rememberScrollState()
                    ErrorCard(
                        modifier = Modifier.verticalScroll(scrollState).align(Alignment.Center),
                        message = detailParkirHarianMobilUiState.loadError,
                        onRetry = { detailParkirHarianMobilActions(DetailParkirHarianMobilActions.TryAgain) }
                    )
                }
                // 3. State Success (Data Ready)
                isDataReady -> {
                    DetailParkirHarianMobilContent(
                        uiData = data,
                        role = detailParkirHarianMobilUiState.role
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
    }

    // Dialog Konfirmasi
    if (detailParkirHarianMobilUiState.isHapusDialogVisible){
        GeneralDialogConfirmationDanger(
            onConfirm = {
                detailParkirHarianMobilActions(DetailParkirHarianMobilActions.DeleteParkirHarianMobil)
            },
            onDismiss = {
                detailParkirHarianMobilActions(DetailParkirHarianMobilActions.DismissHapusDialog)
            },
            title = stringResource(R.string.title_dialog_confirmation_delete_usage_parking_daily),
            description = stringResource(R.string.description_dialog_confirmation_delete_usage_parking_daily),
            isLoadingButton = detailParkirHarianMobilUiState.isButtonHapusLoading,
            buttonCancelEnabled = !detailParkirHarianMobilUiState.isButtonHapusLoading
        )
    }

    if (detailParkirHarianMobilUiState.isKonfirmasiKeluarkanMobilDialogVisible && data != null) {
        DialogKonfirmasiKeluarkanMobil(
            formattedCost = data.formattedCost,
            namaPemakai = data.namaPemakai,
            formattedKamarPemakai = data.formattedKamarPemakai,
            numberPlate = data.numberPlate,
            carBrand = data.carBrand,
            carName = data.carName,
            onConfirm = {
                detailParkirHarianMobilActions(DetailParkirHarianMobilActions.KeluarkanMobil)
            },
            onDismiss = {
                detailParkirHarianMobilActions(DetailParkirHarianMobilActions.DismissKeluarkanMobilDialog)
            },
            isLoadingButton = detailParkirHarianMobilUiState.isButtonKeluarkanMobilLoading,
            buttonCancelEnabled = !detailParkirHarianMobilUiState.isButtonKeluarkanMobilLoading,
            parkingStatus = data.parkingStatus
        )
    }

    if (detailParkirHarianMobilUiState.isKonfirmasiSudahBayarDialogVisible && data != null) {
        DialogKonfirmasiSudahBayar(
            formattedCost = data.formattedCost,
            namaPemakai = data.namaPemakai,
            formattedKamarPemakai = data.formattedKamarPemakai,
            numberPlate = data.numberPlate,
            carBrand = data.carBrand,
            carName = data.carName,
            onConfirm = {
                detailParkirHarianMobilActions(DetailParkirHarianMobilActions.KonfirmasiSudahBayar)
            },
            onDismiss = {
                detailParkirHarianMobilActions(DetailParkirHarianMobilActions.DismissKonfirmasiSudahBayarDialog)
            },
            isLoadingButton = detailParkirHarianMobilUiState.isButtonKonfirmasiSudahBayarLoading,
            buttonCancelEnabled = !detailParkirHarianMobilUiState.isButtonKonfirmasiSudahBayarLoading,
            parkingStatus = data.parkingStatus
        )
    }
}

@Composable
private fun LoadingDetailParkirHarianMobil() {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier
                    .size(130.dp, 32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .size(130.dp, 32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .shimmerEffect()
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )
    }
}

@Composable
private fun DetailParkirHarianMobilContent(
    uiData: DetailParkirHarianMobilUi,
    role: Role,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Dual Status Badges
        StatusBadgeRow(
            parkingStatus = uiData.parkingStatus,
            paymentStatus = uiData.paymentStatus
        )

        // 2. Main Info Card (Waktu, Durasi, Total/Estimasi Biaya)
        SessionInfoParkingCard(
            startDate = uiData.formattedStartDate,
            completionDate = uiData.formattedCompletionDate,
            duration = uiData.formattedDuration,
            cost = uiData.formattedCost,
            parkingStatus = uiData.parkingStatus,
            paymentStatus = uiData.paymentStatus,
            notesRejected = uiData.notesRejected
        )

        // 3. Data Penghuni Card
        DataPenghuniCard(
            namaPemakai = uiData.namaPemakai,
            kamarPemakai = uiData.formattedKamarPemakai
        )

        // 4. Notice Card Khusus Penghuni
        if (role == Role.PENGHUNI && uiData.parkingStatus == Constant.SELESAI_PARKIR && uiData.paymentStatus == Constant.BELUM_BAYAR) {
            InstructionCashPaymentParkingCard(totalCost = uiData.formattedCost)
        }

        // 5. Data Kendaraan Card
        DataKendaraanParkirCard(
            numberPlate = uiData.numberPlate,
            carBrand = uiData.carBrand,
            carName = uiData.carName,
            notes = uiData.notes
        )

        // 6. Notice Card Khusus Penghuni
        if (role == Role.PENGHUNI && uiData.parkingStatus == Constant.SEDANG_PARKIR) {
            PostParkingInstructionCard()
        }
    }
}

@Composable
private fun DetailParkirBottomBar(
    role: Role,
    parkingStatus: String,
    paymentStatus: String,
    onKeluarkanClick: () -> Unit,
    onKonfirmasiClick: () -> Unit,
    onContactAdminClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showAdminButtons = role == Role.ADMIN && (parkingStatus == Constant.SEDANG_PARKIR || (parkingStatus == Constant.SELESAI_PARKIR && paymentStatus == Constant.BELUM_BAYAR))
    val showPenghuniButton = role == Role.PENGHUNI && (parkingStatus == Constant.SEDANG_PARKIR || paymentStatus == Constant.BELUM_BAYAR)

    if (!showAdminButtons && !showPenghuniButton) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (role == Role.ADMIN) {
                if (parkingStatus == Constant.SEDANG_PARKIR) {
                    ActionOutlinePrimaryButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onKeluarkanClick,
                        text = stringResource(R.string.get_the_car_out),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        height = 50.dp,
                        strokeWidth = 1.dp
                    )
                }
                // Jika sudah masuk blok ini sebagai Admin, berarti salah satu kondisi showAdminButtons terpenuhi
                ActionButton(
                    text = stringResource(R.string.confirm_paid_the_parking),
                    onClick = onKonfirmasiClick,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (role == Role.PENGHUNI) {
                ActionButton(
                    text = stringResource(R.string.calling_admin_kos_via_whatsapp),
                    onClick = onContactAdminClick,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Message,
                            contentDescription = null
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private val previewData = DetailParkirHarianMobilUi(
    idParkirHarianMobil = "1",
    idZonaParkir = "1",
    idPemakai = "1",
    namaPemakai = "Budi Santoso",
    formattedKamarPemakai = "Kamar A-01",
    numberPlate = "B 1234 ABC",
    carBrand = "Toyota",
    carName = "Avanza",
    notes = "Parkir di depan gerbang",
    notesRejected = "",
    formattedStartDate = "12 Okt 2023, 08:00",
    formattedCompletionDate = null,
    formattedDuration = "2 Jam 30 Menit",
    parkingStatus = Constant.SEDANG_PARKIR,
    paymentStatus = Constant.BELUM_BAYAR,
    formattedCost = "Rp10.000"
)

@Preview(showBackground = true, name = "Admin - Sedang Parkir", showSystemUi = true)
@Composable
private fun DetailParkirAdminSedangParkirPreview() {
    KosRvdAppTheme {
        DetailParkirHarianMobilScreen(
            detailParkirHarianMobilUiState = DetailParkirHarianMobilUiState(
                isLoading = false,
                role = Role.ADMIN,
                dataDetailParkirHarianMobil = previewData,
            ),
            detailParkirHarianMobilActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Green
        )
    }
}

@Preview(showBackground = true, name = "Admin - Selesai & Belum Bayar", showSystemUi = true)
@Composable
private fun DetailParkirAdminSelesaiBelumBayarPreview() {
    KosRvdAppTheme {
        DetailParkirHarianMobilScreen(
            detailParkirHarianMobilUiState = DetailParkirHarianMobilUiState(
                isLoading = false,
                role = Role.ADMIN,
                dataDetailParkirHarianMobil = previewData.copy(
                    parkingStatus = Constant.SELESAI_PARKIR,
                    formattedCompletionDate = "12 Okt 2023, 10:30"
                )
            ),
            detailParkirHarianMobilActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Green
        )
    }
}

@Preview(showBackground = true, name = "Penghuni - Sedang Parkir")
@Composable
private fun DetailParkirPenghuniSedangParkirPreview() {
    KosRvdAppTheme {
        DetailParkirHarianMobilScreen(
            detailParkirHarianMobilUiState = DetailParkirHarianMobilUiState(
                isLoading = false,
                role = Role.PENGHUNI,
                dataDetailParkirHarianMobil = previewData
            ),
            detailParkirHarianMobilActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Green
        )
    }
}

@Preview(showBackground = true, name = "Penghuni - Selesai & Belum Bayar")
@Composable
private fun DetailParkirPenghuniSelesaiBelumBayarPreview() {
    KosRvdAppTheme {
        DetailParkirHarianMobilScreen(
            detailParkirHarianMobilUiState = DetailParkirHarianMobilUiState(
                isLoading = false,
                role = Role.PENGHUNI,
                dataDetailParkirHarianMobil = previewData.copy(
                    parkingStatus = Constant.SELESAI_PARKIR,
                    formattedCompletionDate = "12 Okt 2023, 10:30"
                )
            ),
            detailParkirHarianMobilActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Green
        )
    }
}

@Preview(showBackground = true, name = "Loading State")
@Composable
private fun DetailParkirLoadingPreview() {
    KosRvdAppTheme {
        DetailParkirHarianMobilScreen(
            detailParkirHarianMobilUiState = DetailParkirHarianMobilUiState(
                isLoading = true
            ),
            detailParkirHarianMobilActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Green
        )
    }
}

@Preview(showBackground = true, name = "Error State")
@Composable
private fun DetailParkirErrorPreview() {
    KosRvdAppTheme {
        DetailParkirHarianMobilScreen(
            detailParkirHarianMobilUiState = DetailParkirHarianMobilUiState(
                isLoading = false,
                loadError = "Gagal memuat data detail parkir"
            ),
            detailParkirHarianMobilActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = Color.Red
        )
    }
}