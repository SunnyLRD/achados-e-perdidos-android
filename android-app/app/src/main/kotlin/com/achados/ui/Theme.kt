package com.achados.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cores seguindo o protótipo (tema escuro)
private val Esquema = darkColorScheme(
    primary = Color(0xFF7AB8F5),
    onPrimary = Color(0xFF00203A),
    primaryContainer = Color(0xFF00213F),
    onPrimaryContainer = Color(0xFF7AB8F5),
    background = Color(0xFF171717),
    onBackground = Color(0xFFEDEDED),
    surface = Color(0xFF1C1C1C),
    onSurface = Color(0xFFEDEDED),
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = Color(0xFFB0B0B0),
    outline = Color(0xFF3A3A3A),
    error = Color(0xFFE57373),
)

val CorPerdidoFundo = Color(0xFF3D1212)
val CorPerdidoTexto = Color(0xFFE57373)
val CorEncontradoFundo = Color(0xFF14301A)
val CorEncontradoTexto = Color(0xFF4CAF50)
val CorDevolvidoFundo = Color(0xFF2A2A2A)
val CorDevolvidoTexto = Color(0xFFB0B0B0)

@Composable
fun AchadosTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, content = content)
}
