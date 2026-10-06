package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.core.presentation.designsystem.component.textfield.InputCalendarTextField
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme

@Composable
fun DateTimeInputRow(
    title: String,
    dateFormat: String,
    timeFormat: String,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDateError: Boolean = false,
    dateErrorMessage: String? = null,
    isTimeError: Boolean = false,
    timeErrorMessage: String? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InputCalendarTextField(
                modifier = Modifier.weight(1.5f),
                selectedText = dateFormat,
                trailIcon = Icons.Outlined.CalendarToday,
                isError = isDateError,
                messageError = dateErrorMessage,
                onActions = onDateClick
            )

            InputCalendarTextField(
                modifier = Modifier.weight(1.3f),
                selectedText = timeFormat,
                trailIcon = Icons.Outlined.Schedule,
                isError = isTimeError,
                messageError = timeErrorMessage,
                onActions = onTimeClick
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DateTimeInputRowPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            DateTimeInputRow(
                title = "Waktu Masuk",
                dateFormat = "Pilih Tanggal",
                timeFormat = "Pilih Jam",
                onDateClick = {},
                onTimeClick = {}
            )
        }
    }
}
