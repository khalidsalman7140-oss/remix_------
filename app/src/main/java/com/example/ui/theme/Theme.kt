package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = TextDark,
    secondary = CyberTeal,
    onSecondary = TextDark,
    tertiary = ElectricPink,
    background = CosmicBg,
    onBackground = TextWhite,
    surface = CardSlate,
    onSurface = TextWhite,
    surfaceVariant = CardSlateElevated,
    onSurfaceVariant = TextGray
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
