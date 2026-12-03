package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CosmicColorScheme = darkColorScheme(
    primary = HoloCyan,
    secondary = CloudPurple,
    tertiary = HoloPink,
    background = SlateDark,
    surface = SlateCard,
    onBackground = FontPrimary,
    onSurface = FontPrimary,
    primaryContainer = SlateCardLight,
    onPrimaryContainer = FontPrimary,
    outline = BorderColor
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmicColorScheme,
        typography = Typography,
        content = content
    )
}
