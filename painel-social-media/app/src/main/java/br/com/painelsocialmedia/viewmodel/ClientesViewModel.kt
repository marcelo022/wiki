package br.com.painelsocialmedia.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.painelsocialmedia.data.Ajustes
import br.com.painelsocialmedia.data.Cliente
import br.com.painelsocialmedia.data.Etiqueta
import br.com.painelsocialmedia.data.PainelRepository
import br.com.painelsocialmedia.data.Plano
import br.com.painelsocialmedia.data.StatusCliente
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class FiltroClientes(val titulo: String) {
    ATIVOS("Ativos"),
    GRATIS("Grátis"),
    PAUSADOS("Pausados"),
    ENCERRADOS("Encerrados"),
    TODOS("Todos");

    fun aceita(c: Cliente): Boolean = when (this) {
        ATIVOS -> c.etiqueta == Etiqueta.ATIVO || c.etiqueta == Etiqueta.DESCONTO
        GRATIS -> c.etiqueta == Etiqueta.GRATIS
        PAUSADOS -> c.etiqueta == Etiqueta.PAUSADO
        ENCERRADOS -> c.etiqueta == Etiqueta.ENCERRADO
        TODOS -> true
    }
}

data class ClientesUiState(
    val filtro: FiltroClientes = FiltroClientes.ATIVOS,
    val clientes: List<Cliente> = emptyList(),
    val contagem: Map<FiltroClientes, Int> = emptyMap(),
    val ajustes: Ajustes = Ajustes()
)

class ClientesViewModel(repo: PainelRepository) : ViewModel() {
    private val filtro = MutableStateFlow(FiltroClientes.ATIVOS)

    val estado: StateFlow<ClientesUiState> = combine(repo.clientes, filtro, repo.ajustes) { todos, f, ajustes ->
        ClientesUiState(
            filtro = f,
            ajustes = ajustes,
            clientes = todos.filter { f.aceita(it) },
            contagem = FiltroClientes.entries.associateWith { fi -> todos.count { fi.aceita(it) } }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ClientesUiState())

    fun escolherFiltro(f: FiltroClientes) {
        filtro.value = f
    }
}

class ClienteDetalheViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: PainelRepository
) : ViewModel() {
    val clienteId: Long = savedStateHandle.get<Long>("id") ?: 0L

    val cliente: StateFlow<Cliente?> = repo.cliente(clienteId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val ajustes: StateFlow<Ajustes> = repo.ajustes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Ajustes())

    fun excluir(aoTerminar: () -> Unit) {
        val c = cliente.value ?: return
        viewModelScope.launch {
            repo.excluirCliente(c)
            aoTerminar()
        }
    }

    /** Cliente do mês grátis aceitou o plano: passa para o 1º mês com desconto. */
    fun converterParaDesconto() {
        val c = cliente.value ?: return
        viewModelScope.launch {
            val a = repo.ajustesRepository.atual()
            repo.salvarCliente(
                c.copy(
                    mesGratis = false,
                    primeiroMesDesconto = true,
                    dataDesconto = LocalDate.now().toEpochDay(),
                    plano = Plano.POSTS.name,
                    valor = a.valorDesconto,
                    status = StatusCliente.ATIVO.name
                )
            )
        }
    }

    /** Terminou o 1º mês com desconto: volta ao preço normal do plano. */
    fun encerrarDesconto() {
        val c = cliente.value ?: return
        viewModelScope.launch {
            val a = repo.ajustesRepository.atual()
            repo.salvarCliente(
                c.copy(primeiroMesDesconto = false, dataDesconto = null, valor = a.precoDo(c.planoEnum))
            )
        }
    }
}

/** Estado do formulário de cadastro/edição. Os números ficam como texto enquanto a pessoa digita. */
data class ClienteForm(
    val id: Long = 0,
    val nome: String = "",
    val tipo: String = "",
    val whatsapp: String = "",
    val plano: Plano = Plano.POSTS,
    val valor: String = "",
    val status: StatusCliente = StatusCliente.ATIVO,
    val dataInicio: LocalDate = LocalDate.now(),
    val mesGratis: Boolean = false,
    val primeiroMesDesconto: Boolean = false,
    val dataDesconto: Long? = null,
    val seguidoresInicio: String = "",
    val seguidoresFim: String = "",
    val observacoes: String = ""
)

data class ClienteFormUiState(
    val carregado: Boolean = false,
    val form: ClienteForm = ClienteForm(),
    val ajustes: Ajustes = Ajustes(),
    val erroNome: Boolean = false,
    val erroValor: Boolean = false,
    /** Pede confirmação ao passar do limite de clientes grátis. */
    val confirmarLimiteGratis: Boolean = false,
    val salvo: Boolean = false
)

class ClienteFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: PainelRepository
) : ViewModel() {
    private val idEditando: Long = savedStateHandle.get<Long>("id") ?: 0L
    val editando: Boolean = idEditando != 0L

    private val _estado = MutableStateFlow(ClienteFormUiState())
    val estado: StateFlow<ClienteFormUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val ajustes = repo.ajustesRepository.atual()
            val existente = if (editando) repo.buscarCliente(idEditando) else null
            val form = existente?.let {
                ClienteForm(
                    id = it.id,
                    nome = it.nome,
                    tipo = it.tipo,
                    whatsapp = it.whatsapp,
                    plano = it.planoEnum,
                    valor = br.com.painelsocialmedia.util.Formato.campo(it.valor),
                    status = it.statusEnum,
                    dataInicio = LocalDate.ofEpochDay(it.dataInicio),
                    mesGratis = it.mesGratis,
                    primeiroMesDesconto = it.primeiroMesDesconto,
                    dataDesconto = it.dataDesconto,
                    seguidoresInicio = it.seguidoresInicio?.toString() ?: "",
                    seguidoresFim = it.seguidoresFim?.toString() ?: "",
                    observacoes = it.observacoes
                )
            } ?: ClienteForm(valor = br.com.painelsocialmedia.util.Formato.campo(ajustes.precoPosts))
            _estado.value = ClienteFormUiState(carregado = true, form = form, ajustes = ajustes)
        }
    }

    private fun alterar(bloco: (ClienteForm) -> ClienteForm) {
        _estado.update { it.copy(form = bloco(it.form), erroNome = false, erroValor = false) }
    }

    private fun valorTexto(v: Double) = br.com.painelsocialmedia.util.Formato.campo(v)

    fun nome(v: String) = alterar { it.copy(nome = v) }
    fun tipo(v: String) = alterar { it.copy(tipo = v) }
    fun whatsapp(v: String) = alterar { it.copy(whatsapp = v.filter { c -> c.isDigit() || c in "()+- " }) }
    fun valor(v: String) = alterar { it.copy(valor = v.filter { c -> c.isDigit() || c == ',' || c == '.' }) }
    fun status(v: StatusCliente) = alterar { it.copy(status = v) }
    fun dataInicio(v: LocalDate) = alterar { it.copy(dataInicio = v) }
    fun seguidoresInicio(v: String) = alterar { it.copy(seguidoresInicio = v.filter { c -> c.isDigit() }) }
    fun seguidoresFim(v: String) = alterar { it.copy(seguidoresFim = v.filter { c -> c.isDigit() }) }
    fun observacoes(v: String) = alterar { it.copy(observacoes = v) }

    /** Trocar o plano preenche o valor sozinho (a pessoa ainda pode mudar depois). */
    fun plano(p: Plano) {
        val a = _estado.value.ajustes
        alterar {
            val novoValor = when {
                it.mesGratis -> valorTexto(0.0)
                it.primeiroMesDesconto -> valorTexto(a.valorDesconto)
                else -> valorTexto(a.precoDo(p))
            }
            it.copy(plano = p, valor = novoValor)
        }
    }

    fun mesGratis(ligado: Boolean) {
        val a = _estado.value.ajustes
        alterar {
            if (ligado) it.copy(
                mesGratis = true,
                primeiroMesDesconto = false,
                dataDesconto = null,
                plano = Plano.POSTS,
                valor = valorTexto(0.0)
            ) else it.copy(mesGratis = false, valor = valorTexto(a.precoDo(it.plano)))
        }
    }

    fun primeiroMesDesconto(ligado: Boolean) {
        val a = _estado.value.ajustes
        alterar {
            if (ligado) it.copy(
                primeiroMesDesconto = true,
                mesGratis = false,
                dataDesconto = it.dataDesconto ?: LocalDate.now().toEpochDay(),
                valor = valorTexto(a.valorDesconto)
            ) else it.copy(primeiroMesDesconto = false, dataDesconto = null, valor = valorTexto(a.precoDo(it.plano)))
        }
    }

    fun cancelarLimite() = _estado.update { it.copy(confirmarLimiteGratis = false) }

    fun salvar(ignorarLimite: Boolean = false) {
        val s = _estado.value
        val f = s.form
        val valor = if (f.mesGratis && f.valor.isBlank()) 0.0 else br.com.painelsocialmedia.util.Formato.lerValor(f.valor)
        if (f.nome.isBlank() || valor == null || valor < 0) {
            _estado.update { it.copy(erroNome = f.nome.isBlank(), erroValor = valor == null || valor < 0) }
            return
        }
        viewModelScope.launch {
            if (!ignorarLimite && f.mesGratis && f.status == StatusCliente.ATIVO) {
                val outrosGratis = repo.listarClientes().count { it.ativo && it.mesGratis && it.id != f.id }
                if (outrosGratis >= s.ajustes.limiteGratis) {
                    _estado.update { it.copy(confirmarLimiteGratis = true) }
                    return@launch
                }
            }
            repo.salvarCliente(
                Cliente(
                    id = f.id,
                    nome = f.nome.trim(),
                    tipo = f.tipo.trim(),
                    whatsapp = f.whatsapp.trim(),
                    plano = f.plano.name,
                    valor = valor,
                    status = f.status.name,
                    dataInicio = f.dataInicio.toEpochDay(),
                    mesGratis = f.mesGratis,
                    primeiroMesDesconto = f.primeiroMesDesconto,
                    dataDesconto = if (f.primeiroMesDesconto) f.dataDesconto ?: LocalDate.now().toEpochDay() else null,
                    seguidoresInicio = f.seguidoresInicio.toIntOrNull(),
                    seguidoresFim = f.seguidoresFim.toIntOrNull(),
                    observacoes = f.observacoes.trim()
                )
            )
            _estado.update { it.copy(confirmarLimiteGratis = false, salvo = true) }
        }
    }
}
