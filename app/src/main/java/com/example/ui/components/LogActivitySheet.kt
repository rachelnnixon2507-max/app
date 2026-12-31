package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinuteInputError
import com.example.data.MinuteValidationResult
import com.example.data.validateWholeMinutes
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusError
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusOutline
import com.example.ui.theme.CampusSurface

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
    onDismiss: () -> Unit,
    onSave: (ActivityType, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTypeKey by rememberSaveable { mutableStateOf(ActivityType.WALKING.storageKey) }
    var minutesText by rememberSaveable { mutableStateOf("") }
    var errorRes by rememberSaveable { mutableStateOf<Int?>(null) }
    var hasSubmitted by rememberSaveable { mutableStateOf(false) }

    val selectedType = ActivityType.fromStorageKey(selectedTypeKey)

    fun attemptSave() {
        if (hasSubmitted) return
        when (val result = validateWholeMinutes(minutesText)) {
            is MinuteValidationResult.Valid -> {
                hasSubmitted = true
                errorRes = null
                onSave(selectedType, result.value)
            }
            is MinuteValidationResult.Invalid -> {
                errorRes = when (result.error) {
                    MinuteInputError.REQUIRED -> R.string.error_minutes_required
                    MinuteInputError.NOT_WHOLE_NUMBER -> R.string.error_minutes_whole
                    MinuteInputError.OUT_OF_RANGE -> R.string.error_minutes_range
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CampusSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .testTag("log_activity_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.sheet_log_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CampusDeepGreen
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("log_sheet_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = CampusDeepGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.sheet_activity_type_label),
                style = MaterialTheme.typography.labelLarge,
                color = CampusMutedGreen
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActivityType.entries.forEach { type ->
                    val isSelected = type == selectedType
                    val label = stringResource(type.labelRes())
                    Surface(
                        onClick = { selectedTypeKey = type.storageKey },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) CampusLime else CampusBackground,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) CampusDeepGreen else CampusOutline
                        ),
                        modifier = Modifier
                            .testTag("activity_type_${type.storageKey}")
                            .semantics { selected = isSelected }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = type.iconVector(),
                                contentDescription = null,
                                tint = CampusDeepGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = CampusDeepGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.sheet_minutes_label),
                style = MaterialTheme.typography.labelLarge,
                color = CampusMutedGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = minutesText,
                onValueChange = { newValue ->
                    minutesText = newValue
                    if (errorRes != null) errorRes = null
                },
                placeholder = { Text(stringResource(R.string.sheet_minutes_placeholder)) },
                singleLine = true,
                isError = errorRes != null,
                supportingText = {
                    val text = errorRes?.let { stringResource(it) }
                        ?: stringResource(R.string.sheet_minutes_hint)
                    Text(
                        text = text,
                        color = if (errorRes != null) CampusError else CampusMutedGreen,
                        modifier = Modifier.testTag(
                            if (errorRes != null) "minutes_error_text" else "minutes_hint_text"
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
                    .testTag("minutes_input")
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { attemptSave() },
                enabled = !hasSubmitted,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusDeepGreen,
                    contentColor = CampusSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_activity_button")
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
