package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOverlayStroke = androidx.compose.ui.graphics.Color(0xFF232732)

private val MiniSocialDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = OnCrimsonContainer,
    secondary = SkyInfo,
    onSecondary = TextPrimary,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldSuccess,
    onTertiary = ObsidianBg,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldSuccess,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = NavBarSurface,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardElevated,
    surfaceContainerHighest = SurfaceStroke,
    outline = SurfaceStroke,
    outlineVariant = ColorOverlayStroke,
    error = CrimsonLight,
    onError = ObsidianBg,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer
)

val MiniSocialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MiniSocialTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MiniSocialDarkColorScheme,
        typography = AppTypography,
        shapes = MiniSocialShapes,
        content = content
    )
}
