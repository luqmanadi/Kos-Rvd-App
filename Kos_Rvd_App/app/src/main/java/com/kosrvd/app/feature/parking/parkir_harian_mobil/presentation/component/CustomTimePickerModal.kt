package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.utils.formatTimeWib
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.TypeDateTime

@Composable
fun CustomTimePickerModal(
    typeDateTime: TypeDateTime,
    initialHour: Int = 8,
    initialMinute: Int = 0,
    minHour: Int? = null, // Diisi jika WAKTU_AKHIR & hari yang sama dengan WAKTU_MULAI
    minMinute: Int? = null,
    onDismiss: () -> Unit,
    onTimeSelected: (hour: Int, minute: Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    // 1. Kalkulasi Menit Presisi
    val selectedTotalMinutes = timePickerState.hour * 60 + timePickerState.minute
    val minTotalMinutes = if (minHour != null && minMinute != null) {
        minHour * 60 + minMinute
    } else null

    // 2. Kondisi Invalid Waktu Selesai
    val isTimeInvalid = if (typeDateTime == TypeDateTime.WAKTU_AKHIR && minTotalMinutes != null) {
        selectedTotalMinutes <= minTotalMinutes
    } else false

    TimePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    if (!isTimeInvalid) {
                        onTimeSelected(timePickerState.hour, timePickerState.minute)
                    }
                },
                enabled = !isTimeInvalid,
                shape = RoundedCornerShape(15.dp)
            ) {
                Text(text = stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Teks Peringatan Dinamis
            val formattedMinTime = formatTimeWib(hour = minHour, minute = minMinute)

            val warningText = when (typeDateTime) {
                TypeDateTime.WAKTU_AKHIR if isTimeInvalid -> {
                    "Waktu keluar harus lebih dari $formattedMinTime!"
                }
                TypeDateTime.WAKTU_AKHIR if minTotalMinutes != null -> {
                    "Minimal waktu keluar setelah $formattedMinTime"
                }
                TypeDateTime.WAKTU_MULAI -> "Pilih waktu masuk parkir"
                else -> "Pilih waktu keluar parkir"
            }

            Text(
                text = warningText,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isTimeInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            TimePicker(state = timePickerState)
        }
    }
}