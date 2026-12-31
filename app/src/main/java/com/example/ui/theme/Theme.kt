package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StealthDarkColorScheme = darkColorScheme(
    primary = StealthEmerald,
    onPrimary = OnEmerald,
    primaryContainer = StealthEmeraldContainer,
    onPrimaryContainer = StealthEmerald,
    secondary = TacticalCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = TacticalCyanContainer,
    onSecondaryContainer = TacticalCyan,
    tertiary = SignalAmber,
    onTertiary = ObsidianVoid,
    tertiaryContainer = SignalAmberContainer,
    onTertiaryContainer = SignalAmber,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = HairlineBorder,
    outline = HairlineBright,
    outlineVariant = HairlineBorder,
    error = PanicCrimson,
    onError = TextPrimary,
    errorContainer = PanicCrimsonContainer,
    onErrorContainer = PanicCrimson
)

val StealthShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StealthVaultTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StealthDarkColorScheme,
        typography = StealthTypography,
        shapes = StealthShapes,
        content = content
    )
}
