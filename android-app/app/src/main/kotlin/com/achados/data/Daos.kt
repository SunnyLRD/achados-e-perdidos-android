package com.achados.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM itens ORDER BY id DESC")
    fun todos(): Flow<List<Item>>

    @Query("SELECT * FROM itens WHERE id = :id LIMIT 1")
    fun porId(id: Long): Flow<Item?>

    @Insert
    suspend fun inserir(item: Item): Long

    @Query("UPDATE itens SET devolvido = 1 WHERE id = :id")
    suspend fun marcarDevolvido(id: Long)

    @Query("DELETE FROM itens WHERE id = :id")
    suspend fun remover(id: Long)
}

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscar(email: String): Usuario?

    /** Retorna -1 se já existia um usuário com esse e-mail. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserir(usuario: Usuario): Long
}
