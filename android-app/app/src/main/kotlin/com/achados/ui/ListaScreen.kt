@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.achados.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.achados.AchadosViewModel
import com.achados.Filtro
import com.achados.data.Item

@Composable
fun ListaScreen(
    vm: AchadosViewModel,
    onAbrir: (Long) -> Unit,
    onCadastrar: () -> Unit,
    onEntrar: () -> Unit,
) {
    val itens by vm.itens.collectAsState()
    val busca by vm.busca.collectAsState()
    val filtro by vm.filtro.collectAsState()
    val usuario by vm.usuario.collectAsState()

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Cabeçalho
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Achados e perdidos", style = MaterialTheme.typography.headlineSmall)
                    usuario?.let {
                        Text(
                            "Olá, ${it.nome}" + if (it.admin) " (admin)" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (usuario == null) {
                    TextButton(onClick = onEntrar) { Text("Entrar") }
                } else {
                    TextButton(onClick = { vm.sair() }) { Text("Sair") }
                }
            }

            // Busca
            OutlinedTextField(
                value = busca,
                onValueChange = { vm.busca.value = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar por nome ou local") },
                singleLine = true,
            )

            // Filtros
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filtro == Filtro.TODOS, onClick = { vm.filtro.value = Filtro.TODOS }, label = { Text("Todos") })
                FilterChip(selected = filtro == Filtro.PERDIDOS, onClick = { vm.filtro.value = Filtro.PERDIDOS }, label = { Text("Perdidos") })
                FilterChip(selected = filtro == Filtro.ENCONTRADOS, onClick = { vm.filtro.value = Filtro.ENCONTRADOS }, label = { Text("Encontrados") })
            }

            // Lista
            LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (itens.isEmpty()) {
                    item {
                        Text(
                            "Nenhum item encontrado.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 24.dp),
                        )
                    }
                }
                items(itens, key = { it.id }) { item -> CartaoItem(item, onClick = { onAbrir(item.id) }) }
            }

            Button(
                onClick = onCadastrar,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) { Text("Cadastrar item") }
        }
    }
}

@Composable
private fun CartaoItem(item: Item, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    item.nome,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Etiqueta(item)
            }
            Text(item.local, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
