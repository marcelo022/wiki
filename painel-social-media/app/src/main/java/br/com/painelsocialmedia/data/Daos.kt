package br.com.painelsocialmedia.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    @Query("SELECT * FROM clientes ORDER BY nome COLLATE NOCASE")
    fun observarTodos(): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes ORDER BY nome COLLATE NOCASE")
    suspend fun listarTodos(): List<Cliente>

    @Query("SELECT * FROM clientes WHERE id = :id")
    fun observar(id: Long): Flow<Cliente?>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun buscar(id: Long): Cliente?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(cliente: Cliente): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirTodos(clientes: List<Cliente>)

    @Update
    suspend fun atualizar(cliente: Cliente)

    @Delete
    suspend fun excluir(cliente: Cliente)

    @Query("DELETE FROM clientes")
    suspend fun excluirTodos()
}

@Dao
interface FerramentaDao {
    @Query("SELECT * FROM ferramentas ORDER BY id")
    fun observarTodas(): Flow<List<Ferramenta>>

    @Query("SELECT * FROM ferramentas ORDER BY id")
    suspend fun listarTodas(): List<Ferramenta>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(ferramenta: Ferramenta): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirTodas(ferramentas: List<Ferramenta>)

    @Update
    suspend fun atualizar(ferramenta: Ferramenta)

    @Delete
    suspend fun excluir(ferramenta: Ferramenta)

    @Query("DELETE FROM ferramentas")
    suspend fun excluirTodas()
}

@Dao
interface TarefaDao {
    @Query("SELECT * FROM tarefas_feitas WHERE dia BETWEEN :inicio AND :fim")
    fun observarPeriodo(inicio: Long, fim: Long): Flow<List<TarefaFeita>>

    @Query("SELECT * FROM tarefas_feitas")
    suspend fun listarTodas(): List<TarefaFeita>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(tarefa: TarefaFeita)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirTodas(tarefas: List<TarefaFeita>)

    @Delete
    suspend fun excluir(tarefa: TarefaFeita)

    @Query("DELETE FROM tarefas_feitas")
    suspend fun excluirTodas()
}
