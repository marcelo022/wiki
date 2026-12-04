package br.com.painelsocialmedia.data

import br.com.painelsocialmedia.util.Formato
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Conversão dos dados para JSON (backup) e CSV (lista de clientes). */
object Backup {
    private const val VERSAO = 1

    fun paraJson(d: DadosBackup): String {
        val raiz = JSONObject()
        raiz.put("app", "Painel Social Media")
        raiz.put("versao", VERSAO)
        raiz.put("geradoEm", LocalDate.now().toString())

        raiz.put("ajustes", JSONObject().apply {
            put("precoPosts", d.ajustes.precoPosts)
            put("precoAnuncios", d.ajustes.precoAnuncios)
            put("verbaAnuncios", d.ajustes.verbaAnuncios)
            put("valorDesconto", d.ajustes.valorDesconto)
            put("horasPosts", d.ajustes.horasPosts)
            put("horasAnuncios", d.ajustes.horasAnuncios)
            put("limiteGratis", d.ajustes.limiteGratis)
        })

        raiz.put("clientes", JSONArray().apply {
            d.clientes.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("nome", c.nome)
                    put("tipo", c.tipo)
                    put("whatsapp", c.whatsapp)
                    put("plano", c.plano)
                    put("valor", c.valor)
                    put("status", c.status)
                    put("dataInicio", LocalDate.ofEpochDay(c.dataInicio).toString())
                    put("mesGratis", c.mesGratis)
                    put("primeiroMesDesconto", c.primeiroMesDesconto)
                    put("dataDesconto", c.dataDesconto?.let { LocalDate.ofEpochDay(it).toString() } ?: JSONObject.NULL)
                    put("seguidoresInicio", c.seguidoresInicio ?: JSONObject.NULL)
                    put("seguidoresFim", c.seguidoresFim ?: JSONObject.NULL)
                    put("observacoes", c.observacoes)
                })
            }
        })

        raiz.put("ferramentas", JSONArray().apply {
            d.ferramentas.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id)
                    put("nome", f.nome)
                    put("custo", f.custo)
                })
            }
        })

        raiz.put("tarefasFeitas", JSONArray().apply {
            d.tarefas.forEach { t ->
                put(JSONObject().apply {
                    put("clienteId", t.clienteId)
                    put("dia", LocalDate.ofEpochDay(t.dia).toString())
                    put("tipo", t.tipo)
                })
            }
        })
        return raiz.toString(2)
    }

    /** Lê um backup. Lança [IllegalArgumentException] com mensagem amigável se o arquivo for inválido. */
    fun deJson(texto: String): DadosBackup {
        val raiz = try {
            JSONObject(texto)
        } catch (e: Exception) {
            throw IllegalArgumentException("O arquivo não é um backup válido.")
        }
        if (!raiz.has("clientes") || !raiz.has("ferramentas")) {
            throw IllegalArgumentException("Esse arquivo não é um backup do Painel Social Media.")
        }
        try {
            val padrao = Ajustes()
            val aj = raiz.optJSONObject("ajustes")
            val ajustes = if (aj == null) padrao else Ajustes(
                precoPosts = aj.optDouble("precoPosts", padrao.precoPosts),
                precoAnuncios = aj.optDouble("precoAnuncios", padrao.precoAnuncios),
                verbaAnuncios = aj.optDouble("verbaAnuncios", padrao.verbaAnuncios),
                valorDesconto = aj.optDouble("valorDesconto", padrao.valorDesconto),
                horasPosts = aj.optDouble("horasPosts", padrao.horasPosts),
                horasAnuncios = aj.optDouble("horasAnuncios", padrao.horasAnuncios),
                limiteGratis = aj.optInt("limiteGratis", padrao.limiteGratis)
            )

            val clientes = mutableListOf<Cliente>()
            val arrC = raiz.getJSONArray("clientes")
            for (i in 0 until arrC.length()) {
                val o = arrC.getJSONObject(i)
                clientes += Cliente(
                    id = o.getLong("id"),
                    nome = o.getString("nome"),
                    tipo = o.optString("tipo", ""),
                    whatsapp = o.optString("whatsapp", ""),
                    plano = Plano.de(o.optString("plano", Plano.POSTS.name)).name,
                    valor = o.optDouble("valor", 0.0),
                    status = StatusCliente.de(o.optString("status", StatusCliente.ATIVO.name)).name,
                    dataInicio = LocalDate.parse(o.getString("dataInicio")).toEpochDay(),
                    mesGratis = o.optBoolean("mesGratis", false),
                    primeiroMesDesconto = o.optBoolean("primeiroMesDesconto", false),
                    dataDesconto = o.stringOuNulo("dataDesconto")?.let { LocalDate.parse(it).toEpochDay() },
                    seguidoresInicio = o.intOuNulo("seguidoresInicio"),
                    seguidoresFim = o.intOuNulo("seguidoresFim"),
                    observacoes = o.optString("observacoes", "")
                )
            }

            val ferramentas = mutableListOf<Ferramenta>()
            val arrF = raiz.getJSONArray("ferramentas")
            for (i in 0 until arrF.length()) {
                val o = arrF.getJSONObject(i)
                ferramentas += Ferramenta(o.getLong("id"), o.getString("nome"), o.optDouble("custo", 0.0))
            }

            val tarefas = mutableListOf<TarefaFeita>()
            val arrT = raiz.optJSONArray("tarefasFeitas") ?: JSONArray()
            for (i in 0 until arrT.length()) {
                val o = arrT.getJSONObject(i)
                tarefas += TarefaFeita(
                    clienteId = o.getLong("clienteId"),
                    dia = LocalDate.parse(o.getString("dia")).toEpochDay(),
                    tipo = o.getString("tipo")
                )
            }
            return DadosBackup(clientes, ferramentas, tarefas, ajustes)
        } catch (e: Exception) {
            throw IllegalArgumentException("O backup está incompleto ou danificado.")
        }
    }

    private fun JSONObject.stringOuNulo(chave: String): String? =
        if (!has(chave) || isNull(chave)) null else getString(chave).takeIf { it.isNotBlank() }

    private fun JSONObject.intOuNulo(chave: String): Int? =
        if (!has(chave) || isNull(chave)) null else getInt(chave)

    /** CSV separado por ponto e vírgula, que o Excel e o Google Planilhas em português abrem direto. */
    fun clientesCsv(clientes: List<Cliente>): String {
        val sb = StringBuilder()
        sb.append('﻿') // BOM: faz o Excel reconhecer os acentos
        val cabecalho = listOf(
            "Nome", "Tipo", "WhatsApp", "Plano", "Valor que recebo", "Status", "Etiqueta",
            "Data de início", "Mês grátis", "1º mês com desconto", "Seguidores no início",
            "Seguidores no fim do mês", "Crescimento", "Observações"
        )
        sb.append(cabecalho.joinToString(";") { campo(it) }).append("\r\n")
        clientes.forEach { c ->
            val crescimento = if (c.seguidoresInicio != null && c.seguidoresFim != null)
                (c.seguidoresFim - c.seguidoresInicio).toString() else ""
            val linha = listOf(
                c.nome,
                c.tipo,
                c.whatsapp,
                c.planoEnum.titulo,
                Formato.numero(c.valor),
                c.statusEnum.titulo,
                c.etiqueta.titulo,
                Formato.data(c.dataInicio),
                if (c.mesGratis) "Sim" else "Não",
                if (c.primeiroMesDesconto) "Sim" else "Não",
                c.seguidoresInicio?.toString() ?: "",
                c.seguidoresFim?.toString() ?: "",
                crescimento,
                c.observacoes
            )
            sb.append(linha.joinToString(";") { campo(it) }).append("\r\n")
        }
        return sb.toString()
    }

    private fun campo(valor: String): String {
        val limpo = valor.replace("\r", " ").replace("\n", " ")
        return if (limpo.contains(';') || limpo.contains('"')) "\"" + limpo.replace("\"", "\"\"") + "\"" else limpo
    }
}
