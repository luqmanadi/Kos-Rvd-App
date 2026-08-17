package com.kosrvd.app.feature.rental.presentation.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionDangerButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionOutlineButton
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.INDONESIAN_LOCALE


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndRentalDialog(
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
    isLoadingButton: Boolean,
    buttonCancelEnabled: Boolean
) {
    val configuration = LocalConfiguration.current
    val localizedConfiguration = remember(configuration) {
        Configuration(configuration).apply {
            setLocale(INDONESIAN_LOCALE)
        }
    }

    CompositionLocalProvider(LocalConfiguration provides localizedConfiguration) {
        val datePickerState = rememberDatePickerState()

        BasicAlertDialog(
            onDismissRequest = onDismiss, modifier = Modifier.padding(20.dp), properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            ), content = {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.dialog_confirmation_end_the_lease),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                            .padding(horizontal = 15.dp, vertical = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = stringResource(R.string.description_dialog_confirmation_end_the_lease),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                            .padding(horizontal = 15.dp, vertical = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    DatePicker(
                        state = datePickerState,
                        title = {},
                        headline = {
        //                            val displayText = datePickerState.selectedDateMillis.takeIf {
        //                                it != null
        //                            }?.toDayMonthAndYearFull() ?: "Tanggal Dipilih"
        //
        //                            Text(
        //                                text = displayText,
        //                                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 20.dp),
        //                                style = MaterialTheme.typography.headlineMedium
        //                            )
                        },
                        showModeToggle = false
                    )
                    Spacer(modifier = Modifier.height(25.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ActionOutlineButton(
                            text = stringResource(R.string.no),
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            enabled = buttonCancelEnabled
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        ActionDangerButton(
                            text = stringResource(R.string.yes),
                            onClick = {
                                if (datePickerState.selectedDateMillis != null){
                                    onConfirm(datePickerState.selectedDateMillis ?: 0L)
                                }

                            },
                            enabled = datePickerState.selectedDateMillis != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            isLoading = isLoadingButton,
                        )
                    }

                }
            })
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EndRentalDialogPreview() {
    KosRvdAppTheme {
        EndRentalDialog(
            onConfirm = { TODO() },
            onDismiss = { TODO() },
            isLoadingButton = false,
            buttonCancelEnabled = true
        )
    }
}