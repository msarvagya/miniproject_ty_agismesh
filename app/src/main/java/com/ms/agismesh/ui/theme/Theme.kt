package com.ms.agismesh.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealGreen = Color(0xFF128C7E)
val LightGreen = Color(0xFF25D366)
val ChatBackground = Color(0xFFEFE7EE)
val BubbleSender = Color(0xFFE7FFDB)
val BubbleReceiver = Color(0xFFFFFFFF)

private val ModernColorScheme = lightColorScheme(
    primary = TealGreen,
    secondary = LightGreen,
    background = Color(0xFFFAFAFA),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

@Composable
fun AGISMESHTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ModernColorScheme,
        typography = Typography, // Uses default M3 typography
        content = content
    )
}