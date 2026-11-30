package com.example.galeria.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5F8B),
    background = Color(0xFFF7F9FC),
    surface = Color(0xFFF7F9FC)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF93CCFF)
)

@Composable
fun GaleriaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
