package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.pengaturan_parkir_harian

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.domain.utils.rememberCustomToastHostState
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.card.ErrorCard
import com.kosrvd.app.core.presentation.designsystem.component.card.PengaturanCard
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.shimmerEffect

@Composable
fun PengaturanParkirHarianMobilScreen(
    pengaturanParkirHarianUiState: PengaturanParkirHarianUiState,
    pengaturanParkirHarianMobilActions: (PengaturanParkirHarianMobilActions) -> Unit,
    customToastHostState: CustomToastHostState,
    colorToast: Color,
) {
    Scaffold(
        topBar = {
            TopBarLeftTitle(
                title = stringResource(R.string.title_setting_automation_daily_parking),
                onBackClick = { pengaturanParkirHarianMobilActions(PengaturanParkirHarianMobilActions.NavigateBack) },
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                pengaturanParkirHarianUiState.isLoading -> {
                    PengaturanParkirHarianLoading()
                }

                pengaturanParkirHarianUiState.errorMessage != null -> {
                    val scrollState = rememberScrollState()
                    ErrorCard(
                        modifier = Modifier.verticalScroll(scrollState).align(Alignment.Center),
                        message = pengaturanParkirHarianUiState.errorMessage,
                        onRetry = { pengaturanParkirHarianMobilActions(PengaturanParkirHarianMobilActions.TryAgain) },
                    )
                }

                else -> {
                    PengaturanParkirHarianContent(
                        pengaturanParkirHarianUiState = pengaturanParkirHarianUiState,
                        pengaturanParkirHarianMobilActions = pengaturanParkirHarianMobilActions
                    )
                }
            }

            CustomToastHost(
                hostState = customToastHostState,
                color = colorToast,
                enter = slideInVertically(
                    // Enters by sliding in from offset -fullHeight to 0.
                    initialOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 150, easing = LinearOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    // Exits by sliding out from offset 0 to -fullHeight.
                    targetOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                )
            )
        }
    }
}

@Composable
private fun PengaturanParkirHarianLoading() {
    Column(
        Modifier.padding(20.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmerEffect()
        )
    }
}

@Composable
private fun PengaturanParkirHarianContent(
    pengaturanParkirHarianUiState: PengaturanParkirHarianUiState,
    pengaturanParkirHarianMobilActions: (PengaturanParkirHarianMobilActions) -> Unit,
) {
    val scrollState = rememberScrollState()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        PengaturanCard(
            title = stringResource(R.string.title_setting_parking_car),
            description = stringResource(R.string.description_setting_parking_car),
            isActive = pengaturanParkirHarianUiState.useAutoReminderPayParking,
            enabled = pengaturanParkirHarianUiState.isSwitchUseAutoReminderPayParkingEnabled,
            onClick = { state ->
                pengaturanParkirHarianMobilActions(PengaturanParkirHarianMobilActions.UpdateSwitchUseAutoReminderPayParking(state))
            }
        )
    }
}


@Preview(showSystemUi = true)
@Composable
private fun PengaturanParkirHarianMobilScreenPreview() {
    KosRvdAppTheme {
        PengaturanParkirHarianMobilScreen(
            pengaturanParkirHarianUiState = PengaturanParkirHarianUiState(
                isLoading = false,
                errorMessage = "Error Jaringan",
                useAutoReminderPayParking = false,
                isSwitchUseAutoReminderPayParkingEnabled = false
            ),
            pengaturanParkirHarianMobilActions = {},
            customToastHostState = rememberCustomToastHostState(),
            colorToast = Color.Unspecified
        )
    }
}