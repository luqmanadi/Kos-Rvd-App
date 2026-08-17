package com.kosrvd.app.feature.billing.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.toRupiahFormat

@Composable
fun CashPaymentInstructionCard(
    modifier: Modifier = Modifier,
    totalAmount: Long
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Payments,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, // Dark teal
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Instruksi Pembayaran Tunai",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Instructions
            InstructionItem(
                number = "1.",
                text = buildAnnotatedString {
                    append("Siapkan uang pas sebesar ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                        append(totalAmount.toRupiahFormat())
                    }
                    append(" untuk kelancaran transaksi.")
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            InstructionItem(
                number = "2.",
                text = buildAnnotatedString {
                    append("Temui admin kos di Kamar No. 2 atau area Lobby.")
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            InstructionItem(
                number = "3.",
                text = buildAnnotatedString {
                    append("Tunjukkan halaman ini atau sebutkan nama Anda kepada admin untuk verifikasi tagihan.")
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            InstructionItem(
                number = "4.",
                text = buildAnnotatedString {
                    append("Tunggu pembaruan status pembayaran di aplikasi setelah admin menerima dana Anda.")
                }
            )
        }
    }
}

@Composable
private fun InstructionItem(
    number: String,
    text: AnnotatedString
) {
    Row {
        Text(
            text = number,
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface // Charcoal gray
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 24.sp,
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CashPaymentInstructionCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            CashPaymentInstructionCard(totalAmount = 715500L)
        }
    }
}

// Helper to make preview work if Box is not imported
@Composable
private fun Box(modifier: Modifier, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        content()
    }
}
