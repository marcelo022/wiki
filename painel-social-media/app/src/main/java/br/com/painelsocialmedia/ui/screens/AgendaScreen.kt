package br.com.painelsocialmedia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.painelsocialmedia.data.TipoTarefa
import br.com.painelsocialmedia.ui.components.Bolinha
import br.com.painelsocialmedia.ui.theme.extras
import br.com.painelsocialmedia.util.Formato
import br.com.painelsocialmedia.viewmodel.AgendaUiState
import br.com.painelsocialmedia.viewmodel.AgendaViewModel
import br.com.painelsocialmedia.viewmodel.AppViewModelProvider
import br.com.painelsocialmedia.viewmodel.TarefaDoDia
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun corDaTarefa(t: TipoTarefa): Color = when (t) {
    TipoTarefa.POST -> MaterialTheme.colorScheme.primary
    TipoTarefa.VIDEO -> MaterialTheme.extras.video
    TipoTarefa.PRODUCAO -> MaterialTheme.extras.producao
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(vm: AgendaViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agenda") },
                actions = {
                    if (estado.mes != YearMonth.now() || estado.diaSelecionado != LocalDate.now()) {
                        TextButton(onClick = vm::irParaHoje) { Text("Hoje") }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.mudarMes(-1) }, modifier = Modifier.size(52.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mês anterior")
                    }
                    Text(
                        Formato.mesAno(estado.mes).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { vm.mudarMes(1) }, modifier = Modifier.size(52.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Próximo mês")
                    }
                }
            }
            item { Calendario(estado, vm::selecionarDia) }
            item { Legenda() }
            item {
                Text(
                    Formato.diaPorExtenso(estado.diaSelecionado),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
            when {
                !estado.temClientesAtivos -> item {
                    Mensagem("Cadastre clientes ativos para ver as tarefas de cada um aqui.")
                }
                estado.tarefasDoDia.isEmpty() -> item {
                    Mensagem("Nenhuma tarefa neste dia. Posts às terças e sextas, vídeos na 2ª e 4ª quarta e produção aos domingos.")
                }
                else -> items(estado.tarefasDoDia, key = { it.item.tipo.name }) { t ->
                    CartaoTarefa(t, aoMarcar = { cliente, feita -> vm.marcar(cliente, t.item, feita) })
                }
            }
        }
    }
}

@Composable
private fun Mensagem(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun Calendario(estado: AgendaUiState, aoSelecionar: (LocalDate) -> Unit) {
    val mes = estado.mes
    val hoje = LocalDate.now()
    // Semana começando no domingo, como nos calendários brasileiros.
    val deslocamento = mes.atDay(1).dayOfWeek.value % 7
    val totalCelulas = ((deslocamento + mes.lengthOfMonth() + 6) / 7) * 7

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            listOf("D", "S", "T", "Q", "Q", "S", "S").forEach {
                Text(
                    it,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        for (semana in 0 until totalCelulas / 7) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (d in 0 until 7) {
                    val numero = semana * 7 + d - deslocamento + 1
                    Box(Modifier.weight(1f)) {
                        if (numero in 1..mes.lengthOfMonth()) {
                            val dia = mes.atDay(numero)
                            CelulaDia(
                                dia = dia,
                                resumo = estado.dias[dia],
                                selecionado = dia == estado.diaSelecionado,
                                hoje = dia == hoje,
                                aoClicar = { aoSelecionar(dia) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CelulaDia(
    dia: LocalDate,
    resumo: br.com.painelsocialmedia.viewmodel.ResumoDia?,
    selecionado: Boolean,
    hoje: Boolean,
    aoClicar: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val fundo = when {
        selecionado -> cs.primary
        resumo?.completo == true -> cs.primaryContainer
        else -> cs.surfaceContainer
    }
    val corTexto = if (selecionado) cs.onPrimary else cs.onSurface
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(fundo)
            .then(if (hoje && !selecionado) Modifier.border(2.dp, cs.primary, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = aoClicar)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            dia.dayOfMonth.toString(),
            color = corTexto,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (hoje) FontWeight.ExtraBold else FontWeight.Normal
        )
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            if (resumo != null && resumo.completo) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Tudo feito",
                    tint = if (selecionado) cs.onPrimary else cs.primary,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                resumo?.itens?.forEach { item ->
                    Bolinha(if (selecionado) cs.onPrimary else corDaTarefa(item.tipo), 7)
                }
            }
        }
    }
}

@Composable
private fun Legenda() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TipoTarefa.entries.forEach { t ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Bolinha(corDaTarefa(t), 10)
                Spacer(Modifier.width(6.dp))
                Text(t.titulo, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun CartaoTarefa(t: TarefaDoDia, aoMarcar: (br.com.painelsocialmedia.data.Cliente, Boolean) -> Unit) {
    val cor = corDaTarefa(t.item.tipo)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Bolinha(cor, 12)
                Spacer(Modifier.width(8.dp))
                Text(
                    t.item.tipo.titulo.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = cor,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${t.feitas}/${t.clientes.size} feitos",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                when (t.item.tipo) {
                    TipoTarefa.PRODUCAO -> "Produção: fazer e agendar os posts da semana"
                    else -> t.item.tema
                },
                style = MaterialTheme.typography.titleMedium
            )
            t.item.horario?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            if (t.clientes.isEmpty()) {
                Text(
                    "Nenhum cliente ativo neste dia.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            t.clientes.forEach { (cliente, feita) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { aoMarcar(cliente, !feita) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = feita, onCheckedChange = { aoMarcar(cliente, it) })
                    Text(
                        cliente.nome,
                        style = MaterialTheme.typography.bodyLarge,
                        textDecoration = if (feita) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (feita) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
