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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.achados.AchadosViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(vm: AchadosViewModel, onVoltar: () -> Unit) {
    val escopo = rememberCoroutineScope()
    var criandoConta by remember { mutableStateOf(false) }
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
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
                Text(
                    if (criandoConta) "Criar conta" else "Entrar",
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            if (criandoConta) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome") },
                    singleLine = true,
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("E-mail") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            OutlinedTextField(
                value = senha,
                onValueChange = { senha = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Senha") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )

            erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    escopo.launch {
                        val resultado = if (criandoConta) {
                            vm.criarConta(nome, email, senha)
                        } else {
                            vm.entrar(email, senha)
                        }
                        if (resultado == null) onVoltar() else erro = resultado
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (criandoConta) "Criar conta" else "Entrar") }

            TextButton(
                onClick = {
                    criandoConta = !criandoConta
                    erro = null
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (criandoConta) "Já tenho conta" else "Não tenho conta: criar agora") }

            if (!criandoConta) {
                Text(
                    "Administrador de teste: admin@campus.com / admin123",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
