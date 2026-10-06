package com.kosrvd.app.presentation.navigation.graph

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.utils.Role
import com.kosrvd.app.core.domain.utils.rememberCustomToastHostState
import com.kosrvd.app.core.presentation.utils.CustomToastResultConfig
import com.kosrvd.app.core.presentation.utils.ObserveAsEvents
import com.kosrvd.app.core.presentation.utils.ObserveCustomToastResults
import com.kosrvd.app.core.presentation.utils.navigateBackWithSendKey
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.check_in_or_catat_parkir_harian_mobil.CheckInOrCatatParkirHarianMobilEvents
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.check_in_or_catat_parkir_harian_mobil.CheckInOrCatatParkirHarianMobilScreen
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.check_in_or_catat_parkir_harian_mobil.CheckInOrCatatParkirHarianMobilViewModel
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.detail_parkir_harian_mobil.DetailParkirHarianMobilEvents
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.detail_parkir_harian_mobil.DetailParkirHarianMobilScreen
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.detail_parkir_harian_mobil.DetailParkirHarianMobilViewModel
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.list_parkir_harian_mobil.ListParkirHarianMobilEvents
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.list_parkir_harian_mobil.ListParkirHarianMobilScreen
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.list_parkir_harian_mobil.ListParkirHarianMobilViewModel
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.pengaturan_parkir_harian.PengaturanParkirHarianMobilEvents
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.pengaturan_parkir_harian.PengaturanParkirHarianMobilScreen
import com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.pengaturan_parkir_harian.PengaturanParkirHarianViewModel
import com.kosrvd.app.presentation.navigation.NavigationGraph
import com.kosrvd.app.presentation.navigation.NavigationScreen
import kotlinx.coroutines.launch

fun NavGraphBuilder.parkirHarianMobilGraph(
    navController: NavHostController,
    context: Context
){
    navigation<NavigationGraph.ParkiranHarianMobilGraph>(
        startDestination = NavigationScreen.ListParkirHarianMobilScreen
    ){
        composable<NavigationScreen.ListParkirHarianMobilScreen> {
            val listParkirHarianMobilViewModel = hiltViewModel<ListParkirHarianMobilViewModel>()
            val listParkirHarianMobilUiState by listParkirHarianMobilViewModel.state.collectAsStateWithLifecycle()
            val customToastHostState = rememberCustomToastHostState()
            var colorShowBanner by remember {
                mutableStateOf(Color.Unspecified)
            }

            ObserveAsEvents(listParkirHarianMobilViewModel.events) { events ->
                when(events){
                    ListParkirHarianMobilEvents.NavigateBack -> {
                        navController.navigateUp()
                    }
                    is ListParkirHarianMobilEvents.NavigateToDetailParkirHarianMobil -> {
                        navController.navigate(NavigationScreen.DetailParkirHarianMobilScreen(events.idParkirHarianMobil))
                    }
                    ListParkirHarianMobilEvents.NavigateToCheckInOrCatatParkir -> {
                        navController.navigate(NavigationScreen.CheckInOrCatatParkirHarianMobilScreen)
                    }

                    ListParkirHarianMobilEvents.NavigateToSettings -> {
                        navController.navigate(NavigationScreen.PengaturanParkirHarianMobilScreen)
                    }
                }
            }

            ObserveCustomToastResults(
                navBackStackEntry = it,
                customToasHostState = customToastHostState,
                CustomToastResultConfig(
                    key = Constant.CATAT_PARKIR_HARIAN_KEY,
                    message = "BERHASIL CATAT PARKIR HARIAN MOBIL"
                ),
                CustomToastResultConfig(
                    key = Constant.CHECK_IN_PARKIR_HARIAN_KEY,
                    message = "BERHASIL CHECK-IN PARKIR HARIAN MOBIL"
                ),
                CustomToastResultConfig(
                    key = Constant.REMOVE_PARKIR_HARIAN_KEY,
                    message = "BERHASIL HAPUS PEMAKAI PARKIR"
                )
            ){
                colorShowBanner = if (customToastHostState.currentMessage == "BERHASIL HAPUS PEMAKAI PARKIR" || customToastHostState.currentMessage == "PEMAKAIAN PARKIR DIBATALKAN") {
                    Color(0xFFBA1A1A)
                } else {
                    Color(0xFF006877)
                }
            }

            ListParkirHarianMobilScreen(
                listParkirHarianMobilUiState = listParkirHarianMobilUiState,
                listParkirHarianMobilActions = listParkirHarianMobilViewModel::onActions,
                customToastHostState = customToastHostState,
                colorToast = colorShowBanner
            )
        }
        composable<NavigationScreen.DetailParkirHarianMobilScreen> {
            val detailParkirHarianMobilViewModel = hiltViewModel<DetailParkirHarianMobilViewModel>()
            val detailParkirHarianMobilUiState by detailParkirHarianMobilViewModel.state.collectAsStateWithLifecycle()
            val customToastHostState = rememberCustomToastHostState()
            val scope = rememberCoroutineScope()
            var colorShowBanner by remember {
                mutableStateOf(Color.Unspecified)
            }

            ObserveAsEvents(detailParkirHarianMobilViewModel.events) { events ->
                when(events){
                    DetailParkirHarianMobilEvents.NavigateBack -> {
                        navController.navigateUp()
                    }
                    DetailParkirHarianMobilEvents.NavigateBackSuccessDelete -> {
                        navController.navigateBackWithSendKey(Constant.REMOVE_PARKIR_HARIAN_KEY)
                    }
                    is DetailParkirHarianMobilEvents.ShowSnackBarMessage -> {
                        scope.launch {
                            colorShowBanner = if (events.isRed) {
                                Color(0xFFBA1A1A)
                            } else {
                                Color(0xFF006877)
                            }
                            customToastHostState.showToast(events.message)
                        }
                    }
                    DetailParkirHarianMobilEvents.NavigateToWhatsAppAdmin -> {
                        val url = "https://wa.me/${Constant.WHATSAPP_ADMIN}"
                        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                        context.startActivity(intent)
                    }
                }
            }

            DetailParkirHarianMobilScreen(
                detailParkirHarianMobilUiState = detailParkirHarianMobilUiState,
                detailParkirHarianMobilActions = detailParkirHarianMobilViewModel::onActions,
                customToastHostState = customToastHostState,
                colorToast = colorShowBanner
            )
        }
        composable<NavigationScreen.CheckInOrCatatParkirHarianMobilScreen> {
            val checkInOrCatatParkirHarianMobilViewModel = hiltViewModel<CheckInOrCatatParkirHarianMobilViewModel>()
            val tambahParkirHarianMobilUiState by checkInOrCatatParkirHarianMobilViewModel.state.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            val customToastHostState = rememberCustomToastHostState()

            ObserveAsEvents(checkInOrCatatParkirHarianMobilViewModel.events){ events ->
                when(events){
                    CheckInOrCatatParkirHarianMobilEvents.NavigateBack -> {
                        navController.navigateUp()
                    }
                    is CheckInOrCatatParkirHarianMobilEvents.NavigateBackSuccessAddParkirHarianMobil -> {
                        when(events.role){
                            Role.ADMIN -> navController.navigateBackWithSendKey(Constant.CATAT_PARKIR_HARIAN_KEY)
                            Role.PENGHUNI -> navController.navigateBackWithSendKey(Constant.CHECK_IN_PARKIR_HARIAN_KEY)
                            Role.EMPTY -> {}
                        }
                    }
                    is CheckInOrCatatParkirHarianMobilEvents.ShowSnackBarErrorMessage -> {
                        scope.launch {
                            customToastHostState.showToast(events.message)
                        }
                    }

                    CheckInOrCatatParkirHarianMobilEvents.NavigateToSettingGps -> {
                        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                        context.startActivity(intent)
                    }

                    is CheckInOrCatatParkirHarianMobilEvents.NavigateToPreviewImageScreen -> {
                        val safeUrl = Uri.encode(events.imageUrl)
                        navController.navigate(NavigationScreen.PreviewImageScreen(safeUrl))
                    }
                }
            }

            CheckInOrCatatParkirHarianMobilScreen(
                uiState = tambahParkirHarianMobilUiState,
                onActions = checkInOrCatatParkirHarianMobilViewModel::onActions,
                customToastHostState = customToastHostState,
                carNameState = checkInOrCatatParkirHarianMobilViewModel.carNameState,
                carBrandState = checkInOrCatatParkirHarianMobilViewModel.carBrandState,
                numberPlateState = checkInOrCatatParkirHarianMobilViewModel.numberPlateState,
                notesState = checkInOrCatatParkirHarianMobilViewModel.notesState
            )
        }

        composable<NavigationScreen.PengaturanParkirHarianMobilScreen> {
            val pengaturanParkirHarianMobilViewModel = hiltViewModel<PengaturanParkirHarianViewModel>()
            val pengaturanParkirHarianMobilUiState by pengaturanParkirHarianMobilViewModel.state.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            val customToastHostState = rememberCustomToastHostState()
            var colorShowBanner by remember { mutableStateOf(Color.Unspecified) }

            ObserveAsEvents(pengaturanParkirHarianMobilViewModel.events) { events ->
                when(events){
                    PengaturanParkirHarianMobilEvents.NavigateBack -> {
                        navController.navigateUp()
                    }
                    is PengaturanParkirHarianMobilEvents.ShowSnackBar -> {
                        scope.launch {
                            colorShowBanner = if (events.isRedColor) Color(0xFFBA1A1A) else Color(0xFF006877)
                            customToastHostState.showToast(events.message)
                        }
                    }
                }
            }

            PengaturanParkirHarianMobilScreen(
                pengaturanParkirHarianUiState = pengaturanParkirHarianMobilUiState,
                pengaturanParkirHarianMobilActions = pengaturanParkirHarianMobilViewModel::onActions,
                customToastHostState = customToastHostState,
                colorToast = colorShowBanner
            )
        }
    }
}