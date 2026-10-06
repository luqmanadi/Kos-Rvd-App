package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ConditionParkingCar

@Composable
fun ConditionParkingSegmentedButton(
    selectedStatus: ConditionParkingCar?,
    onStatusSelected: (ConditionParkingCar) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.condition_parking_car).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isParkedSelected = selectedStatus == ConditionParkingCar.CAR_PARKED
                val isExitSelected = selectedStatus == ConditionParkingCar.CAR_EXIT

                // Animated Colors
                val parkedBgColor by animateColorAsState(
                    targetValue = if (isParkedSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                    animationSpec = tween(durationMillis = 250),
                    label = "ParkedBgColorAnimation"
                )

                val parkedTextColor by animateColorAsState(
                    targetValue = if (isParkedSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    animationSpec = tween(durationMillis = 250),
                    label = "ParkedTextColorAnimation"
                )

                val exitBgColor by animateColorAsState(
                    targetValue = if (isExitSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                    animationSpec = tween(durationMillis = 250),
                    label = "ExitBgColorAnimation"
                )

                val exitTextColor by animateColorAsState(
                    targetValue = if (isExitSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    animationSpec = tween(durationMillis = 250),
                    label = "ExitTextColorAnimation"
                )

                // Half 1: Mobil Masih Parkir
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                        .background(parkedBgColor)
                        .clickable { onStatusSelected(ConditionParkingCar.CAR_PARKED) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AnimatedVisibility(
                            visible = isParkedSelected,
                            enter = fadeIn(tween(200)) + expandHorizontally(tween(250)),
                            exit = fadeOut(tween(200)) + shrinkHorizontally(tween(250))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = parkedTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                        }
                        Text(
                            text = stringResource(R.string.the_car_is_still_parked),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = parkedTextColor
                        )
                    }
                }

                // Middle Divider
                VerticalDivider(
                    modifier = Modifier.height(48.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Half 2: Mobil Sudah Keluar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
                        .background(exitBgColor)
                        .clickable { onStatusSelected(ConditionParkingCar.CAR_EXIT) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AnimatedVisibility(
                            visible = isExitSelected,
                            enter = fadeIn(tween(200)) + expandHorizontally(tween(250)),
                            exit = fadeOut(tween(200)) + shrinkHorizontally(tween(250))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = exitTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                        }
                        Text(
                            text = stringResource(R.string.the_car_has_already_left),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = exitTextColor
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConditionParkingSegmentedButtonPreview() {
    KosRvdAppTheme {
        var selectedStatus by remember { mutableStateOf<ConditionParkingCar?>(null) }
        Box(modifier = Modifier.padding(16.dp)) {
            ConditionParkingSegmentedButton(
                selectedStatus = selectedStatus,
                onStatusSelected = {
                    selectedStatus = it
                }
            )
        }
    }
}
