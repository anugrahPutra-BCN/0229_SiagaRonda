package com.example.siagaronda.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = LanternAmberDark,
    onPrimary = OnLanternAmberDark,
    primaryContainer = LanternContainerDark,
    onPrimaryContainer = OnLanternContainerDark,
    secondary = WoodBrownDark,
    onSecondary = OnWoodBrownDark,
    secondaryContainer = WoodContainerDark,
    onSecondaryContainer = OnWoodContainerDark,
    tertiary = BrickDark,
    onTertiary = OnBrickDark,
    tertiaryContainer = BrickContainerDark,
    onTertiaryContainer = OnBrickContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    error = ErrorRedDark,
    onError = OnErrorRedDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    outline = OutlineDark,
    inverseSurface = InverseSurfaceDark,
    inverseOnSurface = InverseOnSurfaceDark,
    inversePrimary = InversePrimaryDark,
    surfaceTint = LanternAmberDark,
    scrim = PitchBlack
)

private val LightColorScheme = lightColorScheme(
    primary = LanternAmber,
    onPrimary = OnLanternAmber,
    primaryContainer = LanternContainer,
    onPrimaryContainer = OnLanternContainer,
    secondary = WoodBrown,
    onSecondary = OnWoodBrown,
    secondaryContainer = WoodContainer,
    onSecondaryContainer = OnWoodContainer,
    tertiary = BrickRed,
    onTertiary = OnBrickRed,
    tertiaryContainer = BrickContainer,
    onTertiaryContainer = OnBrickContainer,
    background = CreamBackground,
    onBackground = WarmInk,
    surface = WarmSurface,
    onSurface = WarmInk,
    surfaceVariant = CreamVariant,
    onSurfaceVariant = WarmOnVariant,
    surfaceContainerLowest = WarmSurface,
    surfaceContainerLow = CreamSurfaceLow,
    surfaceContainer = CreamBackground,
    surfaceContainerHigh = CreamSurfaceHigh,
    surfaceContainerHighest = CreamVariant,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    outline = WarmOutline,
    inverseSurface = PitchBlack,
    inverseOnSurface = CreamLight,
    inversePrimary = LanternAmber,
    surfaceTint = LanternAmber,
    scrim = PitchBlack
)

@Composable
fun SiagaRondaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
