package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.presentation.designsystem.component.line.DottedHorizontalLine
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.models.ParkirHarianItemUi

@Composable
fun HistoryParkirPenghuniCard(
    item: ParkirHarianItemUi,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDitolak = item.parkingStatus == Constant.DITOLAK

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
            HistotyPenghuniCardHeader(brandNamaDanPlat = item.formattedNamaKendaraan)
            StatusBadgeRow(
                parkingStatus = item.parkingStatus,
                paymentStatus = item.paymentStatus,
            )
            if (isDitolak){
                RejectedBanner(reason = item.notesRejected)
            }
            DottedHorizontalLine(dashLengthDp = 3.dp, gapLengthDP = 2.dp, strokeColor = MaterialTheme.colorScheme.outlineVariant)
            HistoryPenghuniCardFooter(
                formattedStartDate = item.formattedStartDate,
                formattedCompletionDate = item.formattedCompletionDate ?: "",
                formattedCost = item.formattedCost,
                statusParking = item.parkingStatus,
                paymentStatus = item.paymentStatus,
                duration = item.formattedDurasi
            )
        }
    }
}

@Composable
private fun HistotyPenghuniCardHeader(
    brandNamaDanPlat: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = brandNamaDanPlat, style = MaterialTheme.typography.titleMedium)
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline
        )
    }
}

@Composable
private fun HistoryPenghuniCardFooter(
    formattedStartDate: String,
    formattedCompletionDate: String,
    formattedCost: String,
    statusParking: String,
    paymentStatus: String,
    duration: String
) {
    val textTimeLeft = when (statusParking) {
        Constant.SELESAI_PARKIR if paymentStatus == Constant.BELUM_BAYAR -> "Durasi: $duration"
        Constant.SELESAI_PARKIR -> "$formattedCompletionDate ($duration)"
        Constant.DITOLAK -> formattedStartDate
        else -> ""
    }

    val isAddTotal = statusParking == Constant.SELESAI_PARKIR && paymentStatus == Constant.BELUM_BAYAR

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(text = textTimeLeft, style = MaterialTheme.typography.bodySmall)
        Column(horizontalAlignment = Alignment.End) {
            if (isAddTotal) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(text = formattedCost, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryParkirPenghuniCardPreview() {
    KosRvdAppTheme {
        val itemAdmin = ParkirHarianItemUi(
            idParkirHarianMobil = "",
            idPemakai = "",
            formattedNamaDanKamar = "Eko (Kamar 1)",
            formattedNamaKendaraan = "Daihatsu Xenia * F 1234 ABC",
            formattedStartDate = "28 Agu, 19:00 WIB",
            formattedCompletionDate = null,
            formattedDurasi = "8 Jam",
            formattedCost = "Rp 90.000",
            parkingStatus = "Selesai Parkir",
            paymentStatus = "Sudah Bayar",
            notesRejected = ""
        )
        HistoryParkirPenghuniCard(item = itemAdmin, onClick = {}, modifier = Modifier.padding(16.dp))
    }
}