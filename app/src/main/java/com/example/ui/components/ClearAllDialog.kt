package com.example.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusError
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusSurface

@Composable
fun ClearAllDialog(
    onDismiss: () -> Unit,
    onConfirmClear: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.clear_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
                color = CampusDeepGreen
            )
        },
        text = {
            Text(
                text = stringResource(R.string.clear_dialog_body),
                style = MaterialTheme.typography.bodyMedium,
                color = CampusMutedGreen
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("clear_cancel_button")
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = CampusDeepGreen
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmClear,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusError,
                    contentColor = CampusSurface
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("clear_confirm_button")
            ) {
                Text(text = stringResource(R.string.clear_dialog_confirm))
            }
        }
    )
}
