package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MagicCutDarkColorScheme = darkColorScheme(
    primary = RoyalPurple,
    onPrimary = StudioBlack,
    primaryContainer = RoyalPurpleSoft,
    onPrimaryContainer = TextPrimary,
    secondary = ElectricCyan,
    onSecondary = StudioBlack,
    secondaryContainer = ElectricCyanSoft,
    onSecondaryContainer = ElectricCyan,
    tertiary = StudioGold,
    onTertiary = StudioBlack,
    tertiaryContainer = StudioGoldSoft,
    onTertiaryContainer = StudioGold,
    background = StudioBlack,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioBlack,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHigh,
    outline = StudioBorder,
    outlineVariant = StudioBorder.copy(alpha = 0.55f),
    error = ErrorCrimson,
    onError = StudioBlack
)

private val MagicCutLightColorScheme = lightColorScheme(
    primary = RoyalPurpleDeep,
    onPrimary = StudioLightSurface,
    primaryContainer = StudioLightSurfaceHigh,
    onPrimaryContainer = LightTextPrimary,
    secondary = ElectricCyanDeep,
    onSecondary = StudioLightSurface,
    secondaryContainer = StudioLightSurfaceElevated,
    onSecondaryContainer = ElectricCyanDeep,
    tertiary = StudioGoldDeep,
    onTertiary = StudioLightSurface,
    tertiaryContainer = StudioLightSurfaceElevated,
    onTertiaryContainer = StudioGoldDeep,
    background = StudioLightBackground,
    onBackground = LightTextPrimary,
    surface = StudioLightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = StudioLightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = StudioLightSurface,
    surfaceContainerLow = StudioLightBackground,
    surfaceContainer = StudioLightSurfaceElevated,
    surfaceContainerHigh = StudioLightSurfaceHigh,
    outline = StudioLightBorder,
    outlineVariant = StudioLightBorder.copy(alpha = 0.7f),
    error = ErrorCrimson,
    onError = StudioLightSurface
)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MagicCutProTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) MagicCutDarkColorScheme else MagicCutLightColorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content
    )
}
