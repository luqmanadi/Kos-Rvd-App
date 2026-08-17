package com.kosrvd.app.feature.billing.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme

enum class PaymentType {
    BANK_TRANSFER,
    CASH
}

@Composable
fun CustomPaymentTypeSelector(
    modifier: Modifier = Modifier,
    selectedType: PaymentType,
    onTypeSelected: (PaymentType) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer) // Light grey background like in image
            .padding(4.dp)
        ) {
        val maxWidth = maxWidth
        val tabWidth = maxWidth / 2
        
        // Animation for the selector position
        val indicatorOffset by animateDpAsState(
            targetValue = if (selectedType == PaymentType.BANK_TRANSFER) 0.dp else tabWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "IndicatorOffset"
        )

        // The animated background selector
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                // Use lambda offset for better performance when animating
                .width(tabWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary) // Dark teal background like in image
        )

        Row(modifier = Modifier.fillMaxSize()) {
            // Tab Bank Transfer
            PaymentTab(
                modifier = Modifier.weight(1f),
                text = "Bank Transfer",
                isSelected = selectedType == PaymentType.BANK_TRANSFER,
                onClick = { onTypeSelected(PaymentType.BANK_TRANSFER) }
            )

            // Tab Tunai
            PaymentTab(
                modifier = Modifier.weight(1f),
                text = "Tunai",
                isSelected = selectedType == PaymentType.CASH,
                onClick = { onTypeSelected(PaymentType.CASH) }
            )
        }
    }
}

@Composable
private fun PaymentTab(
    modifier: Modifier = Modifier,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val textColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary,
        animationSpec = tween(durationMillis = 300),
        label = "TextColor"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, // Keep it clean without ripple
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CustomPaymentTypeSelectorPreview() {
    KosRvdAppTheme {
        var selectedType by remember { mutableStateOf(PaymentType.BANK_TRANSFER) }
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            CustomPaymentTypeSelector(
                selectedType = selectedType,
                onTypeSelected = { selectedType = it }
            )
        }
    }
}
