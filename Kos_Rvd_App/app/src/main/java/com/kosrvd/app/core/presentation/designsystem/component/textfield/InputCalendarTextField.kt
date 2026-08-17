package com.kosrvd.app.core.presentation.designsystem.component.textfield

import androidx.annotation.StringRes
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun InputCalendarTextField(
    modifier: Modifier = Modifier,
    selectedText: String,
    @StringRes label: Int?= null,
    trailIcon: ImageVector,
    isError: Boolean,
    messageError: String?,
    onActions: () -> Unit
    ) {
    OutlinedTextField(
        value = selectedText,
        onValueChange = { },
        label = {
            if (label!=null){
                Text(stringResource(label))
                    }
                },
        trailingIcon = {
            Icon(
                trailIcon,
                contentDescription = if (label != null) stringResource(label) else null
            )
        },
        readOnly = true,
        isError = isError,
        supportingText = {
            if (isError) {
                Text(
                    text = messageError ?: ""
                )
            }
        },
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(selectedText) {
                awaitEachGesture {
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    val upEvent =
                        waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (upEvent != null) {
                        onActions()
                    }
                }
            }
    )
}