package br.com.painelsocialmedia.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

const val DIAS_MES_GRATIS = 30L
const val DIAS_MES_DESCONTO = 30L

/** Horas estimadas por mês para atender o cliente. O grátis é igual ao plano Posts. */
fun horasDoCliente(c: Cliente, a: Ajustes): Double =
    if (c.mesGratis) a.horasPosts else a.horasDo(c.planoEnum)

/** Quantos dias se passaram desde uma data (em epochDay) até hoje. */
fun diasDesde(epochDay: Long, hoje: LocalDate = LocalDate.now()): Long =
    ChronoUnit.DAYS.between(LocalDate.ofEpochDay(epochDay), hoje)

/** O mês grátis completou 30 dias e o cliente continua no grátis. */
fun gratisVencido(c: Cliente, hoje: LocalDate = LocalDate.now()): Boolean =
    c.ativo && c.mesGratis && diasDesde(c.dataInicio, hoje) >= DIAS_MES_GRATIS

/** Dias que faltam para terminar o mês grátis (0 se já terminou). */
fun diasRestantesGratis(c: Cliente, hoje: LocalDate = LocalDate.now()): Long =
    (DIAS_MES_GRATIS - diasDesde(c.dataInicio, hoje)).coerceAtLeast(0)

/** O 1º mês com desconto já passou: hora de voltar ao preço normal. */
fun descontoVencido(c: Cliente, hoje: LocalDate = LocalDate.now()): Boolean {
    if (!c.ativo || !c.primeiroMesDesconto) return false
    val inicio = c.dataDesconto ?: c.dataInicio
    return diasDesde(inicio, hoje) >= DIAS_MES_DESCONTO
}

data class FatiaCliente(val cliente: Cliente, val valor: Double, val percentual: Double)

data class ResumoFinanceiro(
    val faturamento: Double,
    val custoFerramentas: Double,
    val lucro: Double,
    val qtdPagantes: Int,
    val qtdGratis: Int,
    val horasMes: Double,
    /** Nulo quando não há horas (nenhum cliente ativo). */
    val ganhoPorHora: Double?,
    val fatias: List<FatiaCliente>,
    /** Verba que clientes do plano com anúncios pagam direto à Meta (não é faturamento). */
    val verbaAnunciosClientes: Double,
    val qtdComAnuncios: Int
)

fun calcularResumo(clientes: List<Cliente>, ferramentas: List<Ferramenta>, a: Ajustes): ResumoFinanceiro {
    val ativos = clientes.filter { it.ativo }
    val pagantes = ativos.filter { !it.mesGratis }
    val faturamento = pagantes.sumOf { it.valor }
    val custo = ferramentas.sumOf { it.custo }
    val lucro = faturamento - custo
    val horas = ativos.sumOf { horasDoCliente(it, a) }
    val fatias = pagantes
        .sortedByDescending { it.valor }
        .map { FatiaCliente(it, it.valor, if (faturamento > 0) it.valor / faturamento else 0.0) }
    val comAnuncios = pagantes.filter { it.planoEnum == Plano.POSTS_ANUNCIOS }
    return ResumoFinanceiro(
        faturamento = faturamento,
        custoFerramentas = custo,
        lucro = lucro,
        qtdPagantes = pagantes.size,
        qtdGratis = ativos.count { it.mesGratis },
        horasMes = horas,
        ganhoPorHora = if (horas > 0) lucro / horas else null,
        fatias = fatias,
        verbaAnunciosClientes = comAnuncios.size * a.verbaAnuncios,
        qtdComAnuncios = comAnuncios.size
    )
}
