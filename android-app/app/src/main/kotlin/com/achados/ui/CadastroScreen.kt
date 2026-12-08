@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.achados.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.achados.data.Item
import com.achados.data.Tipo

@Composable
fun CadastroScreen(vm: AchadosViewModel, onVoltar: () -> Unit) {
    val usuario by vm.usuario.collectAsState()

    var tipo by remember { mutableStateOf(Tipo.PERDIDO) }
    var nome by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var local by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var contato by remember { mutableStateOf(usuario?.email ?: "") }
    var erro by remember { mutableStateOf<String?>(null) }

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
                Text("Cadastrar item", style = MaterialTheme.typography.headlineSmall)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tipo == Tipo.PERDIDO,
                    onClick = { tipo = Tipo.PERDIDO },
                    label = { Text("Perdi algo") },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = tipo == Tipo.ENCONTRADO,
                    onClick = { tipo = Tipo.ENCONTRADO },
                    label = { Text("Achei algo") },
                    modifier = Modifier.weight(1f),
                )
            }

            Campo(nome, { nome = it }, "Nome do item")
            Campo(categoria, { categoria = it }, "Categoria")
            Campo(local, { local = it }, "Local")
            Campo(descricao, { descricao = it }, "Descrição", linhaUnica = false)
            Campo(contato, { contato = it }, "Seu contato")

            erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    if (nome.isBlank() || local.isBlank() || contato.isBlank()) {
                        erro = "Preencha nome, local e contato."
                    } else {
                        vm.salvarItem(
                            Item(
                                nome = nome.trim(),
                                descricao = descricao.trim(),
                                categoria = categoria.trim(),
                                local = local.trim(),
                                tipo = tipo,
                                contato = contato.trim(),
                            ),
                        )
                        onVoltar()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) { Text("Salvar item") }
        }
    }
}

@Composable
private fun Campo(valor: String, aoMudar: (String) -> Unit, rotulo: String, linhaUnica: Boolean = true) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(rotulo) },
        label = if (valor.isNotEmpty()) ({ Text(rotulo) }) else null,
        singleLine = linhaUnica,
        minLines = if (linhaUnica) 1 else 3,
    )
}
