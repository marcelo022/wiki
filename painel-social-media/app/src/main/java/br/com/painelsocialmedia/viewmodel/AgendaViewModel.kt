package br.com.painelsocialmedia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.painelsocialmedia.data.Cliente
import br.com.painelsocialmedia.data.ItemAgenda
import br.com.painelsocialmedia.data.PainelRepository
import br.com.painelsocialmedia.data.PlanoDeConteudo
import br.com.painelsocialmedia.data.TarefaFeita
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/** Uma tarefa do dia e, para cada cliente, se já foi feita. */
data class TarefaDoDia(
    val item: ItemAgenda,
    val clientes: List<Pair<Cliente, Boolean>>
) {
    val feitas: Int get() = clientes.count { it.second }
}

/** Resumo de um dia para desenhar o calendário. */
data class ResumoDia(
    val dia: LocalDate,
    val itens: List<ItemAgenda>,
    val total: Int,
    val feitas: Int
) {
    val completo: Boolean get() = total > 0 && feitas == total
}

data class AgendaUiState(
    val mes: YearMonth = YearMonth.now(),
    val diaSelecionado: LocalDate = LocalDate.now(),
    val dias: Map<LocalDate, ResumoDia> = emptyMap(),
    val tarefasDoDia: List<TarefaDoDia> = emptyList(),
    val temClientesAtivos: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class AgendaViewModel(private val repo: PainelRepository) : ViewModel() {
    private val mes = MutableStateFlow(YearMonth.now())
    private val diaSelecionado = MutableStateFlow(LocalDate.now())

    private val feitasDoMes = mes.flatMapLatest { m -> repo.tarefasFeitas(m.atDay(1), m.atEndOfMonth()) }

    val estado: StateFlow<AgendaUiState> =
        combine(mes, diaSelecionado, repo.clientes, feitasDoMes) { m, sel, clientes, feitas ->
            val feitasSet = feitas.toHashSet()
            val ativos = clientes.filter { it.ativo }

            fun tarefasDe(dia: LocalDate): List<TarefaDoDia> =
                PlanoDeConteudo.itensDoDia(dia).map { item ->
                    TarefaDoDia(
                        item = item,
                        clientes = ativos.filter { PlanoDeConteudo.clienteNoDia(it, dia) }.map { c ->
                            c to (TarefaFeita(c.id, dia.toEpochDay(), item.tipo.name) in feitasSet)
                        }
                    )
                }

            val dias = (1..m.lengthOfMonth()).associate { d ->
                val dia = m.atDay(d)
                val tarefas = tarefasDe(dia)
                dia to ResumoDia(
                    dia = dia,
                    itens = tarefas.map { it.item },
                    total = tarefas.sumOf { it.clientes.size },
                    feitas = tarefas.sumOf { it.feitas }
                )
            }
            AgendaUiState(
                mes = m,
                diaSelecionado = sel,
                dias = dias,
                tarefasDoDia = if (YearMonth.from(sel) == m) tarefasDe(sel) else emptyList(),
                temClientesAtivos = ativos.isNotEmpty()
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AgendaUiState())

    fun selecionarDia(dia: LocalDate) {
        diaSelecionado.value = dia
    }

    fun mudarMes(delta: Long) {
        val novo = mes.value.plusMonths(delta)
        mes.value = novo
        val hoje = LocalDate.now()
        diaSelecionado.value = if (YearMonth.from(hoje) == novo) hoje else novo.atDay(1)
    }

    fun irParaHoje() {
        mes.value = YearMonth.now()
        diaSelecionado.value = LocalDate.now()
    }

    fun marcar(cliente: Cliente, item: ItemAgenda, feita: Boolean) {
        viewModelScope.launch {
            repo.marcarTarefa(TarefaFeita(cliente.id, item.dia.toEpochDay(), item.tipo.name), feita)
        }
    }
}
