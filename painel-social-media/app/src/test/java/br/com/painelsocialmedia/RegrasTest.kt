package br.com.painelsocialmedia

import br.com.painelsocialmedia.data.Ajustes
import br.com.painelsocialmedia.data.Backup
import br.com.painelsocialmedia.data.Cliente
import br.com.painelsocialmedia.data.DadosBackup
import br.com.painelsocialmedia.data.Etiqueta
import br.com.painelsocialmedia.data.Ferramenta
import br.com.painelsocialmedia.data.Plano
import br.com.painelsocialmedia.data.PlanoDeConteudo
import br.com.painelsocialmedia.data.StatusCliente
import br.com.painelsocialmedia.data.TarefaFeita
import br.com.painelsocialmedia.data.TipoTarefa
import br.com.painelsocialmedia.data.calcularResumo
import br.com.painelsocialmedia.data.descontoVencido
import br.com.painelsocialmedia.data.gratisVencido
import br.com.painelsocialmedia.util.Formato
import br.com.painelsocialmedia.util.WhatsApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RegrasTest {
    private val hoje = LocalDate.of(2026, 12, 4)
    private val ferramentas = listOf(
        Ferramenta(1, "ChatGPT Plus", 99.99),
        Ferramenta(2, "Canva Pro", 34.90),
        Ferramenta(3, "CapCut", 0.0),
        Ferramenta(4, "Meta Business Suite", 0.0)
    )

    private fun cliente(
        id: Long, valor: Double, plano: Plano = Plano.POSTS, gratis: Boolean = false,
        desconto: Boolean = false, status: StatusCliente = StatusCliente.ATIVO, inicio: LocalDate = hoje
    ) = Cliente(
        id = id, nome = "Cliente $id", plano = plano.name, valor = valor, status = status.name,
        dataInicio = inicio.toEpochDay(), mesGratis = gratis, primeiroMesDesconto = desconto
    )

    @Test
    fun ferramentasPadraoSomam13489() {
        assertEquals(134.89, ferramentas.sumOf { it.custo }, 0.001)
    }

    @Test
    fun resumoIgnoraGratisPausadosEVerbaDeAnuncios() {
        val clientes = listOf(
            cliente(1, 249.0),
            cliente(2, 249.0, Plano.POSTS_ANUNCIOS),
            cliente(3, 199.0, desconto = true),
            cliente(4, 0.0, gratis = true),
            cliente(5, 249.0, status = StatusCliente.PAUSADO),
            cliente(6, 249.0, status = StatusCliente.ENCERRADO)
        )
        val r = calcularResumo(clientes, ferramentas, Ajustes())
        assertEquals(697.0, r.faturamento, 0.001)
        assertEquals(697.0 - 134.89, r.lucro, 0.001)
        assertEquals(3, r.qtdPagantes)
        assertEquals(1, r.qtdGratis)
        // 8 + 10 + 8 + 8 (grátis = Posts)
        assertEquals(34.0, r.horasMes, 0.001)
        assertEquals((697.0 - 134.89) / 34.0, r.ganhoPorHora!!, 0.001)
        assertEquals(150.0, r.verbaAnunciosClientes, 0.001)
        assertEquals(1.0, r.fatias.sumOf { it.percentual }, 0.001)
    }

    @Test
    fun semClientesNaoHaGanhoPorHora() {
        val r = calcularResumo(emptyList(), ferramentas, Ajustes())
        assertNull(r.ganhoPorHora)
        assertEquals(-134.89, r.lucro, 0.001)
    }

    @Test
    fun etiquetas() {
        assertEquals(Etiqueta.ATIVO, cliente(1, 249.0).etiqueta)
        assertEquals(Etiqueta.GRATIS, cliente(1, 0.0, gratis = true).etiqueta)
        assertEquals(Etiqueta.DESCONTO, cliente(1, 199.0, desconto = true).etiqueta)
        assertEquals(Etiqueta.PAUSADO, cliente(1, 249.0, gratis = true, status = StatusCliente.PAUSADO).etiqueta)
        assertEquals(Etiqueta.ENCERRADO, cliente(1, 249.0, status = StatusCliente.ENCERRADO).etiqueta)
    }

    @Test
    fun avisoDoMesGratisAos30Dias() {
        assertFalse(gratisVencido(cliente(1, 0.0, gratis = true, inicio = hoje.minusDays(29)), hoje))
        assertTrue(gratisVencido(cliente(1, 0.0, gratis = true, inicio = hoje.minusDays(30)), hoje))
        assertFalse(gratisVencido(cliente(1, 249.0, inicio = hoje.minusDays(60)), hoje))
        assertTrue(descontoVencido(cliente(1, 199.0, desconto = true, inicio = hoje.minusDays(30)), hoje))
    }

    @Test
    fun agendaDeDezembro2026() {
        // Dezembro/2026: terças 1, 8, 15, 22, 29; sextas 4, 11, 18, 25; quartas 2, 9, 16, 23, 30; domingos 6, 13, 20, 27
        fun item(d: Int) = PlanoDeConteudo.itensDoDia(LocalDate.of(2026, 12, d))
        assertEquals("Apresentação do negócio", item(1).single().tema)
        assertEquals("Dica útil para o cliente", item(8).single().tema)
        assertEquals("Equipe ou dono", item(15).single().tema)
        assertEquals("Pergunta ou enquete", item(22).single().tema)
        assertEquals("Apresentação do negócio", item(29).single().tema)
        assertEquals("Produto ou serviço principal", item(4).single().tema)
        assertEquals("Convite para o fim de semana", item(25).single().tema)
        assertTrue(item(2).isEmpty())
        assertEquals(TipoTarefa.VIDEO, item(9).single().tipo)
        assertEquals("Bastidores", item(9).single().tema)
        assertTrue(item(16).isEmpty())
        assertEquals("Produto sendo feito ou usado", item(23).single().tema)
        assertEquals(TipoTarefa.PRODUCAO, item(6).single().tipo)
        assertTrue(item(7).isEmpty())
        val mes = (1..31).flatMap { item(it) }
        assertEquals(9, mes.count { it.tipo == TipoTarefa.POST })
        assertEquals(2, mes.count { it.tipo == TipoTarefa.VIDEO })
    }

    @Test
    fun formatoBrasileiro() {
        assertEquals("R$ 1.234,56", Formato.reais(1234.56))
        assertEquals("R$ 134,89", Formato.reais(134.89))
        assertEquals("- R$ 10,00", Formato.reais(-10.0))
        assertEquals(1234.56, Formato.lerValor("1.234,56")!!, 0.001)
        assertEquals(249.9, Formato.lerValor("R$ 249,90")!!, 0.001)
        assertEquals(99.99, Formato.lerValor("99.99")!!, 0.001)
        assertNull(Formato.lerValor("abc"))
        assertEquals("249,00", Formato.campo(249.0))
        assertEquals("7,5", Formato.horas(7.5))
        assertEquals("8", Formato.horas(8.0))
    }

    @Test
    fun linkDoWhatsApp() {
        assertEquals("https://wa.me/5514999998888", WhatsApp.link("(14) 99999-8888"))
        assertEquals("https://wa.me/5514999998888", WhatsApp.link("+55 14 99999-8888"))
        assertNull(WhatsApp.link("9999"))
    }

    @Test
    fun backupIdaEVolta() {
        val c = cliente(7, 199.0, Plano.POSTS_ANUNCIOS, desconto = true).copy(
            tipo = "Padaria", whatsapp = "14 99999-8888", seguidoresInicio = 300, seguidoresFim = 350,
            observacoes = "Dono: \"Zé\"; gosta de vídeo", dataDesconto = hoje.toEpochDay()
        )
        val dados = DadosBackup(
            clientes = listOf(c),
            ferramentas = ferramentas,
            tarefas = listOf(TarefaFeita(7, hoje.toEpochDay(), TipoTarefa.POST.name)),
            ajustes = Ajustes(precoPosts = 260.0, limiteGratis = 2)
        )
        val volta = Backup.deJson(Backup.paraJson(dados))
        assertEquals(dados, volta)
    }

    @Test(expected = IllegalArgumentException::class)
    fun backupInvalido() {
        Backup.deJson("{\"qualquer\": 1}")
    }

    @Test
    fun csvComSeparadorEAspas() {
        val c = cliente(1, 249.0).copy(nome = "Salão; da Ana", observacoes = "linha1\nlinha2")
        val csv = Backup.clientesCsv(listOf(c))
        assertTrue(csv.startsWith("﻿Nome;Tipo;"))
        assertTrue(csv.contains("\"Salão; da Ana\""))
        assertTrue(csv.contains("249,00"))
        assertTrue(csv.contains("linha1 linha2"))
    }
}
