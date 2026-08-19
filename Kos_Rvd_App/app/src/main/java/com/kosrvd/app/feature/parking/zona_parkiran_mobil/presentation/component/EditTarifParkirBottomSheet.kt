package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionOutlineButton
import com.kosrvd.app.core.presentation.designsystem.component.textfield.GeneralTextField
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.RupiahInputTransformation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTarifParkirBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isChangeSaveButtonEnabled: Boolean,
    isChangeSaveLoadingButton: Boolean,
    monthlyFeeState: TextFieldState,
    dailyCostsState: TextFieldState,
    isMonthlyFeeError: Boolean,
    isDailyCostsError: Boolean,
    monthlyFeeError: String,
    dailyCostsError: String,
    monthlyFeeShakeTrigger: Int,
    dailyCostsShakeTrigger: Int,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded
    )

    val coroutineScope = rememberCoroutineScope()

    val monthlyFeeRequester = remember { BringIntoViewRequester() }
    val monthlyFeeFocus = remember { FocusRequester() }

    val dailyCostRequester = remember { BringIntoViewRequester() }
    val dailyCostFocus = remember { FocusRequester() }

    LaunchedEffect(
        monthlyFeeShakeTrigger,
        dailyCostsShakeTrigger
    ) {
        if (isMonthlyFeeError && isDailyCostsError) {
            delay(400.milliseconds)
            monthlyFeeRequester.bringIntoView()
            monthlyFeeFocus.requestFocus()
        } else if (isMonthlyFeeError) {
            delay(400.milliseconds)
            monthlyFeeRequester.bringIntoView()
            monthlyFeeFocus.requestFocus()
        } else if (isDailyCostsError) {
            delay(400.milliseconds)
            dailyCostRequester.bringIntoView()
            dailyCostFocus.requestFocus()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.edit_cost_parking),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.offset(x = 10.dp, y = (-10).dp),
                    enabled = !isChangeSaveLoadingButton
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Tutup",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            GeneralTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(monthlyFeeRequester)
                    .onFocusEvent { focusState ->
                        if (focusState.isFocused) {
                            coroutineScope.launch {
                                delay(500.milliseconds)
                                monthlyFeeRequester.bringIntoView()
                            }
                        }
                    },
                state = monthlyFeeState,
                isError = isMonthlyFeeError,
                error = monthlyFeeError,
                label = R.string.cost_monthly_parking,
                shakeTrigger = monthlyFeeShakeTrigger,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Number,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                focusRequester = monthlyFeeFocus,
                inputTransformation = RupiahInputTransformation,
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(32.dp).offset(x = 5.dp),
                        painter = painterResource(R.drawable.ic_rupiah_64),
                        contentDescription = "Logo Rupiah",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                },
            )
            GeneralTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(dailyCostRequester)
                    .onFocusEvent { focusState ->
                        if (focusState.isFocused) {
                            coroutineScope.launch {
                                delay(500.milliseconds)
                                dailyCostRequester.bringIntoView()
                            }
                        }
                    },
                state = dailyCostsState,
                isError = isDailyCostsError,
                error = dailyCostsError,
                label = R.string.cost_daily_parking,
                shakeTrigger = dailyCostsShakeTrigger,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Number,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                focusRequester = dailyCostFocus,
                inputTransformation = RupiahInputTransformation,
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(32.dp).offset(x = 5.dp),
                        painter = painterResource(R.drawable.ic_rupiah_64),
                        contentDescription = "Logo Rupiah",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                },
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ActionOutlineButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss,
                    text = stringResource(R.string.cancel),
                    shape = RoundedCornerShape(12.dp),
                    height = 50.dp,
                    enabled = !isChangeSaveLoadingButton,
                )
                ActionButton(
                    modifier = Modifier.weight(1f),
                    height = 50.dp,
                    onClick = onConfirm,
                    text = stringResource(R.string.change_save),
                    shape = RoundedCornerShape(12.dp),
                    isLoading = isChangeSaveLoadingButton,
                    enabled = isChangeSaveButtonEnabled,
                    disableContainerColor = if (isChangeSaveButtonEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    disableContentColor = if (isChangeSaveButtonEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

    }
}

@Preview(showSystemUi = true)
@Composable
private fun EditTarifParkirBottomSheetPreview() {
    KosRvdAppTheme {
        Box(
            modifier = Modifier.fillMaxSize()
        ){
            EditTarifParkirBottomSheet(
                onDismiss = {  },
                onConfirm = {  },
                isChangeSaveButtonEnabled = true,
                isChangeSaveLoadingButton = false,
                monthlyFeeState = TextFieldState("20.000"),
                dailyCostsState = TextFieldState("100.000"),
                isMonthlyFeeError = false,
                isDailyCostsError = false,
                monthlyFeeError = "",
                dailyCostsError = "",
                monthlyFeeShakeTrigger = 0,
                dailyCostsShakeTrigger = 0,
                modifier = Modifier
            )
        }
    }
}