package com.kosrvd.app.feature.parking.zona_parkiran_mobil.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme

@Composable
fun SlotDipakaiOlehTamuCard(
    tempSlotTamu: Int,
    onIncreaseSlotTamu: () -> Unit,
    onDecreaseSlotTamu: () -> Unit,
    saveChangesSlotTamu: () -> Unit,
    isIncreaseButtonEnabled: Boolean,
    isDecreaseButtonEnabled: Boolean,
    isSaveButtonEnabled: Boolean,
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
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector =  Icons.Filled.Garage,
                    contentDescription = "Mobil",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(8.dp)
                        .align(Alignment.Top)
                )
                Spacer(Modifier.width(16.dp))
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.title_card_slot_usage_foreign),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.description_card_slot_usage_foreign),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedIconButton(
                        onClick = onDecreaseSlotTamu,
                        modifier = Modifier.size(50.dp),
                        enabled = isDecreaseButtonEnabled,
                        shape = CircleShape
                    ){
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Kurang"
                        )
                    }
                    Text(
                        text = stringResource(R.string.slot_dipakai_tamu, tempSlotTamu),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedIconButton(
                        onClick = onIncreaseSlotTamu,
                        modifier = Modifier.size(50.dp),
                        enabled = isIncreaseButtonEnabled,
                        shape = CircleShape
                    ){
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tammbah"
                        )
                    }
                }
            }

            ActionButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = saveChangesSlotTamu,
                text = stringResource(R.string.save_change_slot_foreign),
                shape = RoundedCornerShape(12.dp),
                height = 45.dp,
                enabled = isSaveButtonEnabled,
                disableContainerColor = if (isSaveButtonEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                disableContentColor = if (isSaveButtonEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SlotDipakaiOlehTamuCardEnabledPreview() {
    KosRvdAppTheme {
        SlotDipakaiOlehTamuCard(
            tempSlotTamu = 0,
            onIncreaseSlotTamu = {  },
            onDecreaseSlotTamu = {  },
            saveChangesSlotTamu = {},
            isIncreaseButtonEnabled = false,
            isDecreaseButtonEnabled = true,
            isSaveButtonEnabled = true,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SlotDipakaiOlehTamuCardDisablePreview() {
    KosRvdAppTheme {
        SlotDipakaiOlehTamuCard(
            tempSlotTamu = 0,
            onIncreaseSlotTamu = {  },
            onDecreaseSlotTamu = {  },
            saveChangesSlotTamu = {},
            isIncreaseButtonEnabled = false,
            isDecreaseButtonEnabled = false,
            isSaveButtonEnabled = false,
            modifier = Modifier.padding(16.dp)
        )
    }
}