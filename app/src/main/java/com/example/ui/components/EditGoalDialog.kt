package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MinuteInputError
import com.example.data.MinuteValidationResult
import com.example.data.validateWholeMinutes
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusError
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusOutline
import com.example.ui.theme.CampusSurface

@Composable
fun EditGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onSaveGoal: (Int) -> Unit
) {
    var goalText by rememberSaveable(currentGoalMinutes) { mutableStateOf(currentGoalMinutes.toString()) }
    var errorRes by rememberSaveable { mutableStateOf<Int?>(null) }

    fun attemptSave() {
        when (val result = validateWholeMinutes(goalText)) {
            is MinuteValidationResult.Valid -> {
                errorRes = null
                onSaveGoal(result.value)
            }
            is MinuteValidationResult.Invalid -> {
                errorRes = when (result.error) {
                    MinuteInputError.REQUIRED -> R.string.error_goal_required
                    MinuteInputError.NOT_WHOLE_NUMBER -> R.string.error_goal_whole
                    MinuteInputError.OUT_OF_RANGE -> R.string.error_goal_range
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.goal_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
                color = CampusDeepGreen
            )
        },
        text = {
            OutlinedTextField(
                value = goalText,
                onValueChange = {
                    goalText = it
                    if (errorRes != null) errorRes = null
                },
                label = { Text(stringResource(R.string.goal_dialog_label)) },
                singleLine = true,
                isError = errorRes != null,
                supportingText = {
                    Text(
                        text = errorRes?.let { stringResource(it) }
                            ?: stringResource(R.string.goal_dialog_hint),
                        color = if (errorRes != null) CampusError else CampusMutedGreen,
                        modifier = Modifier.testTag(
                            if (errorRes != null) "goal_error_text" else "goal_hint_text"
                        )
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { attemptSave() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CampusDeepGreen,
                    unfocusedBorderColor = CampusOutline,
                    focusedTextColor = CampusDeepGreen,
                    unfocusedTextColor = CampusDeepGreen,
                    cursorColor = CampusDeepGreen,
                    errorBorderColor = CampusError
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_input")
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("goal_cancel_button")
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = CampusDeepGreen
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { attemptSave() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusDeepGreen,
                    contentColor = CampusSurface
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("goal_save_button")
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        }
    )
}
