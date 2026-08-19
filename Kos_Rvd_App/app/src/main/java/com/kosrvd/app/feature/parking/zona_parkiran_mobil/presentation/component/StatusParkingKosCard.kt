package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran

@Composable
fun StatusParkingKosCard(
    zonaParkiran: ZonaParkiran,
    modifier: Modifier = Modifier,
) {
    val harianColor = Color(0xFF3B82F6)
    val tamuColor = Color(0xFFF97316)
    val bulananColor = MaterialTheme.colorScheme.primary
    val kosongColor = MaterialTheme.colorScheme.surfaceContainerHighest

    val isFull = zonaParkiran.isPenuh
    val kosongCount = zonaParkiran.slotTersedia
    val totalSlot = zonaParkiran.capacity
    val percentTerisi = zonaParkiran.percentageTerisi

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            width = 1.dp,
            brush = SolidColor(MaterialTheme.colorScheme.outlineVariant)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // Header: Title and Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.status_parking_kos).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isFull) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.height(32.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isFull) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimary)
                        )
                        Text(
                            text = if (isFull) stringResource(R.string.full).uppercase() else stringResource(R.string.available).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isFull) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(kosongColor),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (zonaParkiran.slotDipakaiParkirBulanan > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(zonaParkiran.slotDipakaiParkirBulanan.toFloat())
                            .background(bulananColor)
                    )
                }
                if (zonaParkiran.slotDipakaiParkirHarian > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(zonaParkiran.slotDipakaiParkirHarian.toFloat())
                            .background(harianColor)
                    )
                }
                if (zonaParkiran.slotDipakaiOlehTamuHomestay > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(zonaParkiran.slotDipakaiOlehTamuHomestay.toFloat())
                            .background(tamuColor)
                    )
                }
                if (zonaParkiran.slotTersedia > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(zonaParkiran.slotTersedia.toFloat())
                            .background(kosongColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Summary Text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.sisa_slot_format, kosongCount, totalSlot),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.persen_terisi_format, percentTerisi),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isFull) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            // Details Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatusDetailItem(
                        modifier = Modifier.weight(1f),
                        dotColor = bulananColor,
                        label = stringResource(R.string.bulanan),
                        value = stringResource(R.string.mobil_format, zonaParkiran.slotDipakaiParkirBulanan)
                    )
                    StatusDetailItem(
                        modifier = Modifier.weight(1f),
                        dotColor = harianColor,
                        label = stringResource(R.string.harian),
                        value = stringResource(R.string.mobil_format, zonaParkiran.slotDipakaiParkirHarian)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatusDetailItem(
                        modifier = Modifier.weight(1f),
                        dotColor = tamuColor,
                        label = stringResource(R.string.tamu),
                        value = stringResource(R.string.mobil_format, zonaParkiran.slotDipakaiOlehTamuHomestay)
                    )
                    StatusDetailItem(
                        modifier = Modifier.weight(1f),
                        dotColor = kosongColor,
                        label = stringResource(R.string.kosong),
                        value = stringResource(R.string.slot_format, zonaParkiran.slotTersedia)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusDetailItem(
    dotColor: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatusParkingKosCardFullPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            StatusParkingKosCard(
                zonaParkiran = ZonaParkiran(
                    idZonaParkir = "1",
                    monthlyFee = 100000,
                    dailyCosts = 10000,
                    capacity = 4,
                    slotDipakaiParkirBulanan = 1,
                    slotDipakaiParkirHarian = 1,
                    slotDipakaiOlehTamuHomestay = 2
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatusParkingKosCardAvailablePreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            StatusParkingKosCard(
                zonaParkiran = ZonaParkiran(
                    idZonaParkir = "1",
                    monthlyFee = 100000,
                    dailyCosts = 10000,
                    capacity = 4,
                    slotDipakaiParkirBulanan = 1,
                    slotDipakaiParkirHarian = 1,
                    slotDipakaiOlehTamuHomestay = 1
                )
            )
        }
    }
}
