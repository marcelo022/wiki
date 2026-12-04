package br.com.painelsocialmedia.notificacoes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import br.com.painelsocialmedia.PainelApp
import br.com.painelsocialmedia.data.PlanoDeConteudo
import br.com.painelsocialmedia.data.TipoTarefa
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

class LembreteReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val tipo = intent.getStringExtra(Lembretes.EXTRA_TIPO) ?: return
        val pendente = goAsync()
        val app = context.applicationContext as PainelApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val hoje = LocalDate.now()
                val clientes = app.repository.listarClientes().filter { PlanoDeConteudo.clienteNoDia(it, hoje) }
                when (tipo) {
                    Lembretes.TIPO_POST -> {
                        val itens = PlanoDeConteudo.itensDoDia(hoje)
                            .filter { it.tipo == TipoTarefa.POST || it.tipo == TipoTarefa.VIDEO }
                        if (itens.isNotEmpty() && clientes.isNotEmpty()) {
                            val oQue = itens.joinToString(" + ") { "${it.tipo.titulo}: ${it.tema}" }
                            val quem = if (clientes.size == 1) "1 cliente" else "${clientes.size} clientes"
                            Lembretes.mostrarPost(
                                context,
                                "$oQue ($quem). ${PlanoDeConteudo.HORARIO_SUGERIDO}."
                            )
                        }
                    }
                    Lembretes.TIPO_PRODUCAO -> {
                        if (hoje.dayOfWeek == DayOfWeek.SUNDAY && clientes.isNotEmpty()) {
                            Lembretes.mostrarProducao(
                                context,
                                "Faça e agende os posts da semana de: " + clientes.joinToString(", ") { it.nome } + "."
                            )
                        }
                    }
                }
            } finally {
                Lembretes.agendarProximo(context, tipo)
                pendente.finish()
            }
        }
    }
}
