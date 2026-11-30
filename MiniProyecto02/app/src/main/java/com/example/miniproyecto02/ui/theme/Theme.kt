package com.example.miniproyecto02.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = AzulPrimarioOscuro,
    onPrimary = AzulSobrePrimarioOscuro,
    primaryContainer = AzulContenedorOscuro,
    onPrimaryContainer = AzulSobreContenedorOscuro,
    secondary = VerdeSecundarioOscuro,
    secondaryContainer = VerdeContenedorOscuro,
    tertiary = TealTerciarioOscuro,
    tertiaryContainer = TealContenedorOscuro
)

private val LightColorScheme = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = AzulSobrePrimario,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = AzulSobreContenedor,
    secondary = VerdeSecundario,
    secondaryContainer = VerdeContenedor,
    tertiary = TealTerciario,
    tertiaryContainer = TealContenedor
)

@Composable
fun MiniProyecto02Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Se usa la paleta propia para mantener la identidad visual en todos los equipos
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
