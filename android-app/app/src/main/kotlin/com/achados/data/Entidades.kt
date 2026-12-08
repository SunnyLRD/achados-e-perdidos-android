package com.achados.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabela "itens": cada registro é um item perdido ou encontrado. */
@Entity(tableName = "itens")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val descricao: String = "",
    val categoria: String = "",
    val local: String,
    val tipo: String, // "PERDIDO" ou "ENCONTRADO"
    val contato: String,
    val devolvido: Boolean = false,
    val criadoPor: String = "", // e-mail de quem registrou
)

/** Tabela "usuarios": quem pode fazer login (usuário comum ou administrador). */
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val email: String,
    val nome: String,
    val senhaHash: String,
    val admin: Boolean = false,
)

object Tipo {
    const val PERDIDO = "PERDIDO"
    const val ENCONTRADO = "ENCONTRADO"
}
