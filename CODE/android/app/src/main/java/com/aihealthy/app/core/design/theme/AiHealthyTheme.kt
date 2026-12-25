package com.aihealthy.app.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthyShapes
import com.aihealthy.app.core.design.typography.AiHealthyTypography

private val VibrantLightColorScheme = lightColorScheme(
    primary = AiHealthyColors.Primary,
    onPrimary = AiHealthyColors.OnPrimary,
    primaryContainer = AiHealthyColors.PrimaryContainer,
    onPrimaryContainer = AiHealthyColors.OnPrimaryContainer,
    secondary = AiHealthyColors.AccentBlueDark,
    onSecondary = AiHealthyColors.Surface,
    secondaryContainer = AiHealthyColors.AccentBlueContainer,
    onSecondaryContainer = AiHealthyColors.OnAccentBlueContainer,
    tertiary = AiHealthyColors.AccentPurpleDark,
    onTertiary = AiHealthyColors.Surface,
    tertiaryContainer = AiHealthyColors.AccentPurpleContainer,
    onTertiaryContainer = AiHealthyColors.OnAccentPurpleContainer,
    background = AiHealthyColors.Background,
    onBackground = AiHealthyColors.TextPrimary,
    surface = AiHealthyColors.Surface,
    onSurface = AiHealthyColors.TextPrimary,
    surfaceVariant = AiHealthyColors.SurfaceLow,
    onSurfaceVariant = AiHealthyColors.TextSecondary,
    surfaceContainerLowest = AiHealthyColors.Surface,
    surfaceContainerLow = AiHealthyColors.Background,
    surfaceContainer = AiHealthyColors.SurfaceLow,
    surfaceContainerHigh = AiHealthyColors.SurfaceHigh,
    surfaceContainerHighest = AiHealthyColors.Border,
    outline = AiHealthyColors.TextMuted,
    outlineVariant = AiHealthyColors.Border,
    error = AiHealthyColors.Error,
    onError = AiHealthyColors.OnError,
    errorContainer = AiHealthyColors.ErrorContainer,
    onErrorContainer = AiHealthyColors.OnErrorContainer
)

@Composable
fun AiHealthyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VibrantLightColorScheme,
        typography = AiHealthyTypography,
        shapes = AiHealthyShapes,
        content = content
    )
}
