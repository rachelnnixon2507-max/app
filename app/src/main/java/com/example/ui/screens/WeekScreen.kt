package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.CampusFitUiState
import com.example.ui.WeekDaySummary
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeTint
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusOutline
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceVariant
import com.example.ui.theme.CampusWaterInk
import com.example.ui.theme.CampusWaterTint
import java.util.Locale

@Composable
fun WeekScreen(
    state: CampusFitUiState,
    onSelectDay: (String) -> Unit,
    onDeleteActivity: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDay = state.selectedWeekDay
    val chartScaleMax = maxOf(
        state.dailyGoalMinutes,
        state.weekDays.maxOfOrNull { it.activeMinutes } ?: 0,
        1
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("week_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "week_header") {
            Text(
                text = stringResource(R.string.week_title),
                style = MaterialTheme.typography.headlineMedium,
                color = CampusDeepGreen,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .semantics { heading() }
            )
        }

        item(key = "week_chart_card") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CampusSurface,
                border = BorderStroke(1.dp, CampusOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.week_total_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = CampusMutedGreen
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = state.weeklyTotalMinutes.toString(),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = CampusDeepGreen,
                                    modifier = Modifier.testTag("weekly_total_value")
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.label_minutes_unit),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CampusMutedGreen,
                                    modifier = Modifier.padding(bottom = 7.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CampusSurfaceVariant
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.week_average_format,
                                    state.weeklyAverageMinutes
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = CampusDeepGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        state.weekDays.forEach { summary ->
                            val isSelected = summary.dateIso == selectedDay?.dateIso
                            WeekBarColumn(
                                summary = summary,
                                scaleMax = chartScaleMax,
                                isSelected = isSelected,
                                onClick = { onSelectDay(summary.dateIso) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (state.isWeekEmpty) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CampusSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("week_empty_banner")
                        ) {
                            Text(
                                text = stringResource(R.string.week_empty_banner),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CampusDeepGreen,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedDay != null) {
            item(key = "selected_day_detail") {
                SelectedDayDetailCard(
                    summary = selectedDay,
                    onDeleteActivity = onDeleteActivity
                )
            }
        }
    }
}

@Composable
private fun WeekBarColumn(
    summary: WeekDaySummary,
    scaleMax: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weekday = summary.day.shortWeekdayLabel(Locale.getDefault()).take(3)
    val dayNumber = summary.day.dayNumberLabel()
    val fullDate = summary.day.fullDisplayDate(Locale.getDefault())
    val fraction = if (summary.activeMinutes <= 0) {
        0f
    } else {
        (summary.activeMinutes.toFloat() / scaleMax.toFloat()).coerceIn(0.06f, 1f)
    }
    val cdText = if (isSelected) {
        stringResource(R.string.cd_week_bar_selected, fullDate, summary.activeMinutes)
    } else {
        stringResource(R.string.cd_week_bar, fullDate, summary.activeMinutes)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag("week_bar_${summary.dateIso}")
            .semantics {
                selected = isSelected
                contentDescription = cdText
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = summary.activeMinutes.toString(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (summary.activeMinutes > 0 || isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (summary.activeMinutes > 0 || isSelected) CampusDeepGreen else CampusMutedGreen,
            modifier = Modifier.testTag("week_bar_value_${summary.dateIso}")
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .width(28.dp)
                .height(120.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CampusSurfaceVariant),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (fraction > 0f) {
                val barShape = RoundedCornerShape(10.dp)
                val barColor = if (isSelected) CampusLime else CampusDeepGreen
                val barModifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction)
                    .clip(barShape)
                    .background(barColor)
                    .let { base ->
                        if (isSelected) {
                            base.border(1.5.dp, CampusDeepGreen, barShape)
                        } else {
                            base
                        }
                    }
                Box(modifier = barModifier)
            } else if (isSelected) {
                // Subtle baseline indicator so selecting a zero-minute day is clearly visible
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CampusLime)
                        .border(1.dp, CampusDeepGreen, RoundedCornerShape(6.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (isSelected) CampusDeepGreen else CampusSurface)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = weekday,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) CampusSurface else CampusMutedGreen
                )
                Text(
                    text = dayNumber,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) CampusLime else CampusDeepGreen
                )
            }
        }
    }
}

@Composable
private fun SelectedDayDetailCard(
    summary: WeekDaySummary,
    onDeleteActivity: (ActivityEntry) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusOutline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("week_selected_day_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = summary.day.fullDisplayDate(Locale.getDefault()),
                        style = MaterialTheme.typography.titleLarge,
                        color = CampusDeepGreen,
                        modifier = Modifier.testTag("week_selected_day_title")
                    )
                    if (summary.isToday) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CampusLimeTint
                        ) {
                            Text(
                                text = stringResource(R.string.week_selected_today),
                                style = MaterialTheme.typography.labelSmall,
                                color = CampusDeepGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CampusLimeTint
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = CampusDeepGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    R.string.week_active_summary,
                                    summary.activeMinutes
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = CampusDeepGreen,
                                modifier = Modifier.testTag("week_selected_active_total")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CampusWaterTint
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = CampusWaterInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.week_water_summary, summary.waterMl),
                                style = MaterialTheme.typography.labelMedium,
                                color = CampusWaterInk,
                                modifier = Modifier.testTag("week_selected_water_total")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = CampusOutline, thickness = 1.dp)

            if (summary.entries.isEmpty()) {
                Text(
                    text = stringResource(R.string.week_day_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampusMutedGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp)
                        .testTag("week_selected_day_empty")
                )
            } else {
                summary.entries.forEachIndexed { index, entry ->
                    ActivityEntryRow(
                        entry = entry,
                        onDelete = onDeleteActivity,
                        testTagPrefix = "week_entry"
                    )
                    if (index < summary.entries.lastIndex) {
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
