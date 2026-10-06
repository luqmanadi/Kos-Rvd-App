package com.kosrvd.app.feature.rental.presentation.edit_pemakaian_parkir_mobil

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionDangerButton
import com.kosrvd.app.core.presentation.designsystem.component.card.ErrorCard
import com.kosrvd.app.core.presentation.designsystem.component.card.StatusKuotaParkirCard
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.component.textfield.GeneralTextField
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.shimmerEffect
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import com.kosrvd.app.feature.rental.domain.model.InfoPakaiParkirMobilBulanan
import com.kosrvd.app.feature.rental.domain.model.InfoZonaParkir
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun EditPemakaianParkirMobilScreen(
    editPemakaianParkirMobilUiState: EditPemakaianParkirMobilUiState,
    editPemakaianParkirMobilActions: (EditPemakaianParkirMobilActions) -> Unit,
    customToastHostState: CustomToastHostState,
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState
) {
    val titleTopBar = if (editPemakaianParkirMobilUiState.parkingCarNowInUsed != null) {
        stringResource(R.string.edit_usage_parking_car)
    } else {
        stringResource(R.string.add_usage_parking_card)
    }

    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopBarLeftTitle(
                title = titleTopBar,
                onBackClick = {
                    keyboardController?.hide()
                    editPemakaianParkirMobilActions(EditPemakaianParkirMobilActions.NavigateBack)
                }
            )
        }
    ) { innerPadding ->
        when{
            editPemakaianParkirMobilUiState.isLoadingLoadData -> {
                GetDataZonaParkirLoading(Modifier.padding(innerPadding).padding(16.dp))
            }
            editPemakaianParkirMobilUiState.loadDataError != null -> {
                val scrollState = rememberScrollState()
                Box(Modifier.fillMaxSize().padding(innerPadding)){
                    ErrorCard(
                        modifier = Modifier.verticalScroll(scrollState).align(Alignment.Center),
                        message = editPemakaianParkirMobilUiState.loadDataError,
                        onRetry = { editPemakaianParkirMobilActions(EditPemakaianParkirMobilActions.TryAgain) }
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .imePadding(),
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .clipToBounds()
                    ) {
                        EditPemakaianParkirMobilMainContent(
                            editPemakaianParkirMobilUiState = editPemakaianParkirMobilUiState,
                            carNameState = carNameState,
                            carBrandState = carBrandState,
                            numberPlateState = numberPlateState,
                            notesState = notesState
                        )
                        CustomToastHost(
                            modifier = Modifier.align(Alignment.TopCenter),
                            hostState = customToastHostState,
                            color = MaterialTheme.colorScheme.error,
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
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    TwoButtonRow(
                        keyboardController = keyboardController,
                        editPemakaianParkirMobilUiState = editPemakaianParkirMobilUiState,
                        editPemakaianParkirMobilActions = editPemakaianParkirMobilActions
                    )
                }
            }
        }
    }
}

@Composable
private fun GetDataZonaParkirLoading(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(15.dp),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .width(138.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .width(138.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
        Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
    }
}

@Composable
private fun EditPemakaianParkirMobilMainContent(
    modifier: Modifier = Modifier,
    editPemakaianParkirMobilUiState: EditPemakaianParkirMobilUiState,
    carNameState: TextFieldState,
    carBrandState: TextFieldState,
    numberPlateState: TextFieldState,
    notesState: TextFieldState
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val carNameRequester = remember { BringIntoViewRequester() }
    val carBrandRequester = remember { BringIntoViewRequester() }
    val numberPlateRequester = remember { BringIntoViewRequester() }
    val notesRequester = remember { BringIntoViewRequester() }

    val isAddMode = editPemakaianParkirMobilUiState.parkingCarNowInUsed == null
    val isPenuh = editPemakaianParkirMobilUiState.infoZonaParkirNow?.isPenuh == true
    val isFieldsEnabled = !(isAddMode && isPenuh) && !editPemakaianParkirMobilUiState.isButtonSubmitLoading && !editPemakaianParkirMobilUiState.isButtonEndRentalLoading

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 16.dp, horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (isAddMode && editPemakaianParkirMobilUiState.infoZonaParkirNow != null) {
            StatusKuotaParkirCard(
                kuotaTersedia = editPemakaianParkirMobilUiState.infoZonaParkirNow.slotTersedia
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.fill_data_transportation),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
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
                    enabled = isFieldsEnabled,
                    isError = editPemakaianParkirMobilUiState.isCarNameError,
                    error = editPemakaianParkirMobilUiState.carNameError?.asString() ?: "",
                    label = R.string.name_car,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Words
                    ),
                    lineLimits = TextFieldLineLimits.SingleLine
                )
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
                    enabled = isFieldsEnabled,
                    isError = editPemakaianParkirMobilUiState.isCarBrandError,
                    error = editPemakaianParkirMobilUiState.carBrandError?.asString() ?: "",
                    label = R.string.brand_car,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Words
                    ),
                    lineLimits = TextFieldLineLimits.SingleLine
                )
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
                    enabled = isFieldsEnabled,
                    isError = editPemakaianParkirMobilUiState.isNumberPlateError,
                    error = editPemakaianParkirMobilUiState.numberPlateError?.asString() ?: "",
                    label = R.string.number_police,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Words
                    ),
                    lineLimits = TextFieldLineLimits.SingleLine
                )
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.note_optional),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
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
                enabled = isFieldsEnabled,
                isError = false,
                error = "",
                label = R.string.fill_note,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Words
                ),
                lineLimits = TextFieldLineLimits.SingleLine
            )
        }
    }
}

@Composable
private fun TwoButtonRow(
    modifier: Modifier = Modifier,
    keyboardController: SoftwareKeyboardController?,
    editPemakaianParkirMobilUiState: EditPemakaianParkirMobilUiState,
    editPemakaianParkirMobilActions: (EditPemakaianParkirMobilActions) -> Unit,
) {
    val onActionButtonSimpan = if (editPemakaianParkirMobilUiState.parkingCarNowInUsed != null){
        EditPemakaianParkirMobilActions.SaveEditPemakaianParkirMobil
    } else EditPemakaianParkirMobilActions.AddPemakaianParkirMobil
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (editPemakaianParkirMobilUiState.parkingCarNowInUsed != null) {
            ActionDangerButton(
                modifier = Modifier.weight(1f),
                onClick = {
                    keyboardController?.hide()
                    editPemakaianParkirMobilActions(EditPemakaianParkirMobilActions.EndPemakaianParkirMobil)
                },
                enabled = !editPemakaianParkirMobilUiState.isButtonEndRentalLoading && !editPemakaianParkirMobilUiState.isButtonSubmitLoading,
                isLoading = editPemakaianParkirMobilUiState.isButtonEndRentalLoading,
                text = stringResource(R.string.end_the_lease),
                shape = RoundedCornerShape(15.dp),
                height = 45.dp
            )
        }
        ActionButton(
            modifier = Modifier.weight(1f),
            height = 45.dp,
            onClick = {
                keyboardController?.hide()
                editPemakaianParkirMobilActions(onActionButtonSimpan)
            },
            text = stringResource(R.string.save),
            shape = RoundedCornerShape(15.dp),
            isLoading = editPemakaianParkirMobilUiState.isButtonSubmitLoading,
            enabled = editPemakaianParkirMobilUiState.isButtonSubmitEnabled,
            disableContainerColor = if (editPemakaianParkirMobilUiState.isButtonSubmitLoading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
            disableContentColor = if (editPemakaianParkirMobilUiState.isButtonSubmitLoading) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}


@Preview
@Composable
private fun EditPemakaianParkirMobilScreenPreview() {
    KosRvdAppTheme {
        val parkingCarNowInUsed = InfoPakaiParkirMobilBulanan(
            carName = "dd",
            numberPlate = "dd",
            carBrand = "dd",
            notes = "dd",
            zonaParkir = InfoZonaParkir(
                idZonaParkir = "",
                monthlyFee = 10000
            )
        )
        val infoZonaParkirNow = ZonaParkiran(
            idZonaParkir = "",
            monthlyFee = 10000,
            dailyCosts = 100,
            capacity = 4,
            slotDipakaiParkirBulanan = 0,
            slotDipakaiParkirHarian = 1,
            slotDipakaiOlehTamuHomestay = 1
        )
        EditPemakaianParkirMobilScreen(
            editPemakaianParkirMobilUiState = EditPemakaianParkirMobilUiState(
                infoZonaParkirNow = null,
                parkingCarNowInUsed = null
            ),
            editPemakaianParkirMobilActions = {},
            customToastHostState = CustomToastHostState(),
            carNameState = TextFieldState(),
            carBrandState = TextFieldState(),
            numberPlateState = TextFieldState(),
            notesState = TextFieldState()
        )
    }
}