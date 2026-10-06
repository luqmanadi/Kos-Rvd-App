package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kosrvd.app.core.data.constant.Constant

@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Normal,
    style: TextStyle = MaterialTheme.typography.labelLarge
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(contentColor)
            )
            Text(
                text = text,
                style = style,
                color = contentColor,
                fontWeight = fontWeight
            )
        }
    }
}

@Composable
fun ParkingStatusBadge(
    modifier: Modifier = Modifier,
    status: String,
    fontWeight: FontWeight = FontWeight.Normal,
    style: TextStyle = MaterialTheme.typography.labelLarge,
) {
    val (text, containerColor, contentColor) = when (status) {
        Constant.SEDANG_PARKIR -> Triple("Sedang Parkir", Color(0xFFFFF3CD), Color(0xFFB76E00)) // Kuning/Oranye Soft
        Constant.SELESAI_PARKIR -> Triple("Selesai Parkir", Color(0xFFEFF5F6), Color(0xFF4A4A4A)) // Abu-abu Soft
        Constant.DITOLAK -> Triple("Ditolak", Color(0xFFFCE8E6), Color(0xFFC5221F)) // Merah Soft
        else -> Triple(status, Color.LightGray, Color.DarkGray)
    }

    StatusBadge(
        text = text,
        containerColor = containerColor,
        contentColor = contentColor,
        style = style,
        modifier = modifier,
        fontWeight = fontWeight
    )
}

@Composable
fun PaymentStatusBadge(
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    status: String,
    fontWeight: FontWeight = FontWeight.Normal
) {
    val (text, containerColor, contentColor) = when (status) {
        Constant.BELUM_BAYAR -> Triple("Belum Bayar", Color(0xFFFCE8E6), Color(0xFFC5221F)) // Merah Soft
        Constant.SUDAH_BAYAR -> Triple("Sudah Bayar", Color(0xEFE6F4EA), Color(0xFF137333)) // Hijau Soft
        Constant.TIDAK_BERLAKU -> Triple("Tidak Berlaku", Color(0xFFEFF5F6), Color(0xFF5F6368)) // Abu Soft
        else -> Triple(status, Color.LightGray, Color.DarkGray)
    }

    StatusBadge(
        text = text,
        containerColor = containerColor,
        contentColor = contentColor,
        modifier = modifier,
        style = style,
        fontWeight = fontWeight
    )
}


@Composable
fun StatusBadgeRow(
    parkingStatus: String,
    paymentStatus: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ParkingStatusBadge(status = parkingStatus)
        PaymentStatusBadge(status = paymentStatus)
    }
}