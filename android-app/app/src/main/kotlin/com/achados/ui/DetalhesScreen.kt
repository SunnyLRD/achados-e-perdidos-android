package com.achados.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.achados.AchadosViewModel

@Composable
fun DetalhesScreen(vm: AchadosViewModel, id: Long, onVoltar: () -> Unit) {
    val item by vm.item(id).collectAsState(initial = null)
    val usuario by vm.usuario.collectAsState()
    var confirmandoRemocao by remember { mutableStateOf(false) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onVoltar) { Text("←", style = MaterialTheme.typography.titleLarge) }
                Text("Detalhes", style = MaterialTheme.typography.headlineSmall)
            }

            val atual = item
            if (atual == null) {
                Text("Item não encontrado.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        atual.nome,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    )
                    Etiqueta(atual)
                }

                Linha("Local", atual.local)
                if (atual.categoria.isNotBlank()) Linha("Categoria", atual.categoria)
                if (atual.descricao.isNotBlank()) Linha("Descrição", atual.descricao)
                Linha("Contato", atual.contato)

                if (!atual.devolvido) {
                    if (usuario != null) {
                        Button(
                            onClick = { vm.marcarDevolvido(atual.id) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Marcar como devolvido") }
                    } else {
                        Text(
                            "Entre na sua conta para marcar este item como devolvido.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Só o administrador vê o botão de remover
                if (usuario?.admin == true) {
                    OutlinedButton(
                        onClick = { confirmandoRemocao = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text("Remover registro") }
                }
            }
        }
    }

    if (confirmandoRemocao) {
        AlertDialog(
            onDismissRequest = { confirmandoRemocao = false },
            title = { Text("Remover registro?") },
            text = { Text("Essa ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoRemocao = false
                    vm.removerItem(id)
                    onVoltar()
                }) { Text("Remover") }
            },
            dismissButton = {
                TextButton(onClick = { confirmandoRemocao = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun Linha(rotulo: String, valor: String) {
    Column {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}
