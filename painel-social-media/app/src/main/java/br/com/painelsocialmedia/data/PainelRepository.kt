package br.com.painelsocialmedia.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Ponto único de acesso aos dados do app (banco Room + ajustes do DataStore). */
class PainelRepository(
    private val db: AppDatabase,
    val ajustesRepository: AjustesRepository
) {
    private val clienteDao = db.clienteDao()
    private val ferramentaDao = db.ferramentaDao()
    private val tarefaDao = db.tarefaDao()

    val clientes: Flow<List<Cliente>> = clienteDao.observarTodos()
    val ferramentas: Flow<List<Ferramenta>> = ferramentaDao.observarTodas()
    val ajustes: Flow<Ajustes> = ajustesRepository.ajustes

    fun cliente(id: Long): Flow<Cliente?> = clienteDao.observar(id)
    suspend fun buscarCliente(id: Long): Cliente? = clienteDao.buscar(id)
    suspend fun listarClientes(): List<Cliente> = clienteDao.listarTodos()

    suspend fun salvarCliente(cliente: Cliente): Long =
        if (cliente.id == 0L) clienteDao.inserir(cliente)
        else {
            clienteDao.atualizar(cliente)
            cliente.id
        }

    suspend fun excluirCliente(cliente: Cliente) = clienteDao.excluir(cliente)

    suspend fun salvarFerramenta(f: Ferramenta) {
        if (f.id == 0L) ferramentaDao.inserir(f) else ferramentaDao.atualizar(f)
    }

    suspend fun excluirFerramenta(f: Ferramenta) = ferramentaDao.excluir(f)

    suspend fun salvarAjustes(a: Ajustes) = ajustesRepository.salvar(a)

    fun tarefasFeitas(inicio: LocalDate, fim: LocalDate): Flow<List<TarefaFeita>> =
        tarefaDao.observarPeriodo(inicio.toEpochDay(), fim.toEpochDay())

    suspend fun marcarTarefa(tarefa: TarefaFeita, feita: Boolean) {
        if (feita) tarefaDao.inserir(tarefa) else tarefaDao.excluir(tarefa)
    }

    /** Tudo o que existe no app, para o backup. */
    suspend fun copiaCompleta(): DadosBackup = DadosBackup(
        clientes = clienteDao.listarTodos(),
        ferramentas = ferramentaDao.listarTodas(),
        tarefas = tarefaDao.listarTodas(),
        ajustes = ajustesRepository.atual()
    )

    /** Substitui todos os dados pelos do backup. */
    suspend fun restaurar(dados: DadosBackup) {
        db.withTransaction {
            tarefaDao.excluirTodas()
            clienteDao.excluirTodos()
            ferramentaDao.excluirTodas()
            clienteDao.inserirTodos(dados.clientes)
            ferramentaDao.inserirTodas(dados.ferramentas)
            val idsClientes = dados.clientes.map { it.id }.toSet()
            tarefaDao.inserirTodas(dados.tarefas.filter { it.clienteId in idsClientes })
        }
        ajustesRepository.salvar(dados.ajustes)
    }
}

data class DadosBackup(
    val clientes: List<Cliente>,
    val ferramentas: List<Ferramenta>,
    val tarefas: List<TarefaFeita>,
    val ajustes: Ajustes
)
