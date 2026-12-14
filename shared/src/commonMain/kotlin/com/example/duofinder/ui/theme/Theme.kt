package com.example.duofinder.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Night = darkColorScheme(
    primary = Lavender, onPrimary = Midnight,
    primaryContainer = Color(0xFF302850), onPrimaryContainer = Ink,
    secondary = Color(0xFF75DAFF), onSecondary = Midnight,
    secondaryContainer = Color(0xFF342B59), onSecondaryContainer = Lavender,
    tertiary = Mint, onTertiary = Midnight,
    background = Midnight, onBackground = Ink,
    surface = Midnight, onSurface = Ink,
    surfaceVariant = Panel, onSurfaceVariant = Muted,
    surfaceContainerLowest = Midnight, surfaceContainerLow = Navigation,
    surfaceContainer = Panel, surfaceContainerHigh = Color(0xFF222535),
    surfaceContainerHighest = Color(0xFF292D40),
    outline = Color(0xFF757C98), outlineVariant = Color(0xFF343747),
    error = Color(0xFFFF939A)
)

/**
 * Supplies shared typography, shapes and colours. The default palette matches the dark game
 * browser.
 */
@Composable
fun DuoFinderTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) Night else lightColorScheme(primary = Violet),
        typography = Typography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(10.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}
