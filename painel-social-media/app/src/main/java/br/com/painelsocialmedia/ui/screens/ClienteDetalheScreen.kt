package br.com.painelsocialmedia.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.painelsocialmedia.data.Cliente
import br.com.painelsocialmedia.data.Plano
import br.com.painelsocialmedia.data.descontoVencido
import br.com.painelsocialmedia.data.diasRestantesGratis
import br.com.painelsocialmedia.data.gratisVencido
import br.com.painelsocialmedia.data.horasDoCliente
import br.com.painelsocialmedia.ui.components.CartaoAviso
import br.com.painelsocialmedia.ui.components.DialogoConfirmar
import br.com.painelsocialmedia.ui.components.EtiquetaChip
import br.com.painelsocialmedia.ui.components.Secao
import br.com.painelsocialmedia.ui.theme.extras
import br.com.painelsocialmedia.util.Formato
import br.com.painelsocialmedia.util.WhatsApp
import br.com.painelsocialmedia.viewmodel.AppViewModelProvider
import br.com.painelsocialmedia.viewmodel.ClienteDetalheViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteDetalheScreen(
    voltar: () -> Unit,
    editar: (Long) -> Unit,
    vm: ClienteDetalheViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val cliente by vm.cliente.collectAsStateWithLifecycle()
    val ajustes by vm.ajustes.collectAsStateWithLifecycle()
    var confirmarExclusao by remember { mutableStateOf(false) }
    var excluindo by remember { mutableStateOf(false) }
    var carregou by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(cliente) { if (cliente != null) carregou = true }
    // Se o cliente sumiu (excluído), volta para a lista.
    LaunchedEffect(cliente, carregou) { if (carregou && cliente == null && !excluindo) voltar() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cliente?.nome ?: "Cliente", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = voltar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
                },
                actions = {
                    if (cliente != null) {
                        IconButton(onClick = { editar(vm.clienteId) }) { Icon(Icons.Filled.Edit, contentDescription = "Editar") }
                    }
                }
            )
        }
    ) { padding ->
        val c = cliente
        if (c == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(c.nome, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (c.tipo.isNotBlank()) {
                        Text(c.tipo, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                EtiquetaChip(c.etiqueta)
            }

            if (gratisVencido(c)) {
                CartaoAviso(
                    "Hora de mostrar os resultados e oferecer o plano por ${Formato.reais(ajustes.valorDesconto)}",
                    acao = {
                        Button(
                            onClick = { vm.converterParaDesconto() },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) { Text("Cliente aceitou: passar para ${Formato.reais(ajustes.valorDesconto)}") }
                    }
                )
            } else if (c.ativo && c.mesGratis) {
                CartaoAviso("Mês grátis: faltam ${diasRestantesGratis(c)} dia(s). Vá anotando os resultados para mostrar no fim.")
            }
            if (descontoVencido(c)) {
                CartaoAviso(
                    "O 1º mês com desconto terminou. O valor volta para ${Formato.reais(ajustes.precoDo(c.planoEnum))}.",
                    acao = {
                        Button(
                            onClick = { vm.encerrarDesconto() },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) { Text("Atualizar para ${Formato.reais(ajustes.precoDo(c.planoEnum))}") }
                    }
                )
            }

            Button(
                onClick = { abrirWhatsApp(context, c) },
                enabled = c.whatsapp.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366), contentColor = Color.White)
            ) {
                Icon(Icons.Filled.Phone, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (c.whatsapp.isBlank()) "Sem WhatsApp cadastrado" else "Abrir WhatsApp")
            }

            Secao("Plano e valores") {
                Linha("Plano", if (c.mesGratis) "Mês grátis (igual ao Posts)" else c.planoEnum.titulo)
                Linha("Eu recebo", if (c.mesGratis) "Grátis" else Formato.reais(c.valor) + " / mês")
                if (c.planoEnum == Plano.POSTS_ANUNCIOS && !c.mesGratis) {
                    Linha("Verba de anúncios (Pix à Meta)", Formato.reais(ajustes.verbaAnuncios) + " / mês")
                    Linha("Total que o cliente paga", Formato.reais(c.valor + ajustes.verbaAnuncios) + " / mês")
                }
                Linha("Horas estimadas", Formato.horas(horasDoCliente(c, ajustes)) + " h / mês")
                Linha("Status", c.statusEnum.titulo)
                Linha("Início", Formato.data(c.dataInicio))
                if (c.primeiroMesDesconto) {
                    Linha("1º mês com desconto", "Sim" + (c.dataDesconto?.let { " (desde ${Formato.data(it)})" } ?: ""))
                }
                if (c.whatsapp.isNotBlank()) Linha("WhatsApp", c.whatsapp)
            }

            Secao("Seguidores") {
                Linha("No início", c.seguidoresInicio?.let { Formato.inteiro(it) } ?: "—")
                Linha("No fim do mês", c.seguidoresFim?.let { Formato.inteiro(it) } ?: "—")
                if (c.seguidoresInicio != null && c.seguidoresFim != null) {
                    val dif = c.seguidoresFim - c.seguidoresInicio
                    val pct = if (c.seguidoresInicio > 0) " (" + Formato.percentual(dif.toDouble() / c.seguidoresInicio) + ")" else ""
                    Linha(
                        "Crescimento",
                        (if (dif > 0) "+" else "") + Formato.inteiro(dif) + pct,
                        if (dif >= 0) MaterialTheme.extras.positivo else MaterialTheme.extras.negativo
                    )
                }
            }

            if (c.observacoes.isNotBlank()) {
                Secao("Observações") {
                    Text(c.observacoes, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Button(
                onClick = { editar(c.id) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Editar cliente")
            }
            OutlinedButton(
                onClick = { confirmarExclusao = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Excluir cliente")
            }
            Spacer(Modifier.height(16.dp))
        }

        if (confirmarExclusao) {
            DialogoConfirmar(
                titulo = "Excluir ${c.nome}?",
                texto = "O cliente e as tarefas marcadas na agenda serão apagados. Isso não pode ser desfeito.",
                confirmar = "Excluir",
                perigoso = true,
                aoConfirmar = {
                    confirmarExclusao = false
                    excluindo = true
                    vm.excluir { voltar() }
                },
                aoCancelar = { confirmarExclusao = false }
            )
        }
    }
}

@Composable
private fun Linha(rotulo: String, valor: String, cor: Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(rotulo, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Text(valor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = cor)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    }
}

private fun abrirWhatsApp(context: android.content.Context, c: Cliente) {
    val link = WhatsApp.link(c.whatsapp)
    if (link == null) {
        Toast.makeText(context, "Número de WhatsApp incompleto. Use DDD + número.", Toast.LENGTH_LONG).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Não encontrei o WhatsApp nem um navegador no celular.", Toast.LENGTH_LONG).show()
    }
}
