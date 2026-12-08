package com.achados.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.achados.data.Item
import com.achados.data.Tipo

/** Etiqueta colorida: Perdido (vermelho), Encontrado (verde) ou Devolvido (cinza). */
@Composable
fun Etiqueta(item: Item) {
    val (texto, fundo, cor) = when {
        item.devolvido -> Triple("Devolvido", CorDevolvidoFundo, CorDevolvidoTexto)
        item.tipo == Tipo.PERDIDO -> Triple("Perdido", CorPerdidoFundo, CorPerdidoTexto)
        else -> Triple("Encontrado", CorEncontradoFundo, CorEncontradoTexto)
    }
    Box(
        Modifier
            .background(fundo, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(texto, color = cor, style = MaterialTheme.typography.labelLarge)
    }
}
