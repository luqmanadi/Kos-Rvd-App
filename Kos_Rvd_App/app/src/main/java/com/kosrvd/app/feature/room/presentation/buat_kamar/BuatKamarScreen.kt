package com.kosrvd.app.feature.room.presentation.buat_kamar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.domain.utils.CustomToastHostState
import com.kosrvd.app.core.presentation.designsystem.component.appbar.TopBarLeftTitle
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionButton
import com.kosrvd.app.core.presentation.designsystem.component.button.ActionOutlineButton
import com.kosrvd.app.core.presentation.designsystem.component.radio_button.CustomRadioButtonV1
import com.kosrvd.app.core.presentation.designsystem.component.text.CustomToastHost
import com.kosrvd.app.core.presentation.designsystem.component.textfield.GeneralTextField
import com.kosrvd.app.core.presentation.designsystem.organism.card.InfoItemCard
import com.kosrvd.app.core.presentation.designsystem.organism.card.InfoSectionCard
import com.kosrvd.app.core.presentation.utils.CardAction
import com.kosrvd.app.core.presentation.utils.RupiahInputTransformation
import com.kosrvd.app.core.presentation.utils.toRupiahFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun BuatKamarScreen(
    buatKamarUiState: BuatKamarUiState,
    buatKamarActions: (BuatKamarActions) -> Unit,
    customToastHostState: CustomToastHostState,
    numberRoomState: TextFieldState,
    namaAlatElektronikState: TextFieldState,
    tarifSatuOrangState: TextFieldState,
    tarifDuaOrangState: TextFieldState
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopBarLeftTitle(
                title = stringResource(R.string.create_room),
                onBackClick = {
                    keyboardController?.hide()
                    buatKamarActions(BuatKamarActions.NavigateBack)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ){

            BuatKamarMainContent(
                buatKamarUiState = buatKamarUiState,
                buatKamarActions = buatKamarActions,
                numberRoomState = numberRoomState,
                tarifSatuOrangState = tarifSatuOrangState,
                tarifDuaOrangState = tarifDuaOrangState,
                namaAlatElektronikState = namaAlatElektronikState,
                keyboardController = keyboardController
            )

            CustomToastHost(
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter),
                hostState = customToastHostState,
                color = MaterialTheme.colorScheme.error,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 150, easing = LinearOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> -fullHeight },
                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                )
            )
        }
    }
}

@Composable
private fun BuatKamarMainContent(
    buatKamarUiState: BuatKamarUiState,
    buatKamarActions: (BuatKamarActions) -> Unit,
    numberRoomState: TextFieldState,
    namaAlatElektronikState: TextFieldState,
    tarifSatuOrangState: TextFieldState,
    tarifDuaOrangState: TextFieldState,
    keyboardController: SoftwareKeyboardController?
) {

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val numberRoomRequester = remember { BringIntoViewRequester() }
    val numberRoomFocus = remember { FocusRequester() }

    val tarifSatuRequester = remember { BringIntoViewRequester() }
    val tarifSatuFocus = remember { FocusRequester() }

    val tarifDuaRequester = remember { BringIntoViewRequester() }
    val tarifDuaFocus = remember { FocusRequester() }

    val pemakaianAlatElektronikKamarRequester = remember { BringIntoViewRequester() }

    LaunchedEffect(
        buatKamarUiState.shakeTriggerNomorKamarError,
        buatKamarUiState.shakeTriggerTarifSatuOrangError,
        buatKamarUiState.shakeTriggerTarifDuaOrangError
    ) {
        if (buatKamarUiState.isnumberRoomError) {
            listState.animateScrollToItem(2)
            delay(400.milliseconds)
            numberRoomRequester.bringIntoView()
            numberRoomFocus.requestFocus()
        }
        else if (buatKamarUiState.isTarifSatuOrangError) {
            listState.animateScrollToItem(4)
            delay(400.milliseconds)
            tarifSatuRequester.bringIntoView()
            tarifSatuFocus.requestFocus()
        }
        else if (buatKamarUiState.isTarifDuaOrangError && buatKamarUiState.jumlahOrang == 2) {
            listState.animateScrollToItem(4)
            delay(400.milliseconds)
            tarifDuaRequester.bringIntoView()
            tarifDuaFocus.requestFocus()
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(vertical = 20.dp, horizontal = 16.dp)
    ) {
        item(key = "Judul dan deskripsi buat kamar") { TitleBuatKamarSection() }
        item { Spacer(Modifier.height(15.dp)) }
        item(key = "Mengisi Nomor Kamar Section") {
            Column(
                modifier = Modifier.bringIntoViewRequester(numberRoomRequester)
            ) {
                GeneralTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusEvent { focusState ->
                            if (focusState.isFocused) {
                                coroutineScope.launch {
                                    delay(500.milliseconds)
                                    numberRoomRequester.bringIntoView()
                                }
                            }
                        },
                    focusRequester = numberRoomFocus,
                    state = numberRoomState,
                    isError = buatKamarUiState.isnumberRoomError,
                    error = buatKamarUiState.numberRoomError?.asString() ?: "",
                    label = R.string.room_number_completed,
                    shakeTrigger = buatKamarUiState.shakeTriggerNomorKamarError,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Characters
                    ),
                    lineLimits = TextFieldLineLimits.SingleLine
                )
            }
        }
        item { Spacer(Modifier.height(15.dp)) }
        item(key = "Mengisi Tarif dan Kapasitas Kamar Section") {
            TarifDanKapasitasKamarSection(
                buatKamarUiState = buatKamarUiState,
                buatKamarActions = buatKamarActions,
                tarifSatuOrangState = tarifSatuOrangState,
                tarifDuaOrangState = tarifDuaOrangState,
                tarifSatuRequester = tarifSatuRequester,
                tarifSatuFocus = tarifSatuFocus,
                tarifDuaRequester = tarifDuaRequester,
                tarifDuaFocus = tarifDuaFocus,
                coroutineScope = coroutineScope
            )
        }
        item { Spacer(Modifier.height(15.dp)) }
        item(key = "Mengisi Pemakaian Alat Elektronik Gratis Kamar Section") {
            PemakaianAlatElektronikSection(
                buatKamarUiState = buatKamarUiState,
                buatKamarActions = buatKamarActions,
                namaAlatElektronikState = namaAlatElektronikState,
                coroutineScope = coroutineScope,
                pemakaianAlatElektronikKamarRequester = pemakaianAlatElektronikKamarRequester,
                keyboardController = keyboardController
            )
        }
        item {
            Spacer(Modifier.height(15.dp))
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(15.dp))
        }
        item(key = "Tombol Tambah Kamar Section") {
            ActionButton(
                modifier = Modifier.fillMaxWidth(),
                height = 43.dp,
                onClick = {
                    keyboardController?.hide()
                    buatKamarActions(BuatKamarActions.BuatKamarBaru)
                          },
                text = stringResource(R.string.create_room),
                shape = RoundedCornerShape(12.dp),
                isLoading = buatKamarUiState.isButtonLoading,
                enabled = buatKamarUiState.isButtonCreateRoomEnabled,
                disableContainerColor = if (buatKamarUiState.isButtonLoading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                disableContentColor = if (buatKamarUiState.isButtonLoading) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TitleBuatKamarSection() {
    Column {
        Text(
            text = stringResource(R.string.title_create_new_room),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = stringResource(R.string.description_create_new_room),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun TarifDanKapasitasKamarSection(
    coroutineScope: CoroutineScope,
    buatKamarUiState: BuatKamarUiState,
    buatKamarActions: (BuatKamarActions) -> Unit,
    tarifSatuOrangState: TextFieldState,
    tarifDuaOrangState: TextFieldState,
    tarifSatuRequester: BringIntoViewRequester,
    tarifSatuFocus: FocusRequester,
    tarifDuaRequester: BringIntoViewRequester,
    tarifDuaFocus: FocusRequester
) {
    val listJumlahOrang = listOf(1, 2)

    val bringIntoViewUseSatuRequestOrDuaRequest = remember(buatKamarUiState.jumlahOrang) {
        if (buatKamarUiState.jumlahOrang == 2) tarifDuaRequester else tarifSatuRequester
    }

    Column(
        modifier = Modifier.bringIntoViewRequester(bringIntoViewUseSatuRequestOrDuaRequest)
    ) {
        Text(
            text = stringResource(R.string.choose_capacity_room),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(15.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            listJumlahOrang.forEach { jumlahOrang ->
                CustomRadioButtonV1(
                    modifier = Modifier.weight(1f),
                    text = "$jumlahOrang Orang",
                    selected = jumlahOrang == buatKamarUiState.jumlahOrang,
                    onClick = { buatKamarActions(BuatKamarActions.UpdateSelectJumlahOrang(jumlahOrang)) }
                )
            }
        }
        Spacer(Modifier.height(15.dp))
        Text(
            text = stringResource(R.string.bill_per_people),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(15.dp))
        GeneralTextField(
            modifier = Modifier
                .fillMaxWidth()
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(500.milliseconds)
                            tarifSatuRequester.bringIntoView()
                        }
                    }
                },
            focusRequester = tarifSatuFocus,
            state = tarifSatuOrangState,
            isError = buatKamarUiState.isTarifSatuOrangError,
            error = buatKamarUiState.tarifSatuOrangError?.asString() ?: "",
            label = R.string.bill_one_people,
            shakeTrigger = buatKamarUiState.shakeTriggerTarifSatuOrangError,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = if (buatKamarUiState.jumlahOrang == 1) ImeAction.Done else ImeAction.Next,
                keyboardType = KeyboardType.Number,
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = RupiahInputTransformation,
            leadingIcon = {
                Icon(
                    modifier = Modifier.size(32.dp).offset(x = 5.dp),
                    painter = painterResource(R.drawable.ic_rupiah_64),
                    contentDescription = "Logo Rupiah",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            },
        )
        AnimatedVisibility(
            visible = buatKamarUiState.jumlahOrang == 2
        ) {
            Column {
                Spacer(Modifier.height(10.dp))
                GeneralTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusEvent { focusState ->
                            if (focusState.isFocused) {
                                coroutineScope.launch {
                                    delay(500.milliseconds)
                                    tarifDuaRequester.bringIntoView()
                                }
                            }
                        },
                    focusRequester = tarifDuaFocus,
                    state = tarifDuaOrangState,
                    isError = buatKamarUiState.isTarifDuaOrangError,
                    error = buatKamarUiState.tarifDuaOrangError?.asString() ?: "",
                    label = R.string.bill_two_people,
                    shakeTrigger = buatKamarUiState.shakeTriggerTarifDuaOrangError,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Done,
                        keyboardType = KeyboardType.Number,
                    ),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    inputTransformation = RupiahInputTransformation,
                    leadingIcon = {
                        Icon(
                            modifier = Modifier.size(32.dp).offset(x = 5.dp),
                            painter = painterResource(R.drawable.ic_rupiah_64),
                            contentDescription = "Logo Rupiah",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    },
                )
            }
        }
    }
}

@Composable
fun PemakaianAlatElektronikSection(
    buatKamarUiState: BuatKamarUiState,
    buatKamarActions: (BuatKamarActions) -> Unit,
    namaAlatElektronikState: TextFieldState,
    coroutineScope: CoroutineScope,
    pemakaianAlatElektronikKamarRequester: BringIntoViewRequester,
    keyboardController: SoftwareKeyboardController?
) {
    Column {
        Text(
            text = stringResource(R.string.pemakaian_elektronik_gratis),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(15.dp))
        Column(
            modifier = Modifier.animateContentSize(
                animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing)
            )
        ) {
            if (buatKamarUiState.layananElektronikGratisKamar.isNotEmpty()) {
                buatKamarUiState.layananElektronikGratisKamar.forEachIndexed { index, alatElektronik ->
                    key(alatElektronik.hashCode() + index) {

                        val isVisible = remember {
                            MutableTransitionState(false).apply { targetState = true }
                        }

                        AnimatedVisibility(
                            visibleState = isVisible,
                            enter = slideInVertically { -it } + expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                InfoSectionCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    icon = Icons.Filled.ElectricalServices,
                                    title = stringResource(R.string.usage_tools_electronic_free),
                                    action = CardAction.Delete {
                                        buatKamarActions(BuatKamarActions.RemovePemakaianAlatElektronikGratis(index))
                                    },
                                    content = {
                                        Text(
                                            text = "${alatElektronik.toolName} (Free) - ${alatElektronik.cost.toRupiahFormat()}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                )
                                Spacer(Modifier.height(15.dp))
                            }
                        }
                    }
                }
            } else {
                InfoItemCard(
                    title = stringResource(R.string.no_new_data),
                    isShowIconDelete = false
                )
                Spacer(Modifier.height(15.dp))
            }
        }
        GeneralTextField(
            modifier = Modifier.fillMaxWidth()
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(500.milliseconds)
                            pemakaianAlatElektronikKamarRequester.bringIntoView()
                        }
                    }
                },
            state = namaAlatElektronikState,
            isError = false,
            error = "",
            label = R.string.name_tool,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words
            ),
            lineLimits = TextFieldLineLimits.SingleLine
        )
        Spacer(Modifier.height(15.dp))
        ActionOutlineButton(
            modifier = Modifier.fillMaxWidth()
                .bringIntoViewRequester(pemakaianAlatElektronikKamarRequester),
            onClick = {
                buatKamarActions(BuatKamarActions.AddPemakaianAlatElektronikGratis)
                keyboardController?.hide()
                      },
            text = stringResource(R.string.add_tool),
            shape = RoundedCornerShape(12.dp),
            height = 43.dp,
            enabled = buatKamarUiState.addButtonToolEnabled,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                )
            }
        )
    }
}
