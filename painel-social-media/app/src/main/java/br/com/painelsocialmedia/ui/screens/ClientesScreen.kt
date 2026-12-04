package br.com.painelsocialmedia.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.painelsocialmedia.data.Cliente
import br.com.painelsocialmedia.data.diasRestantesGratis
import br.com.painelsocialmedia.data.gratisVencido
import br.com.painelsocialmedia.ui.components.EtiquetaChip
import br.com.painelsocialmedia.ui.theme.extras
import br.com.painelsocialmedia.util.Formato
import br.com.painelsocialmedia.viewmodel.AppViewModelProvider
import br.com.painelsocialmedia.viewmodel.ClientesViewModel
import br.com.painelsocialmedia.viewmodel.FiltroClientes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientesScreen(
    abrirCliente: (Long) -> Unit,
    novoCliente: () -> Unit,
    vm: ClientesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Clientes") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = novoCliente,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Novo cliente") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FiltroClientes.entries.forEach { f ->
                    FilterChip(
                        selected = estado.filtro == f,
                        onClick = { vm.escolherFiltro(f) },
                        label = {
                            Text("${f.titulo} (${estado.contagem[f] ?: 0})", modifier = Modifier.padding(vertical = 10.dp))
                        }
                    )
                }
            }
            if (estado.clientes.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (estado.filtro == FiltroClientes.TODOS || estado.filtro == FiltroClientes.ATIVOS)
                            "Nenhum cliente aqui ainda.\nToque em \"Novo cliente\" para cadastrar."
                        else "Nenhum cliente nesse filtro.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(estado.clientes, key = { it.id }) { c ->
                        ItemCliente(c, estado.ajustes.valorDesconto) { abrirCliente(c.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemCliente(c: Cliente, valorDesconto: Double, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        c.nome,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sub = listOf(c.tipo, c.planoEnum.titulo).filter { it.isNotBlank() }.joinToString(" · ")
                    Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        if (c.mesGratis) "Grátis" else Formato.reais(c.valor),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    EtiquetaChip(c.etiqueta)
                }
            }
            if (gratisVencido(c)) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, null, tint = MaterialTheme.extras.aviso, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Hora de mostrar os resultados e oferecer o plano por ${Formato.reais(valorDesconto)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.extras.aviso
                    )
                }
            } else if (c.ativo && c.mesGratis) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Faltam ${diasRestantesGratis(c)} dia(s) do mês grátis",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.extras.gratis
                )
            }
        }
    }
}
