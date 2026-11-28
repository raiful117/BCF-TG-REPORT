package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BcfDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = ObsidianBg,
    primaryContainer = CyberCyanDim,
    onPrimaryContainer = CyberCyan,
    secondary = NeonGreen,
    onSecondary = ObsidianBg,
    secondaryContainer = NeonGreenDim,
    onSecondaryContainer = NeonGreen,
    tertiary = CyberViolet,
    onTertiary = TextPrimary,
    tertiaryContainer = CyberVioletDim,
    onTertiaryContainer = ColorTokens.VioletLight,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianOutline,
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonAlertDim,
    onErrorContainer = CrimsonAlert,
)

private object ColorTokens {
    val VioletLight = androidx.compose.ui.graphics.Color(0xFFD2B8FF)
}

private val BcfShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun BcfReportTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BcfDarkColorScheme,
        typography = BcfTypography,
        shapes = BcfShapes,
        content = content
    )
}
