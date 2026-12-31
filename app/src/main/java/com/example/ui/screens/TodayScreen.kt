package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.CampusFitUiState
import com.example.ui.components.ActivityEntryRow
import com.example.ui.components.ProgressRing
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeTint
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusOutline
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceVariant
import com.example.ui.theme.CampusWaterInk
import com.example.ui.theme.CampusWaterTint

@Composable
fun TodayScreen(
    state: CampusFitUiState,
    onOpenLogSheet: () -> Unit,
    onEditGoal: () -> Unit,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onDeleteActivity: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("today_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "today_date_header") {
            Text(
                text = state.todayDisplayDate,
                style = MaterialTheme.typography.headlineMedium,
                color = CampusDeepGreen,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .semantics { heading() }
                    .testTag("today_date_text")
            )
        }

        item(key = "active_minutes_card") {
            ActiveMinutesCard(
                activeMinutes = state.todayActiveMinutes,
                goalMinutes = state.dailyGoalMinutes,
                cappedProgress = state.todayRingProgress,
                onEditGoal = onEditGoal
            )
        }

        item(key = "log_activity_cta") {
            Button(
                onClick = onOpenLogSheet,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusLime,
                    contentColor = CampusDeepGreen
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("log_activity_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_log_activity),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        item(key = "water_card") {
            WaterCard(
                waterMl = state.todayWaterMl,
                drinkCount = state.todayWaterCount,
                canUndo = state.canUndoWaterToday,
                onAddWater = onAddWater,
                onUndoWater = onUndoWater
            )
        }

        item(key = "entries_section_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 2.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.section_today_entries),
                    style = MaterialTheme.typography.titleLarge,
                    color = CampusDeepGreen,
                    modifier = Modifier.semantics { heading() }
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CampusSurfaceVariant
                ) {
                    Text(
                        text = state.todayEntries.size.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = CampusDeepGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        item(key = "entries_content") {
            if (state.todayEntries.isEmpty()) {
                EmptyTodayActivitiesCard()
            } else {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CampusSurface,
                    border = BorderStroke(1.dp, CampusOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_entries_list")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        state.todayEntries.forEachIndexed { index, entry ->
                            ActivityEntryRow(
                                entry = entry,
                                onDelete = onDeleteActivity,
                                testTagPrefix = "today_entry"
                            )
                            if (index < state.todayEntries.lastIndex) {
                                HorizontalDivider(
                                    color = CampusOutline,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveMinutesCard(
    activeMinutes: Int,
    goalMinutes: Int,
    cappedProgress: Float,
    onEditGoal: () -> Unit
) {
    val editGoalCd = stringResource(R.string.cd_edit_goal, goalMinutes)
    val isReached = activeMinutes >= goalMinutes && goalMinutes > 0
    val overBy = activeMinutes - goalMinutes
    val remaining = (goalMinutes - activeMinutes).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_active_minutes),
                    style = MaterialTheme.typography.titleMedium,
                    color = CampusMutedGreen
                )

                Surface(
                    onClick = onEditGoal,
                    shape = RoundedCornerShape(14.dp),
                    color = CampusSurfaceVariant,
                    border = BorderStroke(1.dp, CampusOutline),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("edit_goal_button")
                        .semantics { contentDescription = editGoalCd }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_goal_format, goalMinutes),
                            style = MaterialTheme.typography.labelLarge,
                            color = CampusDeepGreen,
                            modifier = Modifier.testTag("daily_goal_text")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = CampusDeepGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ProgressRing(
                activeMinutes = activeMinutes,
                goalMinutes = goalMinutes,
                cappedProgress = cappedProgress
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                isReached -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CampusLimeTint
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = CampusDeepGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (overBy > 0) {
                                    stringResource(R.string.status_goal_reached_over, overBy)
                                } else {
                                    stringResource(R.string.status_goal_reached)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = CampusDeepGreen,
                                modifier = Modifier.testTag("goal_status_text")
                            )
                        }
                    }
                }
                activeMinutes == 0 -> {
                    Text(
                        text = stringResource(R.string.status_ready_to_move),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CampusMutedGreen,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("goal_status_text")
                    )
                }
                else -> {
                    Text(
                        text = stringResource(R.string.status_remaining, remaining),
                        style = MaterialTheme.typography.titleMedium,
                        color = CampusDeepGreen,
                        modifier = Modifier.testTag("goal_status_text")
                    )
                }
            }
        }
    }
}

@Composable
private fun WaterCard(
    waterMl: Int,
    drinkCount: Int,
    canUndo: Boolean,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit
) {
    val drinkLabel = when (drinkCount) {
        0 -> stringResource(R.string.water_drinks_count_zero)
        1 -> stringResource(R.string.water_drinks_count_one)
        else -> stringResource(R.string.water_drinks_count_many, drinkCount)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CampusWaterTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = CampusWaterInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.label_water),
                            style = MaterialTheme.typography.titleMedium,
                            color = CampusDeepGreen
                        )
                        Text(
                            text = drinkLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = CampusMutedGreen
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.water_value_format, waterMl),
                    style = MaterialTheme.typography.displaySmall,
                    color = CampusDeepGreen,
                    modifier = Modifier.testTag("water_total_text")
                )
            }

    val addWaterCd = stringResource(R.string.cd_add_water)
    val undoWaterCd = stringResource(R.string.cd_undo_water)
    Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddWater,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusWaterInk,
                        contentColor = CampusSurface
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_water_button")
                        .semantics {
                            contentDescription = addWaterCd
                        }
                ) {
                    Text(
                        text = stringResource(R.string.action_add_water),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onUndoWater,
                    enabled = canUndo,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (canUndo) CampusDeepGreen else CampusOutline
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CampusDeepGreen,
                        disabledContentColor = CampusMutedGreen.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("undo_water_button")
                        .semantics {
                            contentDescription = undoWaterCd
                        }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_undo),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTodayActivitiesCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusOutline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CampusSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = null,
                    tint = CampusDeepGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = stringResource(R.string.empty_today_title),
                style = MaterialTheme.typography.titleMedium,
                color = CampusDeepGreen
            )
            Text(
                text = stringResource(R.string.empty_today_body),
                style = MaterialTheme.typography.bodyMedium,
                color = CampusMutedGreen,
                textAlign = TextAlign.Center
            )
        }
    }
}
