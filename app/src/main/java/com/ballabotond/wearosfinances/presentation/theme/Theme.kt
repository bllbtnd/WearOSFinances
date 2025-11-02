package com.ballabotond.wearosfinances.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

private val wearColorPalette: Colors = Colors(
    primary = Color(0xFF00C853), // Vibrant green
    primaryVariant = Color(0xFF00E676),
    secondary = Color(0xFF448AFF), // Bright blue
    secondaryVariant = Color(0xFF2979FF),
    background = Color(0xFF000000),
    surface = Color(0xFF1A1A1A),
    error = Color(0xFFFF5252),
    onPrimary = Color(0xFF000000), // Black text on green for better contrast
    onSecondary = Color.White,
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0),
    onSurfaceVariant = Color(0xFF9E9E9E),
    onError = Color.White
)

@Composable
fun FinancesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = wearColorPalette,
        content = content
    )
}