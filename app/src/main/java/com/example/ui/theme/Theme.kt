package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusFitColorScheme = lightColorScheme(
    primary = CampusDeepGreen,
    onPrimary = CampusSurface,
    primaryContainer = CampusLime,
    onPrimaryContainer = CampusLimeDarkInk,
    secondary = CampusWaterInk,
    onSecondary = CampusSurface,
    secondaryContainer = CampusWaterTint,
    onSecondaryContainer = CampusWaterInk,
    tertiary = CampusLimeStrong,
    onTertiary = CampusDeepGreen,
    tertiaryContainer = CampusLimeTint,
    onTertiaryContainer = CampusDeepGreen,
    background = CampusBackground,
    onBackground = CampusDeepGreen,
    surface = CampusSurface,
    onSurface = CampusDeepGreen,
    surfaceVariant = CampusSurfaceVariant,
    onSurfaceVariant = CampusMutedGreen,
    surfaceContainerLowest = CampusSurface,
    surfaceContainerLow = CampusBackground,
    surfaceContainer = CampusSurfaceSubtle,
    surfaceContainerHigh = CampusSurfaceVariant,
    surfaceContainerHighest = CampusRingTrack,
    outline = CampusOutline,
    outlineVariant = CampusOutline,
    error = CampusError,
    onError = CampusSurface,
    errorContainer = CampusErrorTint,
    onErrorContainer = CampusError
)

private val CampusFitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CampusFitTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CampusFitColorScheme,
        typography = CampusFitTypography,
        shapes = CampusFitShapes,
        content = content
    )
}
