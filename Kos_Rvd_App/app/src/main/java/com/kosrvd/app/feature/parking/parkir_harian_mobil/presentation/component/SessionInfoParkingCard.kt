package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kosrvd.app.R
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.presentation.designsystem.component.line.DottedHorizontalLine
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme

@Composable
fun SessionInfoParkingCard(
    startDate: String,
    completionDate: String?,
    duration: String,
    cost: String,
    parkingStatus: String,
    paymentStatus: String,
    notesRejected: String,
    modifier: Modifier = Modifier
) {
    val isRejected = parkingStatus == Constant.DITOLAK
    val isActive = parkingStatus == Constant.SEDANG_PARKIR
    val isFinished = parkingStatus == Constant.SELESAI_PARKIR
    val isPaid = paymentStatus == Constant.SUDAH_BAYAR

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder(enabled = true)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time Information Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TimeInfoItem(
                    label = if (isRejected) stringResource(R.string.submitted_time) else stringResource(R.string.enter_time),
                    time = startDate,
                    icon = Icons.Default.CalendarMonth
                )

                if (isFinished || isRejected) {
                    TimeInfoItem(
                        label = if (isRejected) stringResource(R.string.rejected_time) else stringResource(R.string.exit_time),
                        time = completionDate ?: "-",
                        icon = Icons.AutoMirrored.Filled.Logout
                    )
                }
            }

            // Divider
            DottedHorizontalLine(dashLengthDp = 6.dp, gapLengthDP = 6.dp, strokeColor = MaterialTheme.colorScheme.outline)

            if (isRejected) {
                // Rejection Reason Section
                RejectionReasonBox(reason = notesRejected)

                // Cost Section for Rejected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Biaya",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Rp0",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                // Duration Section
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.duration_parking),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = duration,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        lineHeight = 32.sp
                    )
                }

                // Cost Summary Section
                val costLabel = when {
                    isActive -> stringResource(R.string.current_cost_estimate)
                    isFinished && !isPaid -> stringResource(R.string.total_amount_payable)
                    else -> stringResource(R.string.total_cost_paid)
                }

                val costIcon = if (isPaid) Icons.Default.CheckCircle else Icons.Default.Payments

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = costLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = cost,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = costIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeInfoItem(
    label: String,
    time: String,
    icon: ImageVector
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = time,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RejectionReasonBox(reason: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.WarningAmber,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(24.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "ALASAN PENOLAKAN",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
            Text(
                text = reason,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionInfoParkingCardActivePreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SessionInfoParkingCard(
                startDate = "29 Juni 2026, 19:00 WIB",
                completionDate = null,
                duration = "1 Hari 14 Jam 20 Menit",
                cost = "Rp10.000",
                parkingStatus = Constant.SEDANG_PARKIR,
                paymentStatus = Constant.BELUM_BAYAR,
                notesRejected = ""
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionInfoParkingCardFinishedUnpaidPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SessionInfoParkingCard(
                startDate = "29 Juni 2026, 19:00 WIB",
                completionDate = "29 Juni 2026, 21:20 WIB",
                duration = "14 Jam 20 Menit",
                cost = "Rp10.000",
                parkingStatus = Constant.SELESAI_PARKIR,
                paymentStatus = Constant.BELUM_BAYAR,
                notesRejected = ""
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionInfoParkingCardFinishedPaidPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SessionInfoParkingCard(
                startDate = "29 Juni 2026, 19:00 WIB",
                completionDate = "29 Juni 2026, 21:20 WIB",
                duration = "14 Jam 20 Menit",
                cost = "Rp10.000",
                parkingStatus = Constant.SELESAI_PARKIR,
                paymentStatus = Constant.SUDAH_BAYAR,
                notesRejected = ""
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionInfoParkingCardRejectedPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SessionInfoParkingCard(
                startDate = "29 Juni 2026, 19:00 WIB",
                completionDate = "29 Juni 2026, 21:20 WIB",
                duration = "",
                cost = "Rp0",
                parkingStatus = Constant.DITOLAK,
                paymentStatus = Constant.TIDAK_BERLAKU,
                notesRejected = "Pengajuan ditolak otomatis oleh sistem karena kuota zona parkir telah penuh."
            )
        }
    }
}
