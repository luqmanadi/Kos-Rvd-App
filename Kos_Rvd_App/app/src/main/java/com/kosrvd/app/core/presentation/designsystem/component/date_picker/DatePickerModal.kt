package com.kosrvd.app.core.presentation.designsystem.component.date_picker

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionDangerButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionOutlineButton
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.INDONESIAN_LOCALE
import com.kosrvd.app.core.presentation.utils.toDayMonthAndYearFull

@Composable
fun DatePickerModal(
    modifier: Modifier = Modifier,
    initialSelectedDateMillis: Long? = null,
    onDismiss: () -> Unit,
    title: (@Composable () -> Unit),
    headline: String,
    confirmButton: (@Composable (Boolean, Long) -> Unit),
    dismissButton: (@Composable (()-> Unit) -> Unit)
) {

    val configuration = LocalConfiguration.current
    val localizedConfiguration = remember(configuration) {
        Configuration(configuration).apply {
            setLocale(INDONESIAN_LOCALE)
        }
    }

    CompositionLocalProvider(LocalConfiguration provides localizedConfiguration) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialSelectedDateMillis
        )

        DatePickerDialog(
            modifier = modifier,
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
            ),
            onDismissRequest = onDismiss,
            confirmButton = {
                confirmButton(
                    datePickerState.selectedDateMillis != null,
                    datePickerState.selectedDateMillis.takeIf { it != null } ?: 0L
                )
            },
            dismissButton = {
                dismissButton(onDismiss)
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = title,
                headline = {
                    val displayText = datePickerState.selectedDateMillis.takeIf {
                        it != null
                    }?.toDayMonthAndYearFull() ?: headline

                    Text(
                        text = displayText,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 20.dp),
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                showModeToggle = false
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun DateRangePickerModalPeriodTagihanPreview() {
    KosRvdAppTheme {
        Box(Modifier.fillMaxSize()) {
            DatePickerModal(
                title = {
                    Column(
                        modifier = Modifier.padding(top = 20.dp).padding(horizontal = 20.dp),
                    ) {
                        Text("Konfirmasi Akhiri Sewa")
                        Text("Silakan Pilih Tanggal akhiri sewa!")
                    }
                },
                headline = "Tanggal Dipilih",
                initialSelectedDateMillis = null,
                onDismiss = {},
                confirmButton = { enabled , dateSelected ->
                    ActionButton(
                        text = "Simpan",
                        onClick = {
                        },
                        enabled = enabled,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 10.dp, bottom = 10.dp)
                            .width(120.dp)
                            .height(50.dp),
                        isLoading = false,
                        disableContentColor = MaterialTheme.colorScheme.onSurface,
                        disableContainerColor = MaterialTheme.colorScheme.surfaceDim
                    )
                },
                dismissButton = {
                    ActionOutlineButton(
                        text = "Batal",
                        onClick = it,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(120.dp, 50.dp),
                        enabled = true
                    )
                },
            )
        }
    }
}