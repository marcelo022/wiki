package br.com.painelsocialmedia.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.painelsocialmedia.data.Ajustes
import br.com.painelsocialmedia.data.Backup
import br.com.painelsocialmedia.data.Ferramenta
import br.com.painelsocialmedia.data.PainelRepository
import br.com.painelsocialmedia.notificacoes.Lembretes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AjustesViewModel(
    private val app: Application,
    private val repo: PainelRepository
) : AndroidViewModel(app) {

    val ajustes: StateFlow<Ajustes?> = repo.ajustes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val ferramentas: StateFlow<List<Ferramenta>> = repo.ferramentas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensagens = Channel<String>(Channel.BUFFERED)
    val mensagens = _mensagens.receiveAsFlow()

    private fun avisar(texto: String) {
        _mensagens.trySend(texto)
    }

    fun salvarAjustes(a: Ajustes) {
        viewModelScope.launch {
            repo.salvarAjustes(a)
            avisar("Valores salvos")
        }
    }

    fun salvarFerramenta(f: Ferramenta) {
        viewModelScope.launch {
            repo.salvarFerramenta(f)
            avisar(if (f.id == 0L) "Ferramenta adicionada" else "Ferramenta atualizada")
        }
    }

    fun excluirFerramenta(f: Ferramenta) {
        viewModelScope.launch {
            repo.excluirFerramenta(f)
            avisar("${f.nome} removida")
        }
    }

    fun exportarBackup(uri: Uri) {
        viewModelScope.launch {
            try {
                val json = Backup.paraJson(repo.copiaCompleta())
                escrever(uri, json)
                avisar("Backup salvo com sucesso")
            } catch (e: Exception) {
                avisar("Não foi possível salvar o backup")
            }
        }
    }

    fun importarBackup(uri: Uri) {
        viewModelScope.launch {
            try {
                val texto = withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                } ?: throw IllegalArgumentException("Não foi possível abrir o arquivo.")
                val dados = withContext(Dispatchers.Default) { Backup.deJson(texto.removePrefix("﻿")) }
                repo.restaurar(dados)
                avisar("Backup importado: ${dados.clientes.size} cliente(s), ${dados.ferramentas.size} ferramenta(s)")
            } catch (e: IllegalArgumentException) {
                avisar(e.message ?: "Backup inválido")
            } catch (e: Exception) {
                avisar("Não foi possível importar o backup")
            }
        }
    }

    fun exportarCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val csv = Backup.clientesCsv(repo.listarClientes())
                escrever(uri, csv)
                avisar("Lista de clientes exportada")
            } catch (e: Exception) {
                avisar("Não foi possível exportar a lista")
            }
        }
    }

    fun testarNotificacao() {
        if (Lembretes.podeNotificar(app)) {
            Lembretes.mostrarTeste(app)
        } else {
            avisar("As notificações estão desligadas. Ative nas configurações do celular.")
        }
    }

    private suspend fun escrever(uri: Uri, texto: String) = withContext(Dispatchers.IO) {
        app.contentResolver.openOutputStream(uri, "wt")?.use { it.write(texto.toByteArray(Charsets.UTF_8)) }
            ?: throw IllegalStateException("Arquivo indisponível")
    }
}
