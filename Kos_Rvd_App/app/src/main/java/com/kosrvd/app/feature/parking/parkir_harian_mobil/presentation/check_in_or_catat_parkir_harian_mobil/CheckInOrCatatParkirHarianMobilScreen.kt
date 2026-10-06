package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.check_in_or_catat_parkir_harian_mobil

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import com.kosrvd.app.core.presentation.utils.toRupiahFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.InfoPenghuniParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ActivePicker
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ConditionParkingCar
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.TypeDateTime
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.ConditionParkingSegmentedButton
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.CustomDatePickerModal
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.CustomTimePickerModal
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DataPenghuniCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DateTimeInputRow
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.DenahParkirCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.InfoSelectStatusCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.LocationExplanationDialog
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.LocationStatusCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.ParkingSlotQuotaCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.PilihPenghuniDropDown
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.RincianBiayaCardParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.StatusPembayaranParkingCard
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component.TarifParkirCard
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CheckInOrCatatParkirHarianMobilScreen(
    uiState: CheckInOrCatatParkirHarianMobilUiState,
    onActions: (CheckInOrCatatParkirHarianMobilActions) -> Unit,
    customToastHostState: CustomToastHostState,
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState,
) {
    val localContext = LocalContext.current
    val localActivity = LocalActivity.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // OnResume Lifecycle Observer untuk role Penghuni (Cek Ulang GPS/Izin saat kembali dari Settings)
    DisposableEffect(lifecycleOwner, uiState.role) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (uiState.role == Role.PENGHUNI) {
                    onActions(CheckInOrCatatParkirHarianMobilActions.UpdatePermissionChange)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val titleTopBar = if (uiState.role == Role.ADMIN) {
        R.string.note_parking_manually
    } else {
        R.string.check_in_parking
    }

    val locationPermissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(ACCESS_FINE_LOCATION, false) -> {
                // Precise location access granted
                onActions(CheckInOrCatatParkirHarianMobilActions.UpdatePermissionChange)
            }

            permissions.getOrDefault(ACCESS_COARSE_LOCATION, false) -> {
                // Only approximate location access granted.
                onActions(CheckInOrCatatParkirHarianMobilActions.UpdatePermissionChange)
            }

            else -> {
                Toast.makeText(localContext, "Izin lokasi ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val isInitialDataPrimaryPenghuniReady = uiState.role == Role.PENGHUNI &&
            uiState.dataRolePenghuni != null &&
            uiState.zonaParkiran != null

    val isInitialDataPrimaryAdminReady = uiState.role == Role.ADMIN &&
            uiState.zonaParkiran != null

    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            TopBarLeftTitle(
                title = stringResource(titleTopBar),
                onBackClick = {
                    keyboardController?.hide()
                    onActions(CheckInOrCatatParkirHarianMobilActions.NavigateBack)
                }
            )
        },
        bottomBar = {
            if (!uiState.isLoadingPage) {
                DetailParkirBottomBar(
                    role = uiState.role,
                    onSubmitParking = {
                        keyboardController?.hide()
                        onActions(CheckInOrCatatParkirHarianMobilActions.SubmitParking)
                    },
                    isButtonSubmitLoading = uiState.isButtonSubmitLoading,
                    isButtonSubmitEnabled = uiState.isButtonSubmitEnabled
                )
            }
        },
    ) { innerPadding ->
        Box(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .clipToBounds()
        ) {

            when {
                uiState.isLoadingPage -> {
                    ContentLoading(scrollState = scrollState)
                }

                isInitialDataPrimaryAdminReady -> {
                    AdminContent(
                        scrollState = scrollState,
                        uiState = uiState,
                        onActions = onActions,
                        carNameState = carNameState,
                        carBrandState = carBrandState,
                        numberPlateState = numberPlateState,
                        notesState = notesState
                    )
                }

                isInitialDataPrimaryPenghuniReady -> {
                    PenghuniContent(
                        scrollState = scrollState,
                        uiState = uiState,
                        carNameState = carNameState,
                        carBrandState = carBrandState,
                        numberPlateState = numberPlateState,
                        notesState = notesState,
                        previewImageZoneParkingActions = {
                            onActions(
                                CheckInOrCatatParkirHarianMobilActions.PreviewImageZoneParking(
                                    localContext.packageName
                                )
                            )
                        },
                        permissionLocationActions = {
                            when {
                                ActivityCompat.checkSelfPermission(
                                    localContext,
                                    ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                                    localContext,
                                    ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED -> {
                                    onActions(CheckInOrCatatParkirHarianMobilActions.UpdatePermissionChange)
                                }

                                localActivity != null &&
                                        (ActivityCompat.shouldShowRequestPermissionRationale(
                                            localActivity,
                                            ACCESS_COARSE_LOCATION
                                        ) ||
                                                ActivityCompat.shouldShowRequestPermissionRationale(
                                                    localActivity,
                                                    ACCESS_FINE_LOCATION
                                                )) -> {
                                    onActions(CheckInOrCatatParkirHarianMobilActions.ShowExplanationDialogForLocation)
                                }

                                else -> locationPermissionRequest.launch(
                                    arrayOf(
                                        ACCESS_COARSE_LOCATION,
                                        ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        },
                        permissionGPSActions = {
                            onActions(CheckInOrCatatParkirHarianMobilActions.OpenGPSSetting)
                        },
                        onRetryCheckPermissionAndGps = {
                            onActions(CheckInOrCatatParkirHarianMobilActions.UpdatePermissionChange)
                        },
                        onRetryObserveLocation = {
                            onActions(CheckInOrCatatParkirHarianMobilActions.TryAgainGetLocation)
                        },
                    )
                }

                uiState.loadError != null -> {
                    ErrorCard(
                        modifier = Modifier
                            .verticalScroll(scrollState)
                            .align(Alignment.Center),
                        message = uiState.loadError,
                        onRetry = { onActions(CheckInOrCatatParkirHarianMobilActions.TryAgainPrimary) },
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

    when (uiState.activePicker) {
        ActivePicker.START_DATE -> {
            CustomDatePickerModal(
                typeDateTime = TypeDateTime.WAKTU_MULAI,
                initialSelectedDateMillis = uiState.selectedStartDate,
                onDismiss = { onActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onDateSelected = { dateMillis ->
                    onActions(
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
                initialHour = uiState.selectedStartHour ?: 8,
                initialMinute = uiState.selectedStartMinute ?: 0,
                onDismiss = { onActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onTimeSelected = { hour, minute ->
                    onActions(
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
                initialSelectedDateMillis = uiState.selectedCompletionDate,
                minDateMillis = uiState.selectedStartDate,
                onDismiss = { onActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onDateSelected = { dateMillis ->
                    onActions(
                        CheckInOrCatatParkirHarianMobilActions.UpdateSelectedDate(
                            selectedDate = dateMillis,
                            typeDateTime = TypeDateTime.WAKTU_AKHIR
                        )
                    )
                }
            )
        }

        ActivePicker.COMPLETION_TIME -> {
            val isSameDay = uiState.selectedStartDate != null &&
                    uiState.selectedCompletionDate != null &&
                    uiState.selectedStartDate == uiState.selectedCompletionDate
            CustomTimePickerModal(
                typeDateTime = TypeDateTime.WAKTU_AKHIR,
                initialHour = uiState.selectedCompletionHour ?: 17,
                initialMinute = uiState.selectedCompletionMinute ?: 0,
                minHour = if (isSameDay) uiState.selectedStartHour else null,
                minMinute = if (isSameDay) uiState.selectedStartMinute else null,
                onDismiss = { onActions(CheckInOrCatatParkirHarianMobilActions.ClosePicker) },
                onTimeSelected = { hour, minute ->
                    onActions(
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

    if (uiState.isShowExplanationDialogForLocation) {
        LocationExplanationDialog(
            maxRadius = uiState.maxRadiusMeters,
            onConfirm = {
                onActions(CheckInOrCatatParkirHarianMobilActions.HideExplanationDialogForLocation)
                locationPermissionRequest.launch(
                    arrayOf(
                        ACCESS_FINE_LOCATION,
                        ACCESS_COARSE_LOCATION
                    )
                )
            },
            onDismiss = {
                onActions(CheckInOrCatatParkirHarianMobilActions.HideExplanationDialogForLocation)
            }
        )
    }
}

@Composable
private fun PenghuniContent(
    scrollState: ScrollState,
    previewImageZoneParkingActions: () -> Unit,
    permissionLocationActions: () -> Unit,
    permissionGPSActions: () -> Unit,
    onRetryCheckPermissionAndGps: () -> Unit,
    onRetryObserveLocation: () -> Unit,
    uiState: CheckInOrCatatParkirHarianMobilUiState,
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. Quota Card (Reusable)
        ParkingSlotQuotaCard(slotTersedia = uiState.zonaParkiran?.slotTersedia ?: 0)

        // 2. Banner GPS Radius (Khusus Penghuni)
        LocationStatusCard(
            maxRadiusMeters = uiState.maxRadiusMeters,
            state = uiState.locationBannerState,
            onGrantPermissionClick = permissionLocationActions,
            onEnableGpsClick = permissionGPSActions,
            onRetryClick = { typeError ->
                when (typeError) {
                    TypeLocationBannerError.ERROR_CHECK_LOCATION_PERMISSION_AND_GPS_ACTIVATE -> {
                        onRetryCheckPermissionAndGps()
                    }
                    TypeLocationBannerError.ERROR_OBSERVE_LOCATION -> {
                        onRetryObserveLocation()
                    }
                }
            }
        )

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

        // 5. Tarif Parkir
        TarifParkirCard(
            formattedTarif = uiState.zonaParkiran?.dailyCosts?.toRupiahFormat()
                ?: 0L.toRupiahFormat()
        )

        // 6. Denah Parkir
        DenahParkirCard(
            onActions = previewImageZoneParkingActions
        )
    }
}

@Composable
private fun AdminContent(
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Quota Card (Reusable)
        ParkingSlotQuotaCard(slotTersedia = uiState.zonaParkiran?.slotTersedia ?: 0)

        // 2. Pilih Penghuni Dropdown
        PilihPenghuniDropDown(
            listPenghuni = uiState.listDataPenghuni,
            selectedItem = uiState.selectedPenghuni,
            onPenghuniSelected = { data ->
                onActions(CheckInOrCatatParkirHarianMobilActions.UpdateSelectedPenghuni(data))
            }
        )

        // 3. Form Kendaraan (Reusable)
        VehicleFormSection(
            carNameState = carNameState,
            carBrandState = carBrandState,
            numberPlateState = numberPlateState,
            notesState = notesState,
            checkInOrCatatParkirHarianMobilUiState = uiState
        )

        // 4. selection condition parking
        ConditionParkingSegmentedButton(
            selectedStatus = uiState.selectedStatusParking,
            onStatusSelected = { status ->
                onActions(CheckInOrCatatParkirHarianMobilActions.UpdateSelectedConditionParking(status))
            }
        )
        // 5. Section Form Dinamis dengan Animasi Halus
        AnimatedContent(
            targetState = uiState.selectedStatusParking,
            transitionSpec = {
                // Efek Muncul: Fade In + Expand Vertikal ke Bawah
                // Efek Hilang: Fade Out + Shrink Vertikal ke Atas
                (fadeIn(animationSpec = tween(300)) + expandVertically()) togetherWith
                        (fadeOut(animationSpec = tween(300)) + shrinkVertically())
            },
            label = "AdminParkingFormAnimation"
        ) { targetStatus ->
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (targetStatus) {
                    ConditionParkingCar.CAR_PARKED -> {
                        // Tampilan 1: Hanya Waktu Masuk
                        DateTimeInputRow(
                            title = stringResource(R.string.enter_time),
                            dateFormat = uiState.selectedStartDateFormat,
                            timeFormat = uiState.selectedStartTimeFormat,
                            onDateClick = { onActions(CheckInOrCatatParkirHarianMobilActions.OpenPicker(ActivePicker.START_DATE)) },
                            onTimeClick = { onActions(CheckInOrCatatParkirHarianMobilActions.OpenPicker(ActivePicker.START_TIME)) }
                        )
                    }

                    ConditionParkingCar.CAR_EXIT -> {
                        // Tampilan 2: Waktu Masuk + Keluar + Rincian + Pembayaran
                        DateTimeInputRow(
                            title = stringResource(R.string.enter_time),
                            dateFormat = uiState.selectedStartDateFormat,
                            timeFormat = uiState.selectedStartTimeFormat,
                            onDateClick = { onActions(CheckInOrCatatParkirHarianMobilActions.OpenPicker(ActivePicker.START_DATE)) },
                            onTimeClick = { onActions(CheckInOrCatatParkirHarianMobilActions.OpenPicker(ActivePicker.START_TIME)) }
                        )

                        DateTimeInputRow(
                            title = stringResource(R.string.exit_time),
                            dateFormat = uiState.selectedCompletionDateFormat,
                            timeFormat = uiState.selectedCompletionTimeFormat,
                            onDateClick = { onActions(CheckInOrCatatParkirHarianMobilActions.OpenPicker(ActivePicker.COMPLETION_DATE)) },
                            onTimeClick = { onActions(CheckInOrCatatParkirHarianMobilActions.OpenPicker(ActivePicker.COMPLETION_TIME)) }
                        )

                        RincianBiayaCardParking(
                            dailyTariffFormatted = uiState.zonaParkiran?.dailyCosts?.toRupiahFormat() ?: 0L.toRupiahFormat(),
                            durationParking = uiState.durationParking,
                            totalCostFormatted = uiState.totalCostFormatted,
                            isDurationValid = uiState.isDurationValid
                        )

                        StatusPembayaranParkingCard(
                            selectedStatus = uiState.selectedPaymentStatus,
                            onStatusSelected = { status ->
                                onActions(CheckInOrCatatParkirHarianMobilActions.UpdateSelectedPaymentStatus(status))
                            }
                        )
                    }

                    null -> {
                        // Tampilan Awal: Belum Memilih Status Parkir
                        InfoSelectStatusCard()
                    }
                }
            }
        }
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
    val coroutineScope = rememberCoroutineScope()
    val carNameRequester = remember { BringIntoViewRequester() }
    val carBrandRequester = remember { BringIntoViewRequester() }
    val numberPlateRequester = remember { BringIntoViewRequester() }
    val notesRequester = remember { BringIntoViewRequester() }

    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.fill_data_transportation),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        GeneralTextField(
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(numberPlateRequester)
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(500.milliseconds)
                            numberPlateRequester.bringIntoView()
                        }
                    }
                },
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
                .fillMaxWidth()
                .bringIntoViewRequester(carNameRequester)
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(500.milliseconds)
                            carNameRequester.bringIntoView()
                        }
                    }
                },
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
                .fillMaxWidth()
                .bringIntoViewRequester(carBrandRequester)
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(500.milliseconds)
                            carBrandRequester.bringIntoView()
                        }
                    }
                },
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
                .fillMaxWidth()
                .bringIntoViewRequester(notesRequester)
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(500.milliseconds)
                            notesRequester.bringIntoView()
                        }
                    }
                },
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
                maxHeightInLines = 3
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
        val zonaParkiran = ZonaParkiran(
            idZonaParkir = "1",
            monthlyFee = 100000,
            dailyCosts = 10000,
            capacity = 4,
            slotDipakaiParkirBulanan = 3,
            slotDipakaiParkirHarian = 0,
            slotDipakaiOlehTamuHomestay = 0
        )
        val dataRolePenghuni = InfoPenghuniParking(
            idPemakai = "",
            namaPemakai = "Budiyono",
            kamarPemakai = "7"
        )
        val uiState = CheckInOrCatatParkirHarianMobilUiState(
            selectedStartDate = 1755216000000L,
            selectedCompletionDate = 1755648000000L,
            loadError = null,
            isButtonSubmitLoading = false,
            zonaParkiran = zonaParkiran,
            role = Role.ADMIN,
            dataRolePenghuni = null,
            selectedStatusParking = ConditionParkingCar.CAR_EXIT,
            isLoadingPage = false,
            locationBannerState = LocationBannerState.Hidden
        )
        CheckInOrCatatParkirHarianMobilScreen(
            uiState = uiState,
            onActions = {},
            customToastHostState = CustomToastHostState(),
            carNameState = TextFieldState(),
            carBrandState = TextFieldState(),
            numberPlateState = TextFieldState(),
            notesState = TextFieldState(),
        )
    }
}