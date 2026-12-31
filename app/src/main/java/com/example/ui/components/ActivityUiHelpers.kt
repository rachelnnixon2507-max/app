package com.example.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusSurfaceVariant
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@StringRes
fun ActivityType.labelRes(): Int = when (this) {
    ActivityType.WALKING -> R.string.activity_walking
    ActivityType.CYCLING -> R.string.activity_cycling
    ActivityType.BADMINTON -> R.string.activity_badminton
    ActivityType.GYM -> R.string.activity_gym
    ActivityType.OTHER -> R.string.activity_other
}

fun ActivityType.iconVector(): ImageVector = when (this) {
    ActivityType.WALKING -> Icons.AutoMirrored.Rounded.DirectionsWalk
    ActivityType.CYCLING -> Icons.AutoMirrored.Rounded.DirectionsBike
    ActivityType.BADMINTON -> Icons.Rounded.SportsTennis
    ActivityType.GYM -> Icons.Rounded.FitnessCenter
    ActivityType.OTHER -> Icons.Rounded.Bolt
}

@Composable
fun ActivityEntryRow(
    entry: ActivityEntry,
    onDelete: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "entry"
) {
    val label = stringResource(entry.type.labelRes())
    val formattedTime = remember(entry.createdAtMillis) {
        DateFormat.getTimeInstance(DateFormat.SHORT, Locale.getDefault())
            .format(Date(entry.createdAtMillis))
    }
    val deleteCd = stringResource(R.string.cd_delete_entry, label, entry.minutes)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
            .testTag("${testTagPrefix}_row_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CampusSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = entry.type.iconVector(),
                contentDescription = null,
                tint = CampusDeepGreen,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = CampusDeepGreen
            )
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.bodySmall,
                color = CampusMutedGreen
            )
        }

        Text(
            text = stringResource(R.string.entry_minutes_format, entry.minutes),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CampusDeepGreen,
            modifier = Modifier.padding(end = 4.dp)
        )

        IconButton(
            onClick = { onDelete(entry) },
            modifier = Modifier
                .testTag("${testTagPrefix}_delete_${entry.id}")
                .semantics { contentDescription = deleteCd }
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = CampusMutedGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
