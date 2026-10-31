package com.example.duofinder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun EmptyActivityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme(
            primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80,
        ) else lightColorScheme(
            primary = Purple40, secondary = PurpleGrey40, tertiary = Pink40,
        ),
        typography = Typography,
        content = content,
    )
}
