package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.RotateRight
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionDangerButton
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.check_in_or_catat_parkir_harian_mobil.LocationBannerState
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.check_in_or_catat_parkir_harian_mobil.TypeLocationBannerError
import java.util.Locale

@Composable
fun LocationStatusCard(
    maxRadiusMeters: Int,
    state: LocationBannerState,
    onGrantPermissionClick: () -> Unit,
    onEnableGpsClick: () -> Unit,
    onRetryClick: (TypeLocationBannerError) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        label = "LocationStatusCardAnimation"
    ) { bannerState ->
        when (bannerState) {
            LocationBannerState.PermissionDenied -> {
                LocationPermissionDeniedCard(
                    onGrantPermissionClick = onGrantPermissionClick
                )
            }

            LocationBannerState.GpsDisabled -> {
                GpsDisabledCard(
                    onEnableGpsClick = onEnableGpsClick
                )
            }

            LocationBannerState.BothDisabled -> {
                BothDisabledCard(
                    onGrantPermissionClick = onGrantPermissionClick,
                    onEnableGpsClick = onEnableGpsClick
                )
            }

            is LocationBannerState.InsideRadius -> {
                InsideRadiusCard(
                    distanceMeters = bannerState.distanceMeters,
                    accuracyMeters = bannerState.accuracyMeters,
                    maxRadiusMeters = maxRadiusMeters
                )
            }

            is LocationBannerState.OutsideRadius -> {
                OutsideRadiusCard(
                    distanceMeters = bannerState.distanceMeters,
                    accuracyMeters = bannerState.accuracyMeters,
                    maxRadiusMeters = maxRadiusMeters
                )
            }

            LocationBannerState.CheckingLocation -> {
                CheckingLocationCard(
                    maxRadiusMeters = maxRadiusMeters
                )
            }

            LocationBannerState.CheckingPermissionAndGPS -> {
                CheckingPermissionAndGpsCard(
                    maxRadiusMeters = maxRadiusMeters
                )
            }

            is LocationBannerState.Error -> {
                LocationErrorCard(
                    message = bannerState.message,
                    typeError = bannerState.typeError,
                    maxRadiusMeters = maxRadiusMeters,
                    onRetryClick = onRetryClick
                )
            }

            LocationBannerState.Hidden -> {
                Spacer(modifier = Modifier.height(0.dp))
            }
        }
    }
}

// 1. Permission Denied Card (Gambar 1)
@Composable
private fun LocationPermissionDeniedCard(
    onGrantPermissionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF0F0)
        ),
        border = BorderStroke(1.dp, Color(0xFFFFDAD6))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDAD6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GpsOff,
                        contentDescription = null,
                        tint = Color(0xFFBA1A1A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.location_permission_not_granted),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TagBadge(
                        text = stringResource(R.string.badge_app_permission),
                        backgroundColor = Color(0xFFFFDAD6),
                        textColor = Color(0xFF93000A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.desc_location_permission_not_granted),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            ActionButton(
                text = stringResource(R.string.grant_permission),
                onClick = onGrantPermissionClick,
                shape = RoundedCornerShape(24.dp),
                height = 42.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// 2. GPS Disabled Card (Gambar 2)
@Composable
private fun GpsDisabledCard(
    onEnableGpsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF0F4F6)
        ),
        border = BorderStroke(1.dp, Color(0xFFCDE7ED))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6F797B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GpsOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.device_gps_not_active),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TagBadge(
                        text = stringResource(R.string.badge_device),
                        backgroundColor = Color(0xFFCDE7ED),
                        textColor = Color(0xFF334A50)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.desc_device_gps_not_active),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            ActionButton(
                text = stringResource(R.string.activate_gps),
                onClick = onEnableGpsClick,
                shape = RoundedCornerShape(24.dp),
                height = 42.dp,
                modifier = Modifier.fillMaxWidth(),
                disableContainerColor = MaterialTheme.colorScheme.primaryContainer,
                disableContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

// 3. Both Disabled Card
@Composable
private fun BothDisabledCard(
    onGrantPermissionClick: () -> Unit,
    onEnableGpsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF0F0)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDAD6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GpsOff,
                        contentDescription = null,
                        tint = Color(0xFFBA1A1A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.permission_and_gps_not_active),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TagBadge(
                        text = stringResource(R.string.badge_app_and_device),
                        backgroundColor = Color(0xFFFFDAD6),
                        textColor = Color(0xFF93000A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.desc_permission_and_gps_not_active),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                ActionButton(
                    text = stringResource(R.string.grant_permission_short),
                    onClick = onGrantPermissionClick,
                    shape = RoundedCornerShape(24.dp),
                    height = 42.dp
                )
                ActionButton(
                    text = stringResource(R.string.activate_gps_short),
                    onClick = onEnableGpsClick,
                    shape = RoundedCornerShape(24.dp),
                    height = 42.dp
                )
            }
        }
    }
}

// 4. Inside Radius Card (Gambar 3)
@Composable
private fun InsideRadiusCard(
    distanceMeters: Int,
    accuracyMeters: Int,
    maxRadiusMeters: Int,
    modifier: Modifier = Modifier
) {
    val formattedDistance = formatDistance(distanceMeters)

    val descAnnotated = buildAnnotatedString {
        append("GPS aktif. Posisi Anda terdeteksi berada di area parkir Kos RVD (")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF004E5A))) {
            append(formattedDistance)
        }
        append(" dari titik parkir, radius maks. $maxRadiusMeters m).")
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEBF8FA)
        ),
        border = BorderStroke(1.dp, Color(0xFFCDE7ED))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCDE7ED)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CenterFocusStrong,
                        contentDescription = null,
                        tint = Color(0xFF004E5A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.location_inside_radius),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF004E5A)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TagBadge(
                        text = stringResource(R.string.badge_current_location),
                        backgroundColor = Color(0xFFDCE7E9),
                        textColor = Color(0xFF004E5A),
                        showDot = true,
                        dotColor = Color(0xFF006877)
                    )
                }

                TagBadge(
                    text = stringResource(R.string.badge_verified),
                    backgroundColor = Color(0xFFCDE7ED),
                    textColor = Color(0xFF004E5A)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = descAnnotated,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Stats
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.NearMe,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(R.string.label_distance)}: ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF004E5A))) {
                                    append(formattedDistance)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(text = "•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.GpsFixed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(R.string.label_accuracy)}: ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                    append("±$accuracyMeters m")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("${stringResource(R.string.label_radius_limit)}: ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                append("$maxRadiusMeters m")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// 5. Outside Radius Card (Gambar 4)
@Composable
private fun OutsideRadiusCard(
    distanceMeters: Int,
    accuracyMeters: Int,
    maxRadiusMeters: Int,
    modifier: Modifier = Modifier
) {
    val formattedDistance = formatDistance(distanceMeters)

    val descAnnotated = buildAnnotatedString {
        append("GPS aktif. Posisi Anda terdeteksi berada di luar jangkauan area Kos RVD (")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A))) {
            append(formattedDistance)
        }
        append(" dari titik parkir, radius maks. $maxRadiusMeters m)")
        append(stringResource(R.string.desc_outside_radius_suffix))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF0F0)
        ),
        border = BorderStroke(1.dp, Color(0xFFFFDAD6))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDAD6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOff,
                        contentDescription = null,
                        tint = Color(0xFFBA1A1A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.location_outside_radius),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF93000A)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TagBadge(
                        text = stringResource(R.string.badge_current_location),
                        backgroundColor = Color(0xFFFFDAD6),
                        textColor = Color(0xFF93000A),
                        showDot = true,
                        dotColor = Color(0xFFBA1A1A)
                    )
                }

                TagBadge(
                    text = stringResource(R.string.badge_outside_radius),
                    backgroundColor = Color(0xFFFFDAD6),
                    textColor = Color(0xFF93000A)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = descAnnotated,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFFFCDD2))
            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Stats
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.NearMe,
                            contentDescription = null,
                            tint = Color(0xFFBA1A1A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(R.string.label_distance)}: ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A))) {
                                    append(formattedDistance)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(text = "•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.GpsFixed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(R.string.label_accuracy)}: ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                    append("±$accuracyMeters m")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("${stringResource(R.string.label_radius_limit)}: ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                append("$maxRadiusMeters m")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// 6. Checking Location Card (Gambar 5)
@Composable
private fun CheckingLocationCard(
    maxRadiusMeters: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEBF8FA)
        ),
        border = BorderStroke(1.dp, Color(0xFFCDE7ED))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCDE7ED)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        tint = Color(0xFF004E5A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.checking_location_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF004E5A)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TagBadge(
                        text = stringResource(R.string.badge_current_location),
                        backgroundColor = Color(0xFFDCE7E9),
                        textColor = Color(0xFF004E5A),
                        showDot = true,
                        dotColor = Color(0xFF006877)
                    )
                }

                TagBadge(
                    text = stringResource(R.string.badge_checking),
                    backgroundColor = Color(0xFFE0E8EA),
                    textColor = Color(0xFF3F484B)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.desc_checking_location),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Stats
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.RotateRight,
                            contentDescription = null,
                            tint = Color(0xFF004E5A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(R.string.label_distance)}: ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF004E5A))) {
                                    append(stringResource(R.string.calculating))
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(text = "•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.GpsFixed,
                            contentDescription = null,
                            tint = Color(0xFF004E5A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("GPS: ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF004E5A))) {
                                    append(stringResource(R.string.connecting))
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("${stringResource(R.string.label_radius_limit)}: ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                append("$maxRadiusMeters m")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// 7. Checking Permission and GPS Card (Gambar 8)
@Composable
private fun CheckingPermissionAndGpsCard(
    maxRadiusMeters: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEBF8FA)
        ),
        border = BorderStroke(1.dp, Color(0xFFCDE7ED))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCDE7ED)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = Color(0xFF004E5A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.checking_permission_and_gps_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF004E5A)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                TagBadge(
                    text = stringResource(R.string.badge_checking_permission),
                    backgroundColor = Color(0xFFE0E8EA),
                    textColor = Color(0xFF3F484B)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.desc_checking_permission_and_gps),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Sub Progress Items
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Sync,
                        contentDescription = null,
                        tint = Color(0xFF004E5A),
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.checking_location_permission_label),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.checking_location_permission_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GpsFixed,
                        contentDescription = null,
                        tint = Color(0xFF004E5A),
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.checking_gps_label),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.checking_gps_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TagBadge(
                    text = stringResource(R.string.status_connecting),
                    backgroundColor = Color(0xFFE0F2F1),
                    textColor = Color(0xFF004E5A),
                    showDot = true,
                    dotColor = Color(0xFF006877)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("${stringResource(R.string.label_radius_limit)}: ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                append("$maxRadiusMeters m")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// 8. Location Error Card (Gambar 6 & 7)
@Composable
private fun LocationErrorCard(
    message: String,
    typeError: TypeLocationBannerError,
    maxRadiusMeters: Int,
    onRetryClick: (TypeLocationBannerError) -> Unit,
    modifier: Modifier = Modifier
) {
    val titleText = when (typeError) {
        TypeLocationBannerError.ERROR_CHECK_LOCATION_PERMISSION_AND_GPS_ACTIVATE -> {
            stringResource(R.string.failed_check_permission_and_gps)
        }
        TypeLocationBannerError.ERROR_OBSERVE_LOCATION -> {
            stringResource(R.string.failed_detect_location)
        }
    }

    val descText = message.ifBlank {
        when (typeError) {
            TypeLocationBannerError.ERROR_CHECK_LOCATION_PERMISSION_AND_GPS_ACTIVATE -> {
                stringResource(R.string.desc_failed_check_permission_and_gps)
            }

            TypeLocationBannerError.ERROR_OBSERVE_LOCATION -> {
                stringResource(R.string.desc_failed_detect_location)
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF0F0)
        ),
        border = BorderStroke(1.dp, Color(0xFFFFDAD6))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDAD6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFBA1A1A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF93000A),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = descText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            ActionDangerButton(
                text = stringResource(R.string.try_again_button),
                onClick = { onRetryClick(typeError) },
                shape = RoundedCornerShape(12.dp),
                height = 42.dp,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFFFCDD2))
            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TagBadge(
                    text = stringResource(R.string.status_disconnected),
                    backgroundColor = Color(0xFFFFDAD6),
                    textColor = Color(0xFF93000A),
                    showDot = true,
                    dotColor = Color(0xFFBA1A1A)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("${stringResource(R.string.label_radius_limit)}: ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                                append("$maxRadiusMeters m")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Reusable Tag Badge
@Composable
private fun TagBadge(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    dotColor: Color = textColor
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

private fun formatDistance(distanceMeters: Int): String {
    return if (distanceMeters >= 1000) {
        val km = distanceMeters / 1000.0
        "~${String.format(Locale.US, "%.1f", km)} km"
    } else {
        "~$distanceMeters m"
    }
}

// Previews for all states
@Preview(showBackground = true, name = "1. Permission Denied")
@Composable
private fun LocationPermissionDeniedCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LocationStatusCard(
                maxRadiusMeters = 50,
                state = LocationBannerState.PermissionDenied,
                onGrantPermissionClick = {},
                onEnableGpsClick = {},
                onRetryClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "2. GPS Disabled")
@Composable
private fun GpsDisabledCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LocationStatusCard(
                maxRadiusMeters = 50,
                state = LocationBannerState.GpsDisabled,
                onGrantPermissionClick = {},
                onEnableGpsClick = {},
                onRetryClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "3. Inside Radius")
@Composable
private fun InsideRadiusCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LocationStatusCard(
                maxRadiusMeters = 50,
                state = LocationBannerState.InsideRadius(distanceMeters = 15, accuracyMeters = 3),
                onGrantPermissionClick = {},
                onEnableGpsClick = {},
                onRetryClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "4. Outside Radius")
@Composable
private fun OutsideRadiusCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LocationStatusCard(
                maxRadiusMeters = 50,
                state = LocationBannerState.OutsideRadius(distanceMeters = 1200, accuracyMeters = 5),
                onGrantPermissionClick = {},
                onEnableGpsClick = {},
                onRetryClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "5. Checking Location")
@Composable
private fun CheckingLocationCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LocationStatusCard(
                maxRadiusMeters = 50,
                state = LocationBannerState.CheckingLocation,
                onGrantPermissionClick = {},
                onEnableGpsClick = {},
                onRetryClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "6. Checking Permission & GPS")
@Composable
private fun CheckingPermissionAndGpsCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LocationStatusCard(
                maxRadiusMeters = 50,
                state = LocationBannerState.CheckingPermissionAndGPS,
                onGrantPermissionClick = {},
                onEnableGpsClick = {},
                onRetryClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "7. Error Location")
@Composable
private fun LocationErrorCardPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LocationStatusCard(
                maxRadiusMeters = 50,
                state = LocationBannerState.Error(
                    message = "",
                    typeError = TypeLocationBannerError.ERROR_OBSERVE_LOCATION
                ),
                onGrantPermissionClick = {},
                onEnableGpsClick = {},
                onRetryClick = {}
            )
        }
    }
}
