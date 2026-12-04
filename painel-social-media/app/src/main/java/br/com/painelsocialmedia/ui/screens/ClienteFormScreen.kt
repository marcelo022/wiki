package br.com.painelsocialmedia.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.painelsocialmedia.data.Plano
import br.com.painelsocialmedia.data.StatusCliente
import br.com.painelsocialmedia.ui.components.CampoData
import br.com.painelsocialmedia.ui.components.CampoTexto
import br.com.painelsocialmedia.ui.components.DialogoConfirmar
import br.com.painelsocialmedia.ui.components.LinhaSwitch
import br.com.painelsocialmedia.ui.components.Secao
import br.com.painelsocialmedia.util.Formato
import br.com.painelsocialmedia.viewmodel.AppViewModelProvider
import br.com.painelsocialmedia.viewmodel.ClienteFormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteFormScreen(
    voltar: () -> Unit,
    vm: ClienteFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val f = estado.form
    val a = estado.ajustes

    LaunchedEffect(estado.salvo) { if (estado.salvo) voltar() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (vm.editando) "Editar cliente" else "Novo cliente") },
                navigationIcon = {
                    IconButton(onClick = voltar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
                }
            )
        }
    ) { padding ->
        if (!estado.carregado) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Secao("Negócio") {
                CampoTexto(f.nome, vm::nome, "Nome do negócio *", erro = if (estado.erroNome) "Informe o nome" else null)
                CampoTexto(f.tipo, vm::tipo, "Tipo (padaria, salão, pet shop...)")
                CampoTexto(
                    f.whatsapp, vm::whatsapp, "WhatsApp (DDD + número)",
                    teclado = KeyboardType.Phone,
                    ajuda = "Ex.: 14 99999-9999"
                )
            }

            Secao("Plano") {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    Plano.entries.forEachIndexed { i, p ->
                        SegmentedButton(
                            selected = f.plano == p,
                            onClick = { vm.plano(p) },
                            enabled = !(f.mesGratis && p == Plano.POSTS_ANUNCIOS),
                            shape = SegmentedButtonDefaults.itemShape(i, Plano.entries.size),
                            modifier = Modifier.height(52.dp)
                        ) { Text(p.titulo, textAlign = TextAlign.Center) }
                    }
                }
                Text(
                    when {
                        f.mesGratis -> "Mês grátis: igual ao plano Posts, sem anúncios, por 1 mês. Não conta no faturamento."
                        f.plano == Plano.POSTS -> "8 posts com arte e legenda + 2 Reels por mês. Cerca de ${Formato.horas(a.horasPosts)} h/mês."
                        else -> "Posts + gestão de anúncios. O cliente paga ${Formato.reais(a.verbaAnuncios)}/mês direto à Meta via Pix " +
                            "(não entra no seu faturamento). Total para o cliente: ${Formato.reais(a.precoAnuncios + a.verbaAnuncios)}. " +
                            "Cerca de ${Formato.horas(a.horasAnuncios)} h/mês."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinhaSwitch(
                    "Mês grátis",
                    "Teste de 1 mês. Máximo de ${a.limiteGratis} ao mesmo tempo.",
                    f.mesGratis,
                    vm::mesGratis
                )
                LinhaSwitch(
                    "1º mês com desconto",
                    "Para quem fez o mês grátis: ${Formato.reais(a.valorDesconto)} no primeiro mês pago.",
                    f.primeiroMesDesconto,
                    vm::primeiroMesDesconto
                )
                CampoTexto(
                    f.valor, vm::valor, "Valor que eu recebo por mês",
                    teclado = KeyboardType.Decimal,
                    prefixo = "R$ ",
                    erro = if (estado.erroValor) "Informe um valor válido" else null,
                    ajuda = "Preenchido pelo plano. Pode mudar se combinou outro valor.",
                    habilitado = !f.mesGratis
                )
            }

            Secao("Situação") {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    StatusCliente.entries.forEachIndexed { i, s ->
                        SegmentedButton(
                            selected = f.status == s,
                            onClick = { vm.status(s) },
                            shape = SegmentedButtonDefaults.itemShape(i, StatusCliente.entries.size),
                            modifier = Modifier.height(52.dp)
                        ) { Text(s.titulo) }
                    }
                }
                CampoData("Data de início", f.dataInicio, vm::dataInicio)
            }

            Secao("Seguidores no Instagram") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CampoTexto(
                        f.seguidoresInicio, vm::seguidoresInicio, "No início",
                        teclado = KeyboardType.Number, modifier = Modifier.weight(1f)
                    )
                    CampoTexto(
                        f.seguidoresFim, vm::seguidoresFim, "No fim do mês",
                        teclado = KeyboardType.Number, modifier = Modifier.weight(1f)
                    )
                }
            }

            Secao("Observações") {
                CampoTexto(f.observacoes, vm::observacoes, "Anotações sobre o cliente", linhas = 3)
            }

            Button(
                onClick = { vm.salvar() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text(if (vm.editando) "Salvar alterações" else "Cadastrar cliente") }
            Spacer(Modifier.height(24.dp))
        }

        if (estado.confirmarLimiteGratis) {
            DialogoConfirmar(
                titulo = "Limite de clientes grátis",
                texto = "Você já tem ${a.limiteGratis} ou mais clientes no mês grátis ao mesmo tempo. Quer salvar mesmo assim?",
                confirmar = "Salvar mesmo assim",
                aoConfirmar = { vm.salvar(ignorarLimite = true) },
                aoCancelar = { vm.cancelarLimite() }
            )
        }
    }
}
