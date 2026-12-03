package com.example.focusbuilder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MintGreen,
    secondary = SkyBlue,
    tertiary = Lavender,
    background = Cream,
    surface = White,
    onPrimary = TealSlate,
    onSecondary = TealSlate,
    onTertiary = TealSlate,
    onBackground = TealSlate,
    onSurface = TealSlate,
    surfaceVariant = SurfaceTint
)

@Composable
fun FocusBuilderTheme(
    content: @Composable () -> Unit
) {
    // System bar colours/icons are set by enableEdgeToEdge() in MainActivity.
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
