package com.achados

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.achados.data.AppDatabase
import com.achados.data.Item
import com.achados.data.Tipo
import com.achados.data.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.MessageDigest

enum class Filtro { TODOS, PERDIDOS, ENCONTRADOS }

private fun String.sha256(): String =
    MessageDigest.getInstance("SHA-256")
        .digest(toByteArray())
        .joinToString("") { "%02x".format(it) }

class AchadosViewModel(app: Application) : AndroidViewModel(app) {

    private val banco = AppDatabase.obter(app)
    private val itemDao = banco.itemDao()
    private val usuarioDao = banco.usuarioDao()

    val busca = MutableStateFlow("")
    val filtro = MutableStateFlow(Filtro.TODOS)
    val usuario = MutableStateFlow<Usuario?>(null)

    /** Lista já filtrada pela busca (nome, local ou categoria) e pelo filtro de tipo. */
    val itens: StateFlow<List<Item>> = combine(itemDao.todos(), busca, filtro) { lista, texto, tipo ->
        val termo = texto.trim().lowercase()
        lista.filter { item ->
            val combinaBusca = termo.isEmpty() ||
                item.nome.lowercase().contains(termo) ||
                item.local.lowercase().contains(termo) ||
                item.categoria.lowercase().contains(termo)
            val combinaTipo = when (tipo) {
                Filtro.TODOS -> true
                Filtro.PERDIDOS -> item.tipo == Tipo.PERDIDO
                Filtro.ENCONTRADOS -> item.tipo == Tipo.ENCONTRADO
            }
            combinaBusca && combinaTipo
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Garante que o administrador existe (admin@campus.com / admin123).
        viewModelScope.launch {
            usuarioDao.inserir(
                Usuario("admin@campus.com", "Administrador", "admin123".sha256(), admin = true),
            )
        }
    }

    fun item(id: Long): Flow<Item?> = itemDao.porId(id)

    // ---------- Login ----------

    /** Retorna a mensagem de erro, ou null se deu certo. */
    suspend fun entrar(email: String, senha: String): String? {
        val encontrado = usuarioDao.buscar(email.trim().lowercase()) ?: return "Usuário não encontrado."
        if (encontrado.senhaHash != senha.sha256()) return "Senha incorreta."
        usuario.value = encontrado
        return null
    }

    suspend fun criarConta(nome: String, email: String, senha: String): String? {
        if (nome.isBlank() || email.isBlank() || senha.length < 4) {
            return "Preencha nome, e-mail e uma senha com pelo menos 4 caracteres."
        }
        val novo = Usuario(email.trim().lowercase(), nome.trim(), senha.sha256())
        if (usuarioDao.inserir(novo) == -1L) return "Já existe uma conta com esse e-mail."
        usuario.value = novo
        return null
    }

    fun sair() {
        usuario.value = null
    }

    // ---------- Itens ----------

    fun salvarItem(item: Item) {
        viewModelScope.launch { itemDao.inserir(item.copy(criadoPor = usuario.value?.email ?: "")) }
    }

    fun marcarDevolvido(id: Long) {
        viewModelScope.launch { itemDao.marcarDevolvido(id) }
    }

    fun removerItem(id: Long) {
        if (usuario.value?.admin != true) return // só o administrador remove
        viewModelScope.launch { itemDao.remover(id) }
    }
}
