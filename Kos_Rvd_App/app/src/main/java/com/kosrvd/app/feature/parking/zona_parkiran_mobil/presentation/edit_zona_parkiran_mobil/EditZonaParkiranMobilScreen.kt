package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.edit_zona_parkiran_mobil

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirlineSeatFlat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.component.textfield.GeneralTextField
import com.kosrvd.app.core.presentation.designsystem.organism.card.InfoSectionCard
import com.kosrvd.app.core.presentation.utils.CardAction
import com.kosrvd.app.core.presentation.utils.RupiahInputTransformation
import com.kosrvd.app.core.presentation.utils.ZonaParkirFormatter
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.utils.TypeEditZonaParkir
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun EditZonaParkiranMobilScreen(
    editZonaParkiranMobilUiState: EditZonaParkiranMobilUiState,
    editZonaParkiranMobilActions: (EditZonaParkiranMobilActions) -> Unit,
    customToastHostState: CustomToastHostState,
    biayaBulananState: TextFieldState,
    biayaHarianState: TextFieldState,
    namaZonaState: TextFieldState
) {

    val keyboardController = LocalSoftwareKeyboardController.current

    val titleTopBar =
        when(editZonaParkiranMobilUiState.typeEditZonaParkir){
            TypeEditZonaParkir.EDIT_BIAYA_BULANAN -> stringResource(R.string.edit_monthly_bill)
            TypeEditZonaParkir.EDIT_BIAYA_HARIAN -> stringResource(R.string.edit_daily_bill)
            TypeEditZonaParkir.EDIT_NAMA_ZONA -> stringResource(R.string.edit_zone_name)
            null -> "Edit Zona Parkir"
        }

    val coroutineScope = rememberCoroutineScope()

    val namaZonaRequester = remember { BringIntoViewRequester() }
    val namaZonaFocus = remember { FocusRequester() }

    val biayaBulananRequester = remember { BringIntoViewRequester() }
    val biayaBulananFocus = remember { FocusRequester() }

    val biayaHarianRequester = remember { BringIntoViewRequester() }
    val biayaHarianFocus = remember { FocusRequester() }

    LaunchedEffect(
        editZonaParkiranMobilUiState.shakeTriggerZoneNameError,
        editZonaParkiranMobilUiState.shakeTriggerBiayaBulananError,
        editZonaParkiranMobilUiState.shakeTriggerBiayaHarianError
    ) {

        if (editZonaParkiranMobilUiState.isZoneNameError) {
            delay(400.milliseconds)
            namaZonaRequester.bringIntoView()
            namaZonaFocus.requestFocus()
        }
        else if (editZonaParkiranMobilUiState.isBiayaBulananError) {
            delay(400.milliseconds)
            biayaBulananRequester.bringIntoView()
            biayaBulananFocus.requestFocus()
        }
        else if (editZonaParkiranMobilUiState.isBiayaHarianError) {
            delay(400.milliseconds)
            biayaHarianRequester.bringIntoView()
            biayaHarianFocus.requestFocus()
        }
    }

    Scaffold(
        topBar = {
            TopBarLeftTitle(
                title = titleTopBar,
                onBackClick = {
                    keyboardController?.hide()
                    editZonaParkiranMobilActions(EditZonaParkiranMobilActions.NavigateBack)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .imePadding()
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                InfoSectionCard(
                    icon = Icons.Filled.AirlineSeatFlat,
                    title = stringResource(R.string.zone_parking),
                    action = CardAction.None,
                    content = {
                        Text(
                            text = ZonaParkirFormatter.parseToOriginal(editZonaParkiranMobilUiState.oldZoneName),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                )
                Spacer(Modifier.height(20.dp))
                when(editZonaParkiranMobilUiState.typeEditZonaParkir) {
                    TypeEditZonaParkir.EDIT_BIAYA_BULANAN -> {
                        EditBiayaBulananParkiranMobilContent(
                            biayaBulananState = biayaBulananState,
                            editZonaParkiranMobilUiState = editZonaParkiranMobilUiState,
                            biayaBulananRequester = biayaBulananRequester,
                            biayaBulananFocus = biayaBulananFocus,
                            coroutineScope = coroutineScope
                        )
                    }
                    TypeEditZonaParkir.EDIT_BIAYA_HARIAN -> {
                        EditBiayaHarianParkiranMobilContent(
                            biayaHarianState = biayaHarianState,
                            editZonaParkiranMobilUiState = editZonaParkiranMobilUiState,
                            biayaHarianRequester = biayaHarianRequester,
                            biayaHarianFocus = biayaHarianFocus,
                            coroutineScope = coroutineScope
                        )
                    }
                    TypeEditZonaParkir.EDIT_NAMA_ZONA -> {
                        EditNamaZonaParkiranMobilContent(
                            namaZonaState = namaZonaState,
                            editZonaParkiranMobilUiState = editZonaParkiranMobilUiState,
                            namaZonaRequester = namaZonaRequester,
                            namaZonaFocus = namaZonaFocus,
                            coroutineScope = coroutineScope
                        )
                    }
                    null -> {}
                }
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(15.dp))
                ActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    height = 43.dp,
                    onClick = {
                        keyboardController?.hide()
                        editZonaParkiranMobilActions(EditZonaParkiranMobilActions.SaveEditZonaParkiranMobil)
                    },
                    text = stringResource(R.string.save),
                    shape = RoundedCornerShape(12.dp),
                    isLoading = editZonaParkiranMobilUiState.isButtonLoading,
                    enabled = editZonaParkiranMobilUiState.buttonEnabled,
                    disableContainerColor = if (editZonaParkiranMobilUiState.isButtonLoading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    disableContentColor = if (editZonaParkiranMobilUiState.isButtonLoading) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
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
    }
}

@Composable
private fun EditNamaZonaParkiranMobilContent(
    namaZonaState: TextFieldState,
    editZonaParkiranMobilUiState: EditZonaParkiranMobilUiState,
    namaZonaRequester : BringIntoViewRequester,
    namaZonaFocus : FocusRequester,
    coroutineScope : CoroutineScope

) {
    Text(
        text = stringResource(R.string.enter_new_zone_name),
        style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(Modifier.height(20.dp))
    GeneralTextField(
        modifier = Modifier.fillMaxWidth()
            .bringIntoViewRequester(namaZonaRequester)
            .onFocusEvent { focusState ->
                if (focusState.isFocused) {
                    coroutineScope.launch {
                        delay(500.milliseconds)
                        namaZonaRequester.bringIntoView()
                    }
                }
            },
        state = namaZonaState,
        isError = editZonaParkiranMobilUiState.isZoneNameError,
        error = editZonaParkiranMobilUiState.zoneNameError?.asString() ?: "",
        label = R.string.name_zone,
        shakeTrigger = editZonaParkiranMobilUiState.shakeTriggerZoneNameError,
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Words
        ),
        lineLimits = TextFieldLineLimits.SingleLine,
        focusRequester = namaZonaFocus
    )
}


@Composable
private fun EditBiayaBulananParkiranMobilContent(
    biayaBulananState: TextFieldState,
    editZonaParkiranMobilUiState: EditZonaParkiranMobilUiState,
    biayaBulananRequester : BringIntoViewRequester,
    biayaBulananFocus : FocusRequester,
    coroutineScope : CoroutineScope

) {
    Text(
        text = stringResource(R.string.enter_new_monthly_bill),
        style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(Modifier.height(20.dp))
    GeneralTextField(
        modifier = Modifier.fillMaxWidth()
            .bringIntoViewRequester(biayaBulananRequester)
            .onFocusEvent { focusState ->
                if (focusState.isFocused) {
                    coroutineScope.launch {
                        delay(500.milliseconds)
                        biayaBulananRequester.bringIntoView()
                    }
                }
            },
        state = biayaBulananState,
        isError = editZonaParkiranMobilUiState.isBiayaBulananError,
        error = editZonaParkiranMobilUiState.biayaBulananError?.asString() ?: "",
        leadingIcon = {
            Icon(
                modifier = Modifier.size(32.dp).offset(x = 5.dp),
                painter = painterResource(R.drawable.ic_rupiah_64),
                contentDescription = "Logo Rupiah",
                tint = MaterialTheme.colorScheme.onSurface
            )
        },
        label = R.string.bill_month,
        shakeTrigger = editZonaParkiranMobilUiState.shakeTriggerBiayaBulananError,
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Number,
        ),
        lineLimits = TextFieldLineLimits.SingleLine,
        focusRequester = biayaBulananFocus,
        inputTransformation = RupiahInputTransformation
    )
}

@Composable
private fun EditBiayaHarianParkiranMobilContent(
    biayaHarianState: TextFieldState,
    editZonaParkiranMobilUiState: EditZonaParkiranMobilUiState,
    biayaHarianRequester : BringIntoViewRequester,
    biayaHarianFocus : FocusRequester,
    coroutineScope : CoroutineScope

) {
    Text(
        text = stringResource(R.string.enter_new_daily_bill),
        style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(Modifier.height(20.dp))
    GeneralTextField(
        modifier = Modifier.fillMaxWidth()
            .bringIntoViewRequester(biayaHarianRequester)
            .onFocusEvent { focusState ->
                if (focusState.isFocused) {
                    coroutineScope.launch {
                        delay(500.milliseconds)
                        biayaHarianRequester.bringIntoView()
                    }
                }
            },
        state = biayaHarianState,
        isError = editZonaParkiranMobilUiState.isBiayaHarianError,
        error = editZonaParkiranMobilUiState.biayaHarianError?.asString() ?: "",
        label = R.string.bill_daily,
        shakeTrigger = editZonaParkiranMobilUiState.shakeTriggerBiayaHarianError,
        leadingIcon = {
            Icon(
                modifier = Modifier.size(32.dp).offset(x = 5.dp),
                painter = painterResource(R.drawable.ic_rupiah_64),
                contentDescription = "Logo Rupiah",
                tint = MaterialTheme.colorScheme.onSurface
            )
        },
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Number,
        ),
        lineLimits = TextFieldLineLimits.SingleLine,
        focusRequester = biayaHarianFocus,
        inputTransformation = RupiahInputTransformation
    )
}
