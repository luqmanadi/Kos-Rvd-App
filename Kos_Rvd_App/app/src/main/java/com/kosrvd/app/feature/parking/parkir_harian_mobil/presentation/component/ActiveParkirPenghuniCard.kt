package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.Timestamp
import com.kosrvd.app.R
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.presentation.designsystem.component.line.DottedHorizontalLine
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.toDisplayDate
import com.kosrvd.app.core.presentation.utils.toFullIndonesianDateTime
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.ParkirHarianItemUi

@Composable
fun ActiveParkirPenghuniCard(
    item: ParkirHarianItemUi,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            width = 1.dp,
            brush = SolidColor(MaterialTheme.colorScheme.outlineVariant)
        ),
        onClick = { onClick(item.idParkirHarianMobil) }
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActiveParkingPenghuniCardHeader()
            InfoCarSections(
                brandNamaDanPlat = item.formattedNamaKendaraan,
                isSedangParkir = item.parkingStatus == Constant.SEDANG_PARKIR
            )
            DottedHorizontalLine(dashLengthDp = 3.dp, gapLengthDP = 2.dp, strokeColor = MaterialTheme.colorScheme.outlineVariant)
            ActiveParkingPenghuniCardMidContent(
                formattedStartDate = item.formattedStartDate,
                formattedCost = item.formattedCost,
                formattedDurasi = item.formattedDurasi
            )
            DottedHorizontalLine(dashLengthDp = 3.dp, gapLengthDP = 2.dp, strokeColor = MaterialTheme.colorScheme.outlineVariant)
            ActiveParkingPenghuniCardFooter()
        }
    }
}

@Composable
private fun ActiveParkingPenghuniCardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = stringResource(R.string.header_text_active_parking),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        StatusBadge(
            text = Constant.SEDANG_PARKIR,
            containerColor = Color(0xFFFFF3CD),
            contentColor = Color(0xFFB76E00)
        )
    }
}

@Composable
private fun ActiveParkingPenghuniCardMidContent(
    formattedStartDate: String,
    formattedCost: String,
    formattedDurasi: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Masuk: $formattedStartDate",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "(Durasi: $formattedDurasi)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "Estimasi Biaya",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = formattedCost,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ActiveParkingPenghuniCardFooter() {
    Row(Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.text_description_footer_active_parking),
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ActiveParkirPenghuniCardPreview() {
    val itemAdmin = ParkirHarianItemUi(
        idParkirHarianMobil = "",
        idPemakai = "",
        formattedNamaDanKamar = "Eko (Kamar 1)",
        formattedNamaKendaraan = "Daihatsu Xenia * F 1234 ABC",
        formattedStartDate = Timestamp.now().toDisplayDate(forceYear = true),
        formattedCompletionDate = null,
        formattedDurasi = "8 Jam",
        formattedCost = "Rp 90.000",
        parkingStatus = "Sedang Parkir",
        paymentStatus = "Belum Bayar",
        notesRejected = ""
    )

    KosRvdAppTheme {
        ActiveParkirPenghuniCard(item = itemAdmin, onClick = {}, modifier = Modifier.padding(16.dp))
    }


}