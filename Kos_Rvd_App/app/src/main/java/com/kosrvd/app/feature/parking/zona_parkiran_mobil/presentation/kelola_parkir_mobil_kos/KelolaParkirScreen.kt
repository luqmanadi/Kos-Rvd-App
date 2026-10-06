package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.kelola_parkir_mobil_kos

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.card.ErrorCard
import com.kosrvd.app.core.presentation.designsystem.component.dialog.GeneralDialogConfirmation
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.shimmerEffect
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.component.EditTarifParkirBottomSheet
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.component.RincianTarifKapasitasParkirCard
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.component.SlotDipakaiOlehTamuCard
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.component.StatusParkingKosCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaParkirScreen(
    monthlyFeeState: TextFieldState,
    dailyCostsState: TextFieldState,
    kelolaParkirUiState: KelolaParkirUiState,
    kelolaParkirActions: (KelolaParkirActions) -> Unit,
    customToastHostState: CustomToastHostState,
    colorToast: Color
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopBarLeftTitle(
                title = stringResource(R.string.manage_car_parking),
                onBackClick = {
                    kelolaParkirActions(KelolaParkirActions.NavigateBack)
                },
                scrollBehavior = scrollBehavior,
                actionsRow = {
                    IconButton(
                        onClick = {
                            kelolaParkirActions(KelolaParkirActions.NavigateToPreviewZonaParkiranMobil(context.packageName))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Gambar Zona Parkir"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ){
            when {
                kelolaParkirUiState.isLoading -> LoadManageParkingCar()
                kelolaParkirUiState.loadError != null -> {
                    val scrollState = rememberScrollState()
                    ErrorCard(
                        modifier = Modifier.verticalScroll(scrollState).align(Alignment.Center),
                        message = kelolaParkirUiState.loadError,
                        onRetry = { kelolaParkirActions(KelolaParkirActions.TryAgain) }
                    )
                }
                kelolaParkirUiState.zonaParkiran != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Card Status Parkir
                        StatusParkingKosCard(zonaParkiran = kelolaParkirUiState.zonaParkiran)
                        // 2. Card Slot Tamu
                        SlotDipakaiOlehTamuCard(
                            tempSlotTamu = kelolaParkirUiState.tempSlotTamu,
                            onIncreaseSlotTamu = { kelolaParkirActions(KelolaParkirActions.IncreaseSlotDipakaiOlehTamuHomestay) },
                            onDecreaseSlotTamu = { kelolaParkirActions(KelolaParkirActions.DecreaseSlotDipakaiOlehTamuHomestay) },
                            saveChangesSlotTamu = { kelolaParkirActions(KelolaParkirActions.ShowDialogSaveSlotDipakaiOlehTamuHomestay) },
                            isIncreaseButtonEnabled = kelolaParkirUiState.increaseSlotDipakaiOlehTamuHomestayEnabled,
                            isDecreaseButtonEnabled = kelolaParkirUiState.decreaseSlotDipakaiOlehTamuHomestayEnabled,
                            isSaveButtonEnabled = kelolaParkirUiState.isSaveSlotDipakaiOlehTamuHomestayEnabled,
                        )
                        // 3. Card Tarif dan Kapasitas Parkir Mobil
                        RincianTarifKapasitasParkirCard(
                            capacity = kelolaParkirUiState.zonaParkiran.capacity,
                            monthlyFee = kelolaParkirUiState.zonaParkiran.monthlyFee,
                            dailyCosts = kelolaParkirUiState.zonaParkiran.dailyCosts,
                            onEditClick = {kelolaParkirActions(KelolaParkirActions.ShowBottomSheetSaveTarif)}
                        )
                    }
                }
            }

            CustomToastHost(
                modifier = Modifier.align(Alignment.TopCenter),
                hostState = customToastHostState,
                color = colorToast,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 150, easing = LinearOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                )
            )
        }
    }

    if (kelolaParkirUiState.isBottomSheetOpen){
        EditTarifParkirBottomSheet(
            onDismiss = { kelolaParkirActions(KelolaParkirActions.DismissBottomSheetSaveTarif) },
            onConfirm = { kelolaParkirActions(KelolaParkirActions.SaveEditTarifParkirMobil) },
            isChangeSaveButtonEnabled = kelolaParkirUiState.isSaveTarifEnabled,
            isChangeSaveLoadingButton = kelolaParkirUiState.buttonSaveEditTarifLoading,
            monthlyFeeState = monthlyFeeState,
            dailyCostsState = dailyCostsState,
            isMonthlyFeeError = kelolaParkirUiState.isBiayaBulananError,
            isDailyCostsError = kelolaParkirUiState.isBiayaHarianError,
            monthlyFeeError = kelolaParkirUiState.biayaBulananError.asString(),
            dailyCostsError = kelolaParkirUiState.biayaHarianError.asString(),
            monthlyFeeShakeTrigger = kelolaParkirUiState.shakeTriggerBiayaBulananError,
            dailyCostsShakeTrigger = kelolaParkirUiState.shakeTriggerBiayaHarianError
        )
    }

    if (kelolaParkirUiState.isDialogSaveSlotDipakaiOlehTamuHomestayOpen) {
        GeneralDialogConfirmation(
            onConfirm = {
                kelolaParkirActions(KelolaParkirActions.SaveEditSlotDipakaiOlehTamuHomestay)
            },
            onDismiss = {
                kelolaParkirActions(KelolaParkirActions.DismissDialogSaveSlotDipakaiOlehTamuHomestay)
            },
            title = stringResource(R.string.change_save_with_quotation_mark),
            description = stringResource(R.string.description_dialog_confirm_change_slot_foreign),
            isLoadingButton = kelolaParkirUiState.buttonSaveEditSlotDipakaiOlehTamuHomestayLoading,
            buttonCancelEnabled = !kelolaParkirUiState.buttonSaveEditSlotDipakaiOlehTamuHomestayLoading
        )
    }
}

@Composable
private fun LoadManageParkingCar() {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        items(3){
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmerEffect()
            )
        }
    }
}

@Preview
@Composable
private fun KelolaParkirScreenPreview() {
    KosRvdAppTheme {
        KelolaParkirScreen(
            monthlyFeeState = TextFieldState(),
            dailyCostsState = TextFieldState(),
            kelolaParkirUiState = KelolaParkirUiState(
                zonaParkiran = ZonaParkiran(
                    idZonaParkir = "1",
                    monthlyFee = 100000,
                    dailyCosts = 10000,
                    capacity = 4,
                    slotDipakaiParkirBulanan = 3,
                    slotDipakaiParkirHarian = 0,
                    slotDipakaiOlehTamuHomestay = 0
                ),
                isLoading = false,
                isDialogSaveSlotDipakaiOlehTamuHomestayOpen = false,
                buttonSaveEditSlotDipakaiOlehTamuHomestayLoading = false,
                isBottomSheetOpen = false,
                tempSlotTamu = 0
            ),
            kelolaParkirActions = {},
            customToastHostState = CustomToastHostState(),
            colorToast = MaterialTheme.colorScheme.primary
        )
    }
}