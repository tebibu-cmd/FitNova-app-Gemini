package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PremiumDarkColorScheme = darkColorScheme(
    primary = FitNovaNeonGreen,
    onPrimary = FitNovaBlack,
    secondary = FitNovaWhite,
    onSecondary = FitNovaBlack,
    tertiary = FitNovaNeonGreen,
    background = FitNovaBlack,
    onBackground = FitNovaWhite,
    surface = FitNovaDarkGray,
    onSurface = FitNovaWhite,
    surfaceVariant = FitNovaMediumGray,
    onSurfaceVariant = FitNovaWhite,
    outline = FitNovaLightGray
)

@Composable
fun FitNovaTheme(
    content: @Composable () -> Unit
) {
    // We enforce the premium dark UI context for both modes to ensure visual consistency
    // as requested by the user's specific theme aesthetic.
    MaterialTheme(
        colorScheme = PremiumDarkColorScheme,
        typography = Typography,
        content = content
    )
}
