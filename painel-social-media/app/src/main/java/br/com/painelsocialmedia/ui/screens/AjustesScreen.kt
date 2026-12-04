package br.com.painelsocialmedia.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.painelsocialmedia.data.Ajustes
import br.com.painelsocialmedia.data.Ferramenta
import br.com.painelsocialmedia.ui.components.CampoTexto
import br.com.painelsocialmedia.ui.components.DialogoConfirmar
import br.com.painelsocialmedia.ui.components.Secao
import br.com.painelsocialmedia.ui.theme.extras
import br.com.painelsocialmedia.util.Formato
import br.com.painelsocialmedia.viewmodel.AjustesViewModel
import br.com.painelsocialmedia.viewmodel.AppViewModelProvider
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(vm: AjustesViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val ajustes by vm.ajustes.collectAsStateWithLifecycle()
    val ferramentas by vm.ferramentas.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    var ferramentaEditando by remember { mutableStateOf<Ferramenta?>(null) }
    var ferramentaExcluir by remember { mutableStateOf<Ferramenta?>(null) }
    var uriImportar by remember { mutableStateOf<android.net.Uri?>(null) }

    LaunchedEffect(Unit) { vm.mensagens.collect { snackbar.showSnackbar(it) } }

    val exportarBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(vm::exportarBackup)
    }
    val importarBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uriImportar = uri
    }
    val exportarCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let(vm::exportarCsv)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Ajustes") }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ajustes?.let { a -> SecaoPlanos(a, vm::salvarAjustes) }

            Secao("Ferramentas (custo mensal)") {
                ferramentas.forEach { f ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable { ferramentaEditando = f },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(f.nome, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(Formato.reais(f.custo), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { ferramentaExcluir = f }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remover ${f.nome}", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Total", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(
                        Formato.reais(ferramentas.sumOf { it.custo }),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.extras.negativo
                    )
                    Spacer(Modifier.width(48.dp))
                }
                Text(
                    "Toque em uma ferramenta para editar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { ferramentaEditando = Ferramenta(nome = "", custo = 0.0) },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Adicionar ferramenta")
                }
            }

            Secao("Backup e exportação") {
                Text(
                    "Os dados ficam só neste celular. Faça um backup de vez em quando e guarde no Google Drive ou mande para você mesmo no WhatsApp.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { exportarBackup.launch("painel-backup-${LocalDate.now()}.json") },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { Text("Exportar backup (JSON)") }
                OutlinedButton(
                    onClick = { importarBackup.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { Text("Importar backup") }
                OutlinedButton(
                    onClick = { exportarCsv.launch("clientes-${LocalDate.now()}.csv") },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Exportar clientes (CSV)")
                }
            }

            Secao("Notificações") {
                Text(
                    "Domingo às 18h: aviso para produzir os posts da semana.\nDias de post e vídeo às 10h: lembrete do que publicar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = vm::testarNotificacao,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Filled.Notifications, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Testar notificação")
                }
            }

            Text(
                "Painel Social Media · versão 1.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    ferramentaEditando?.let { f ->
        DialogoFerramenta(
            ferramenta = f,
            aoSalvar = {
                vm.salvarFerramenta(it)
                ferramentaEditando = null
            },
            aoCancelar = { ferramentaEditando = null }
        )
    }
    ferramentaExcluir?.let { f ->
        DialogoConfirmar(
            titulo = "Remover ${f.nome}?",
            texto = "O custo dessa ferramenta deixa de ser descontado do lucro.",
            confirmar = "Remover",
            perigoso = true,
            aoConfirmar = {
                vm.excluirFerramenta(f)
                ferramentaExcluir = null
            },
            aoCancelar = { ferramentaExcluir = null }
        )
    }
    uriImportar?.let { uri ->
        DialogoConfirmar(
            titulo = "Importar backup?",
            texto = "Todos os dados atuais (clientes, ferramentas, agenda e valores) serão substituídos pelos do backup.",
            confirmar = "Importar",
            perigoso = true,
            aoConfirmar = {
                vm.importarBackup(uri)
                uriImportar = null
            },
            aoCancelar = { uriImportar = null }
        )
    }
}

@Composable
private fun SecaoPlanos(a: Ajustes, aoSalvar: (Ajustes) -> Unit) {
    // Os campos guardam o texto digitado; só viram número ao salvar.
    var precoPosts by rememberSaveable(a) { mutableStateOf(Formato.campo(a.precoPosts)) }
    var horasPosts by rememberSaveable(a) { mutableStateOf(Formato.horas(a.horasPosts)) }
    var precoAnuncios by rememberSaveable(a) { mutableStateOf(Formato.campo(a.precoAnuncios)) }
    var verba by rememberSaveable(a) { mutableStateOf(Formato.campo(a.verbaAnuncios)) }
    var horasAnuncios by rememberSaveable(a) { mutableStateOf(Formato.horas(a.horasAnuncios)) }
    var desconto by rememberSaveable(a) { mutableStateOf(Formato.campo(a.valorDesconto)) }
    var limite by rememberSaveable(a) { mutableStateOf(a.limiteGratis.toString()) }
    var erro by remember { mutableStateOf(false) }

    fun soNumero(s: String) = s.filter { it.isDigit() || it == ',' || it == '.' }

    Secao("Planos") {
        Text("Posts", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(precoPosts, { precoPosts = soNumero(it) }, "Eu recebo", Modifier.weight(1.3f), KeyboardType.Decimal, prefixo = "R$ ")
            CampoTexto(horasPosts, { horasPosts = soNumero(it) }, "Horas/mês", Modifier.weight(1f), KeyboardType.Decimal, sufixo = "h")
        }
        Text("Posts + Anúncios", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(precoAnuncios, { precoAnuncios = soNumero(it) }, "Eu recebo", Modifier.weight(1.3f), KeyboardType.Decimal, prefixo = "R$ ")
            CampoTexto(horasAnuncios, { horasAnuncios = soNumero(it) }, "Horas/mês", Modifier.weight(1f), KeyboardType.Decimal, sufixo = "h")
        }
        CampoTexto(
            verba, { verba = soNumero(it) }, "Verba de anúncios (cliente paga à Meta)",
            teclado = KeyboardType.Decimal, prefixo = "R$ ",
            ajuda = "Não entra no seu faturamento. Total para o cliente: " +
                Formato.reais((Formato.lerValor(precoAnuncios) ?: 0.0) + (Formato.lerValor(verba) ?: 0.0))
        )
        Text("Mês grátis e desconto", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(desconto, { desconto = soNumero(it) }, "1º mês pago", Modifier.weight(1.3f), KeyboardType.Decimal, prefixo = "R$ ")
            CampoTexto(limite, { limite = it.filter { c -> c.isDigit() } }, "Máx. grátis", Modifier.weight(1f), KeyboardType.Number)
        }
        if (erro) {
            Text("Confira os valores: use só números, como 249,00.", color = MaterialTheme.colorScheme.error)
        }
        Text(
            "Mudar os preços vale para os próximos cadastros. Os clientes já cadastrados mantêm o valor deles (dá para mudar no cadastro de cada um).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = {
                val novo = runCatching {
                    Ajustes(
                        precoPosts = Formato.lerValor(precoPosts)!!,
                        precoAnuncios = Formato.lerValor(precoAnuncios)!!,
                        verbaAnuncios = Formato.lerValor(verba)!!,
                        valorDesconto = Formato.lerValor(desconto)!!,
                        horasPosts = Formato.lerValor(horasPosts)!!,
                        horasAnuncios = Formato.lerValor(horasAnuncios)!!,
                        limiteGratis = limite.toInt()
                    )
                }.getOrNull()
                erro = novo == null
                if (novo != null) aoSalvar(novo)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Salvar valores") }
    }
}

@Composable
private fun DialogoFerramenta(ferramenta: Ferramenta, aoSalvar: (Ferramenta) -> Unit, aoCancelar: () -> Unit) {
    var nome by remember { mutableStateOf(ferramenta.nome) }
    var custo by remember { mutableStateOf(if (ferramenta.id == 0L) "" else Formato.campo(ferramenta.custo)) }
    var erro by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(if (ferramenta.id == 0L) "Nova ferramenta" else "Editar ferramenta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(nome, { nome = it; erro = false }, "Nome")
                CampoTexto(
                    custo, { custo = it.filter { c -> c.isDigit() || c == ',' || c == '.' }; erro = false },
                    "Custo por mês", teclado = KeyboardType.Decimal, prefixo = "R$ ",
                    ajuda = "Use 0 para ferramentas gratuitas"
                )
                if (erro) Text("Preencha o nome e o custo.", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val valor = if (custo.isBlank()) 0.0 else Formato.lerValor(custo)
                if (nome.isBlank() || valor == null || valor < 0) erro = true
                else aoSalvar(ferramenta.copy(nome = nome.trim(), custo = valor))
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
