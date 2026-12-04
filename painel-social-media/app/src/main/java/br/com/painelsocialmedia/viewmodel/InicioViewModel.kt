package br.com.painelsocialmedia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.painelsocialmedia.data.Ajustes
import br.com.painelsocialmedia.data.Cliente
import br.com.painelsocialmedia.data.PainelRepository
import br.com.painelsocialmedia.data.ResumoFinanceiro
import br.com.painelsocialmedia.data.calcularResumo
import br.com.painelsocialmedia.data.descontoVencido
import br.com.painelsocialmedia.data.gratisVencido
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class InicioUiState(
    val carregando: Boolean = true,
    val resumo: ResumoFinanceiro? = null,
    val ajustes: Ajustes = Ajustes(),
    val gratisVencidos: List<Cliente> = emptyList(),
    val descontosVencidos: List<Cliente> = emptyList()
)

class InicioViewModel(repo: PainelRepository) : ViewModel() {
    val estado: StateFlow<InicioUiState> =
        combine(repo.clientes, repo.ferramentas, repo.ajustes) { clientes, ferramentas, ajustes ->
            InicioUiState(
                carregando = false,
                resumo = calcularResumo(clientes, ferramentas, ajustes),
                ajustes = ajustes,
                gratisVencidos = clientes.filter { gratisVencido(it) },
                descontosVencidos = clientes.filter { descontoVencido(it) }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InicioUiState())
}
