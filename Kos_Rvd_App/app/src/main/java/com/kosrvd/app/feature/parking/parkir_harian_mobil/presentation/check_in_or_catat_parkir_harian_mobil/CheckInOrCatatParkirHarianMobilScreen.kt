package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.tambah_parkir_harian_mobil

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.card.ErrorCard
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.component.textfield.GeneralTextField
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.shimmerEffect
import com.kosrvd.app.core.presentation.utils.toNumberRoomFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ActivePicker
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.TypeDateTime
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.CustomDatePickerModal
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.CustomTimePickerModal
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DataPenghuniCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.ParkingSlotQuotaCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.list_parkir_harian_mobil.ListParkirHarianMobilActions
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran

@Composable
fun CheckInOrCatatParkirHarianMobilScreen(
    checkInOrCatatParkirUiState: CheckInOrCatatParkirHarianMobilUiState,
    checkInOrCatatParkirActions: (CheckInOrCatatParkirHarianMobilActions) -> Unit,
    customToastHostState: CustomToastHostState,
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val titleTopBar = if (checkInOrCatatParkirUiState.role == Role.ADMIN) {
        R.string.note_parking_manually
    } else {
        R.string.check_in_parking
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopBarLeftTitle(
                title = stringResource(titleTopBar),
                onBackClick = {
                    keyboardController?.hide()
                    checkInOrCatatParkirActions(CheckInOrCatatParkirHarianMobilActions.NavigateBack)
                }
            )
        },
        bottomBar = {
            if (!checkInOrCatatParkirUiState.isLoadingPage) {
                DetailParkirBottomBar(
                    role = checkInOrCatatParkirUiState.role,
                    onSubmitParking = {
                        keyboardController?.hide()
                        checkInOrCatatParkirActions(CheckInOrCatatParkirHarianMobilActions.SubmitParking)
                    },
                    isButtonSubmitLoading = checkInOrCatatParkirUiState.isButtonSubmitLoading,
                    isButtonSubmitEnabled = checkInOrCatatParkirUiState.isButtonSubmitEnabled
                )
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .clipToBounds()
        ) {

            when {
                checkInOrCatatParkirUiState.isLoadingPage -> {
                    ContentLoading(scrollState = scrollState)
                }

                checkInOrCatatParkirUiState.role == Role.ADMIN -> {

                }

                checkInOrCatatParkirUiState.role == Role.PENGHUNI -> {

                }

                checkInOrCatatParkirUiState.loadError != null -> {
                    ErrorCard(
                        modifier = Modifier
                            .verticalScroll(scrollState)
                            .align(Alignment.Center),
                        message = checkInOrCatatParkirUiState.loadError,
                        onRetry = { checkInOrCatatParkirActions(CheckInOrCatatParkirHarianMobilActions.TryAgainPrimary) },
                    )
                }

            }
            CustomToastHost(
                modifier = Modifier.align(Alignment.TopCenter),
                hostState = customToastHostState,
                color = MaterialTheme.colorScheme.error,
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

    when (checkInOrCatatParkirUiState.activePicker) {
        ActivePicker.START_DATE -> {
            CustomDatePickerModal(
                typeDateTime = TypeDateTime.WAKTU_MULAI,
                initialSelectedDateMillis = checkInOrCatatParkirUiState.selectedStartDate,
                onDismiss = { checkInOrCatatParkirActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onDateSelected = { dateMillis ->
                    checkInOrCatatParkirActions(
                        CheckInOrCatatParkirHarianMobilActions.UpdateSelectedDate(
                            selectedDate = dateMillis,
                            typeDateTime = TypeDateTime.WAKTU_MULAI
                        )
                    )
                }
            )
        }

        ActivePicker.START_TIME -> {
            CustomTimePickerModal(
                typeDateTime = TypeDateTime.WAKTU_MULAI,
                initialHour = checkInOrCatatParkirUiState.selectedStartHour ?: 8,
                initialMinute = checkInOrCatatParkirUiState.selectedStartMinute ?: 0,
                onDismiss = { checkInOrCatatParkirActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onTimeSelected = { hour, minute ->
                    checkInOrCatatParkirActions(
                        CheckInOrCatatParkirHarianMobilActions.UpdateSelectedTime(
                            selectedHourTime = hour,
                            selectedMinuteTime = minute,
                            typeDateTime = TypeDateTime.WAKTU_MULAI
                        )
                    )
                }
            )
        }

        ActivePicker.COMPLETION_DATE -> {
            CustomDatePickerModal(
                typeDateTime = TypeDateTime.WAKTU_AKHIR,
                initialSelectedDateMillis = checkInOrCatatParkirUiState.selectedCompletionDate,
                minDateMillis = checkInOrCatatParkirUiState.selectedStartDate,
                onDismiss = { checkInOrCatatParkirActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onDateSelected = { dateMillis ->
                    checkInOrCatatParkirActions(
                        CheckInOrCatatParkirHarianMobilActions.UpdateSelectedDate(
                            selectedDate = dateMillis,
                            typeDateTime = TypeDateTime.WAKTU_AKHIR
                        )
                    )
                }
            )
        }

        ActivePicker.COMPLETION_TIME -> {
            val isSameDay = checkInOrCatatParkirUiState.selectedStartDate != null &&
                    checkInOrCatatParkirUiState.selectedCompletionDate != null &&
                    checkInOrCatatParkirUiState.selectedStartDate == checkInOrCatatParkirUiState.selectedCompletionDate
            CustomTimePickerModal(
                typeDateTime = TypeDateTime.WAKTU_AKHIR,
                initialHour = checkInOrCatatParkirUiState.selectedCompletionHour ?: 17,
                initialMinute = checkInOrCatatParkirUiState.selectedCompletionMinute ?: 0,
                minHour = if (isSameDay) checkInOrCatatParkirUiState.selectedStartHour else null,
                minMinute = if (isSameDay) checkInOrCatatParkirUiState.selectedStartMinute else null,
                onDismiss = { checkInOrCatatParkirActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onTimeSelected = { hour, minute ->
                    checkInOrCatatParkirActions(
                        CheckInOrCatatParkirHarianMobilActions.UpdateSelectedTime(
                            selectedHourTime = hour,
                            selectedMinuteTime = minute,
                            typeDateTime = TypeDateTime.WAKTU_AKHIR
                        )
                    )
                }
            )
        }

        null -> {}
    }
}

@Composable
private fun PenghuniContent(
    scrollState: ScrollState,
    uiState: CheckInOrCatatParkirHarianMobilUiState,
    onActions: (CheckInOrCatatParkirHarianMobilActions) -> Unit,
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding(),
    ) {

        // 1. Quota Card (Reusable)
        ParkingSlotQuotaCard(slotTersedia = uiState.zonaParkiran?.slotTersedia ?: 0)

        //    // 2. Banner GPS Radius (Khusus Penghuni)
        //    LocationStatusCard(
        //        state = uiState.locationBannerState,
        //        onGrantPermissionClick = { /* ... */ },
        //        onEnableGpsClick = { /* ... */ },
        //        onRetryClick = { /* ... */ }
        //    )

        // 3. Info Profile (Khusus Penghuni)
        DataPenghuniCard(
            namaPemakai = uiState.dataRolePenghuni?.namaPemakai ?: "",
            kamarPemakai = uiState.dataRolePenghuni?.kamarPemakai.toNumberRoomFormat()
        )

        // 4. Form Kendaraan (Reusable)
        VehicleFormSection(
            carNameState = carNameState,
            carBrandState = carBrandState,
            numberPlateState = numberPlateState,
            notesState = notesState,
            checkInOrCatatParkirHarianMobilUiState = uiState
        )

        // 5. Tarif & Denah Parkir (Khusus Penghuni)
        //    TariffAndBlueprintCard(zonaParkir = uiState.zonaParkiran)
    }
}

@Composable
private fun AdminContent(
    modifier: Modifier = Modifier,
    scrollState: ScrollState,
    uiState: CheckInOrCatatParkirHarianMobilUiState,
    onActions: (CheckInOrCatatParkirHarianMobilActions) -> Unit,
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding(),
    ) {
        // 1. Quota Card (Reusable)
        ParkingSlotQuotaCard(slotTersedia = uiState.zonaParkiran?.slotTersedia ?: 0)

    }
}


@Composable
private fun VehicleFormSection(
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState,
    checkInOrCatatParkirHarianMobilUiState: CheckInOrCatatParkirHarianMobilUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 20.dp),
    ) {
        Text(
            text = stringResource(R.string.fill_data_transportation),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(20.dp))
        GeneralTextField(
            modifier = Modifier
                .fillMaxWidth(),
            state = numberPlateState,
            isError = checkInOrCatatParkirHarianMobilUiState.isNumberPlateError,
            error = checkInOrCatatParkirHarianMobilUiState.numberPlateError?.asString() ?: "",
            label = R.string.number_police,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Characters
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        Spacer(Modifier.height(5.dp))
        GeneralTextField(
            modifier = Modifier
                .fillMaxWidth(),
            state = carNameState,
            isError = checkInOrCatatParkirHarianMobilUiState.isCarNameError,
            error = checkInOrCatatParkirHarianMobilUiState.carNameError?.asString() ?: "",
            label = R.string.name_car,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        Spacer(Modifier.height(5.dp))
        GeneralTextField(
            modifier = Modifier
                .fillMaxWidth(),
            state = carBrandState,
            isError = checkInOrCatatParkirHarianMobilUiState.isCarBrandError,
            error = checkInOrCatatParkirHarianMobilUiState.carBrandError?.asString() ?: "",
            label = R.string.brand_car,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        Spacer(Modifier.height(5.dp))
        GeneralTextField(
            modifier = Modifier
                .fillMaxWidth(),
            state = notesState,
            isError = false,
            error = "",
            label = R.string.note_optional,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words
            ),
            lineLimits = TextFieldLineLimits.MultiLine(
                minHeightInLines = 3,
                maxHeightInLines = 5
            ),
        )
    }
}


@Composable
private fun ContentLoading(
    modifier: Modifier = Modifier,
    scrollState: ScrollState
) {
    Column(
        modifier = modifier
            .fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .width(138.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
        }
    }
}

@Composable
private fun DetailParkirBottomBar(
    modifier: Modifier = Modifier,
    role: Role,
    onSubmitParking: () -> Unit,
    isButtonSubmitLoading: Boolean,
    isButtonSubmitEnabled: Boolean
) {
    val titleButton = when (role) {
        Role.ADMIN -> stringResource(R.string.save_parking_car)
        Role.PENGHUNI -> stringResource(R.string.confirm_start_parking)
        Role.EMPTY -> ""
    }

    val iconButton = when (role) {
        Role.ADMIN -> Icons.Outlined.Save
        Role.PENGHUNI -> Icons.Outlined.HowToReg
        Role.EMPTY -> Icons.Outlined.HowToReg
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        ActionButton(
            text = titleButton,
            onClick = onSubmitParking,
            leadingIcon = {
                Icon(
                    imageVector = iconButton,
                    contentDescription = null
                )
            },
            shape = RoundedCornerShape(12.dp),
            height = 50.dp,
            isLoading = isButtonSubmitLoading,
            enabled = isButtonSubmitEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            disableContainerColor = if (isButtonSubmitEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                alpha = 0.1f
            ),
            disableContentColor = if (isButtonSubmitEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

        )
    }

}

@Preview(showSystemUi = true)
@Composable
private fun CheckInOrCatatParkirHarianMobilScreenPreview() {
    KosRvdAppTheme {
        val uiState = CheckInOrCatatParkirHarianMobilUiState(
            selectedStartDate = 1755216000000L,
            selectedCompletionDate = 1755648000000L,
            carName = "Innova",
            carBrand = "Toyota",
            numberPlate = "Y 9389 H",
            notes = "oeihfiwf piwefipwejf pwiejfpiwejf pwejfpiwejf",
            loadError = null,
            isButtonSubmitLoading = false,
            role = Role.PENGHUNI,
            isLoadingPage = false,
            locationBannerState = LocationBannerState.InsideRadius(1, 1)
        )
        CheckInOrCatatParkirHarianMobilScreen(
            checkInOrCatatParkirUiState = uiState,
            checkInOrCatatParkirActions = {},
            customToastHostState = CustomToastHostState(),
            carNameState = TextFieldState(),
            carBrandState = TextFieldState(),
            numberPlateState = TextFieldState(),
            notesState = TextFieldState(),
        )
    }
}