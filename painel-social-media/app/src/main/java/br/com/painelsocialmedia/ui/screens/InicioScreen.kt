package br.com.painelsocialmedia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.painelsocialmedia.R
import br.com.painelsocialmedia.data.ResumoFinanceiro
import br.com.painelsocialmedia.ui.components.Bolinha
import br.com.painelsocialmedia.ui.components.CartaoAviso
import br.com.painelsocialmedia.ui.components.Secao
import br.com.painelsocialmedia.ui.theme.TextoValorGrande
import br.com.painelsocialmedia.ui.theme.extras
import br.com.painelsocialmedia.util.Formato
import br.com.painelsocialmedia.viewmodel.AppViewModelProvider
import br.com.painelsocialmedia.viewmodel.InicioViewModel
import java.time.YearMonth

@Composable
fun InicioScreen(
    abrirCliente: (Long) -> Unit,
    vm: InicioViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val resumo = estado.resumo

    if (estado.carregando || resumo == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Cabecalho() }
        item { CartaoLucro(resumo) }

        if (resumo.qtdGratis > estado.ajustes.limiteGratis) {
            item {
                CartaoAviso(
                    "Você tem ${resumo.qtdGratis} clientes no mês grátis. O limite é ${estado.ajustes.limiteGratis} ao mesmo tempo."
                )
            }
        }
        estado.gratisVencidos.forEach { c ->
            item(key = "gratis-${c.id}") {
                CartaoAviso(
                    "${c.nome}: o mês grátis completou 30 dias. Hora de mostrar os resultados e oferecer o plano por ${Formato.reais(estado.ajustes.valorDesconto)}.",
                    onClick = { abrirCliente(c.id) }
                )
            }
        }
        estado.descontosVencidos.forEach { c ->
            item(key = "desc-${c.id}") {
                CartaoAviso(
                    "${c.nome}: o 1º mês com desconto terminou. O valor volta para ${Formato.reais(estado.ajustes.precoDo(c.planoEnum))}.",
                    onClick = { abrirCliente(c.id) }
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Indicador("Faturamento", Formato.reais(resumo.faturamento), MaterialTheme.extras.positivo, Modifier.weight(1f))
                Indicador("Ferramentas", Formato.reais(resumo.custoFerramentas), MaterialTheme.extras.negativo, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Indicador("Clientes pagantes", resumo.qtdPagantes.toString(), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                Indicador("Clientes grátis", resumo.qtdGratis.toString(), MaterialTheme.extras.gratis, Modifier.weight(1f))
            }
        }
        item { CartaoGanhoPorHora(resumo) }
        item { GraficoFaturamento(resumo) }
        if (resumo.qtdComAnuncios > 0) {
            item {
                Text(
                    "Verba de anúncios dos clientes: ${Formato.reais(resumo.verbaAnunciosClientes)} por mês " +
                        "(${resumo.qtdComAnuncios} cliente(s)). Esse valor é pago direto à Meta via Pix e não entra no seu faturamento.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun Cabecalho() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.logo_app),
            contentDescription = "Logo Painel Social Media",
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Painel Social Media", style = MaterialTheme.typography.titleLarge)
            Text(
                Formato.mesAno(YearMonth.now()).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CartaoLucro(r: ResumoFinanceiro) {
    val negativo = r.lucro < 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (negativo) MaterialTheme.extras.negativo else MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        )
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(if (negativo) "Prejuízo do mês" else "Lucro do mês", style = MaterialTheme.typography.titleMedium)
            Text(Formato.reais(r.lucro), style = TextoValorGrande, maxLines = 1, overflow = TextOverflow.Visible)
            Text(
                "Faturamento ${Formato.reais(r.faturamento)} − ferramentas ${Formato.reais(r.custoFerramentas)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun Indicador(titulo: String, valor: String, cor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(valor, style = MaterialTheme.typography.titleLarge, color = cor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CartaoGanhoPorHora(r: ResumoFinanceiro) {
    Secao("Ganho por hora") {
        if (r.ganhoPorHora == null) {
            Text(
                "Cadastre clientes ativos para calcular quanto você ganha por hora.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    Formato.reais(r.ganhoPorHora),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (r.ganhoPorHora < 0) MaterialTheme.extras.negativo else MaterialTheme.colorScheme.primary
                )
                Text(" por hora", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 4.dp))
            }
            Text(
                "Lucro dividido por ${Formato.horas(r.horasMes)} horas estimadas de trabalho no mês (clientes ativos, incluindo os grátis).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GraficoFaturamento(r: ResumoFinanceiro) {
    val cores = MaterialTheme.extras.fatias
    val vermelho = MaterialTheme.extras.negativo
    Secao("De onde vem o faturamento") {
        if (r.fatias.isEmpty()) {
            Text(
                "Quando houver clientes pagantes, cada um aparece aqui com sua parte do faturamento.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (r.custoFerramentas > 0) {
                LegendaLinha(vermelho, "Ferramentas", Formato.reais(r.custoFerramentas), null)
            }
            return@Secao
        }
        // Escala: o maior entre faturamento e custo, para as duas barras serem comparáveis.
        val escala = maxOf(r.faturamento, r.custoFerramentas).takeIf { it > 0 } ?: 1.0

        Text("Clientes", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Barra {
            r.fatias.forEachIndexed { i, f ->
                if (f.valor > 0) {
                    Box(
                        Modifier
                            .weight((f.valor / escala).toFloat())
                            .fillMaxHeight()
                            .background(cores[i % cores.size])
                    )
                }
            }
            val resto = (1.0 - r.faturamento / escala).toFloat()
            if (resto > 0.001f) Spacer(Modifier.weight(resto))
        }
        Text("Ferramentas", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Barra {
            val parte = (r.custoFerramentas / escala).toFloat()
            if (parte > 0.001f) Box(Modifier.weight(parte).fillMaxHeight().background(vermelho))
            if (1f - parte > 0.001f) Spacer(Modifier.weight(1f - parte))
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            r.fatias.forEachIndexed { i, f ->
                LegendaLinha(cores[i % cores.size], f.cliente.nome, Formato.reais(f.valor), Formato.percentual(f.percentual))
            }
            LegendaLinha(
                vermelho,
                "Ferramentas",
                Formato.reais(r.custoFerramentas),
                if (r.faturamento > 0) Formato.percentual(r.custoFerramentas / r.faturamento) else null
            )
        }
        Text(
            "Percentuais em relação ao faturamento do mês.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Barra(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        content = content
    )
}

@Composable
private fun LegendaLinha(cor: Color, nome: String, valor: String, percentual: String?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Bolinha(cor, 12)
        Spacer(Modifier.width(8.dp))
        Text(nome, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        if (percentual != null) {
            Text(
                "  $percentual",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
