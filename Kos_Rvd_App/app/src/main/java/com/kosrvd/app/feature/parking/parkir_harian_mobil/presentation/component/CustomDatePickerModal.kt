package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.utils.toDayMonthAndYearFull
import com.kosrvd.app.core.presentation.utils.toDayMonthShortAndYear
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.TypeDateTime

@Composable
fun CustomDatePickerModal(
    typeDateTime: TypeDateTime,
    initialSelectedDateMillis: Long? = null,
    minDateMillis: Long? = null,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedDateMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return if (typeDateTime == TypeDateTime.WAKTU_AKHIR && minDateMillis != null) {
                    // Menonaktifkan tanggal sebelum minDateMillis di kalender UI
                    utcTimeMillis >= minDateMillis
                } else true
            }
        }
    )

    val selectedMillis = datePickerState.selectedDateMillis

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    selectedMillis?.let { onDateSelected(it) }
                },
                enabled = selectedMillis != null,
                shape = RoundedCornerShape(15.dp)
            ) {
                Text(text = stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        },
        shape = RoundedCornerShape(28.dp),
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Column(
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 8.dp)
                ) {
                    val titleText = if (typeDateTime == TypeDateTime.WAKTU_MULAI) {
                        "Pilih Tanggal Masuk"
                    } else {
                        "Pilih Tanggal Keluar"
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (typeDateTime == TypeDateTime.WAKTU_AKHIR && minDateMillis != null) {
                        val minDateStr = minDateMillis.toDayMonthAndYearFull()
                        Text(
                            text = "Minimal tanggal keluar: $minDateStr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            showModeToggle = false
        )
    }
}