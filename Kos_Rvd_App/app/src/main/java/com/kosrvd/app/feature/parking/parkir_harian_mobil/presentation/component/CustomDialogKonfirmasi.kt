package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kosrvd.app.R
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionOutlineButton
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme

@Composable
fun DialogKonfirmasiKeluarkanMobil(
    formattedCost: String,
    namaPemakai: String,
    formattedKamarPemakai: String,
    numberPlate: String,
    carBrand: String,
    carName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isLoadingButton: Boolean = false,
    buttonCancelEnabled: Boolean = true,
    parkingStatus: String
) {
    ParkingConfirmationDialogBase(
        modifier = modifier,
        title = stringResource(R.string.title_dialog_keluarkan_mobil),
        description = stringResource(R.string.desc_dialog_keluarkan_mobil),
        headerIcon = Icons.Filled.DirectionsCar,
        statusRow1Icon = Icons.AutoMirrored.Outlined.ReceiptLong,
        statusRow1IconTint = MaterialTheme.colorScheme.error,
        statusRow1Prefix = stringResource(R.string.bullet_keluarkan_mobil_1_prefix),
        statusRow1Highlight = stringResource(R.string.bullet_keluarkan_mobil_1_highlight),
        statusRow1HighlightColor = MaterialTheme.colorScheme.error,
        statusRow1Suffix = stringResource(R.string.bullet_keluarkan_mobil_1_suffix, formattedCost),
        confirmButtonText = stringResource(R.string.confirm_keluarkan_mobil),
        namaPemakai = namaPemakai,
        formattedKamarPemakai = formattedKamarPemakai,
        numberPlate = numberPlate,
        carBrand = carBrand,
        carName = carName,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isLoadingButton = isLoadingButton,
        buttonCancelEnabled = buttonCancelEnabled,
        parkingStatus = parkingStatus
    )
}

@Composable
fun DialogKonfirmasiSudahBayar(
    formattedCost: String,
    namaPemakai: String,
    formattedKamarPemakai: String,
    numberPlate: String,
    carBrand: String,
    carName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isLoadingButton: Boolean = false,
    buttonCancelEnabled: Boolean = true,
    parkingStatus: String
) {
    val description = if (parkingStatus == Constant.SEDANG_PARKIR) {
        stringResource(R.string.desc_dialog_konfirmasi_sudah_bayar_sedang_parkir)
    } else {
        stringResource(R.string.desc_dialog_konfirmasi_sudah_bayar_selesai_parkir)
    }
    ParkingConfirmationDialogBase(
        modifier = modifier,
        title = stringResource(R.string.title_dialog_konfirmasi_sudah_bayar),
        description = description,
        headerIcon = Icons.Filled.Verified,
        statusRow1Icon = Icons.Outlined.Payments,
        statusRow1IconTint = MaterialTheme.colorScheme.primary,
        statusRow1Prefix = stringResource(R.string.bullet_konfirmasi_sudah_bayar_1_prefix),
        statusRow1Highlight = stringResource(R.string.bullet_konfirmasi_sudah_bayar_1_highlight),
        statusRow1HighlightColor = MaterialTheme.colorScheme.primary,
        statusRow1Suffix = stringResource(R.string.bullet_konfirmasi_sudah_bayar_1_suffix, formattedCost),
        confirmButtonText = stringResource(R.string.confirm_sudah_bayar),
        namaPemakai = namaPemakai,
        formattedKamarPemakai = formattedKamarPemakai,
        numberPlate = numberPlate,
        carBrand = carBrand,
        carName = carName,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isLoadingButton = isLoadingButton,
        buttonCancelEnabled = buttonCancelEnabled,
        parkingStatus = parkingStatus
    )
}


@Composable
fun LocationExplanationDialog(
    modifier: Modifier = Modifier,
    maxRadius: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val annotatedRow1 = buildAnnotatedString {
        append(stringResource(R.string.bullet_location_1_prefix))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
            append(stringResource(R.string.bullet_location_1_highlight))
        }
        append(stringResource(R.string.bullet_location_1_suffix, maxRadius))
    }

    val annotatedRow2 = buildAnnotatedString {
        append(stringResource(R.string.bullet_location_2_prefix))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)) {
            append(stringResource(R.string.bullet_location_2_highlight, maxRadius))
        }
        append(stringResource(R.string.bullet_location_2_suffix))
    }

    val annotatedRow3 = buildAnnotatedString {
        append(stringResource(R.string.bullet_location_3_prefix))
        append(" ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
            append(stringResource(R.string.bullet_location_3_highlight))
        }
        append(" ")
        append(stringResource(R.string.bullet_location_3_suffix))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true
        )
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = stringResource(R.string.title_dialog_location_explanation),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                Text(
                    text = stringResource(R.string.desc_dialog_location_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Status Info Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BulletInfoRow(
                            icon = Icons.Outlined.PinDrop,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = annotatedRow1
                        )
                        BulletInfoRow(
                            icon = Icons.Outlined.Radar,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = annotatedRow2
                        )
                        BulletInfoRow(
                            icon = Icons.Filled.VerifiedUser,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = annotatedRow3
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionOutlineButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                        text = stringResource(R.string.cancel),
                        shape = RoundedCornerShape(24.dp),
                        height = 48.dp
                    )
                    ActionButton(
                        modifier = Modifier.weight(1f),
                        onClick = onConfirm,
                        text = stringResource(R.string.permission_granted),
                        shape = RoundedCornerShape(24.dp),
                        height = 48.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ParkingConfirmationDialogBase(
    parkingStatus: String,
    title: String,
    description: String,
    headerIcon: ImageVector,
    statusRow1Icon: ImageVector,
    statusRow1IconTint: Color,
    statusRow1Prefix: String,
    statusRow1Highlight: String,
    statusRow1HighlightColor: Color,
    statusRow1Suffix: String,
    confirmButtonText: String,
    namaPemakai: String,
    formattedKamarPemakai: String,
    numberPlate: String,
    carBrand: String,
    carName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isLoadingButton: Boolean = false,
    buttonCancelEnabled: Boolean = true
) {
    val annotatedRow1 = buildAnnotatedString {
        append(statusRow1Prefix)
        append(" ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = statusRow1HighlightColor)) {
            append(statusRow1Highlight)
        }
        append(" ")
        append(statusRow1Suffix)
    }

    val annotatedRow2 = buildAnnotatedString {
        append(stringResource(R.string.bullet_common_2_prefix))
        append(" ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
            append(stringResource(R.string.bullet_common_2_highlight))
        }
        append(" ")
        append(stringResource(R.string.bullet_common_2_suffix))
    }

    val annotatedRow3 = buildAnnotatedString {
        append(stringResource(R.string.bullet_common_3_prefix))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)) {
            append(stringResource(R.string.bullet_common_3_highlight))
        }
        append(stringResource(R.string.bullet_common_3_suffix))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true
        )
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = headerIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Status Info Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BulletInfoRow(
                            icon = statusRow1Icon,
                            iconTint = statusRow1IconTint,
                            text = annotatedRow1
                        )
                        if (parkingStatus != Constant.SELESAI_PARKIR){
                            BulletInfoRow(
                                icon = Icons.Outlined.EventAvailable,
                                iconTint = MaterialTheme.colorScheme.primary,
                                text = annotatedRow2
                            )
                            BulletInfoRow(
                                icon = Icons.Filled.LocalParking,
                                iconTint = MaterialTheme.colorScheme.primary,
                                text = annotatedRow3
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Vehicle & User Info Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$carBrand $carName • $numberPlate",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$namaPemakai ($formattedKamarPemakai)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionOutlineButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                        text = stringResource(R.string.cancel),
                        shape = RoundedCornerShape(24.dp),
                        height = 48.dp,
                        enabled = buttonCancelEnabled && !isLoadingButton
                    )
                    ActionButton(
                        modifier = Modifier.weight(1f),
                        onClick = onConfirm,
                        text = confirmButtonText,
                        shape = RoundedCornerShape(24.dp),
                        height = 48.dp,
                        isLoading = isLoadingButton,
                        enabled = buttonCancelEnabled
                    )
                }
            }
        }
    }
}

@Composable
private fun BulletInfoRow(
    icon: ImageVector,
    iconTint: Color,
    text: AnnotatedString,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DialogKonfirmasiKeluarkanMobilPreview() {
    KosRvdAppTheme {
        DialogKonfirmasiKeluarkanMobil(
            formattedCost = "Rp10.000",
            namaPemakai = "Budi Santoso",
            formattedKamarPemakai = "Kamar 1",
            numberPlate = "H 1234 AB",
            carBrand = "Toyota",
            carName = "Avanza",
            onConfirm = {},
            onDismiss = {},
            parkingStatus = Constant.SEDANG_PARKIR
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DialogKonfirmasiSudahBayarPreview() {
    KosRvdAppTheme {
        DialogKonfirmasiSudahBayar(
            formattedCost = "Rp10.000",
            namaPemakai = "Budi Santoso",
            formattedKamarPemakai = "Kamar 1",
            numberPlate = "H 1234 AB",
            carBrand = "Toyota",
            carName = "Avanza",
            onConfirm = {},
            onDismiss = {},
            parkingStatus = Constant.SELESAI_PARKIR
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DialogLocationExplanationPreview() {
    KosRvdAppTheme {
        LocationExplanationDialog(
            maxRadius = 100,
            onConfirm = {},
            onDismiss = {}
        )
    }
}
