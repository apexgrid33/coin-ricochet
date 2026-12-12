package com.vurmiri2.zukput.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CoinRicochetScheme = darkColorScheme(
    primary = Brass,
    onPrimary = OnBrass,
    primaryContainer = BrassPatina,
    onPrimaryContainer = BrassPolished,
    secondary = PatinaTeal,
    onSecondary = OnBrass,
    secondaryContainer = FeltGreen,
    onSecondaryContainer = PatinaTeal,
    tertiary = BrassPolished,
    onTertiary = OnBrass,
    background = LacquerBlack,
    onBackground = TextPrimary,
    surface = SurfaceLacquer,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = BrassPatina,
    error = CopperWarn,
    onError = OnBrass
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoinRicochetScheme,
        typography = AppTypography,
        content = content
    )
}
