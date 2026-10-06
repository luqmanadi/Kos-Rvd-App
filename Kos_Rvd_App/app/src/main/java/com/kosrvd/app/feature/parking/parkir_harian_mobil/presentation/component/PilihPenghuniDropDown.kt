package com.kosrvd.app.feature.parking.parkir_harian_mobil.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kosrvd.app.R
import com.kosrvd.app.core.presentation.designsystem.molecul.dropdown.DropDownCustomV1
import com.kosrvd.app.core.presentation.designsystem.theme.KosRvdAppTheme
import com.kosrvd.app.core.presentation.utils.toNumberRoomFormat
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.InfoPenghuniParking

@Composable
fun PilihPenghuniDropDown(
    listPenghuni: List<InfoPenghuniParking?>,
    selectedItem: InfoPenghuniParking?,
    onPenghuniSelected: (InfoPenghuniParking?) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.choose_resident_kos).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            DropDownCustomV1(
                items = listPenghuni,
                selectedItem = selectedItem,
                itemToString = { data ->
                    if (data != null) {
                        "${data.namaPemakai} - ${data.kamarPemakai.toNumberRoomFormat()}"
                    } else {
                        stringResource(R.string.not_yet_selected_resident_kos)
                    }
                },
                onItemSelected = onPenghuniSelected,
                textNoData = R.string.no_data_resident,
                itemEnabled = { item ->
                    item?.idPemakai != selectedItem?.idPemakai
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PilihPenghuniDropDownPreview() {
    KosRvdAppTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            PilihPenghuniDropDown(
                listPenghuni = listOf(
                    null,
                    InfoPenghuniParking("1", "Budi Santoso", "1"),
                    InfoPenghuniParking("2", "Ahmad", "2")
                ),
                selectedItem = null,
                onPenghuniSelected = {}
            )
        }
    }
}
