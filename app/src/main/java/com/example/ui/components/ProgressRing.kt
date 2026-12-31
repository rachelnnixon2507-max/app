package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeStrong
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusRingTrack

@Composable
fun ProgressRing(
    activeMinutes: Int,
    goalMinutes: Int,
    cappedProgress: Float,
    modifier: Modifier = Modifier,
    diameter: Dp = 208.dp,
    strokeWidth: Dp = 18.dp
) {
    val safeTarget = cappedProgress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = safeTarget,
        animationSpec = tween(durationMillis = 360),
        label = "active_minutes_ring"
    )
    val isGoalReached = activeMinutes >= goalMinutes && goalMinutes > 0
    val arcColor = if (isGoalReached) CampusLimeStrong else CampusLime
    val ringPercent = (safeTarget * 100f).toInt()
    val cdText = stringResource(R.string.cd_progress_ring, activeMinutes, goalMinutes, ringPercent)

    Box(
        modifier = modifier
            .size(diameter)
            .testTag("progress_ring"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(diameter)
                .clearAndSetSemantics { contentDescription = cdText }
        ) {
            val strokePx = strokeWidth.toPx()
            val arcDiameter = size.minDimension - strokePx
            val topLeft = Offset(
                x = (size.width - arcDiameter) / 2f,
                y = (size.height - arcDiameter) / 2f
            )
            val arcSize = Size(arcDiameter, arcDiameter)

            drawArc(
                color = CampusRingTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedProgress > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = activeMinutes.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = CampusDeepGreen,
                modifier = Modifier.testTag("today_active_minutes_value")
            )
            Text(
                text = stringResource(R.string.label_minutes_unit),
                style = MaterialTheme.typography.titleMedium,
                color = CampusMutedGreen
            )
        }
    }
}
