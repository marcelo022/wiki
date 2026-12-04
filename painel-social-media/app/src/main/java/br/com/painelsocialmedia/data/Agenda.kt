package br.com.painelsocialmedia.data

import java.time.DayOfWeek
import java.time.LocalDate

enum class TipoTarefa(val titulo: String) {
    POST("Post"),
    VIDEO("Vídeo (Reels)"),
    PRODUCAO("Produção")
}

/** Uma tarefa do calendário (igual para todos os clientes ativos naquele dia). */
data class ItemAgenda(
    val dia: LocalDate,
    val tipo: TipoTarefa,
    val tema: String,
    val horario: String?
)

object PlanoDeConteudo {
    const val HORARIO_SUGERIDO = "Melhor horário: 11h–13h ou 18h–21h"

    val TEMAS_TERCA = listOf(
        "Apresentação do negócio",
        "Dica útil para o cliente",
        "Equipe ou dono",
        "Pergunta ou enquete"
    )

    val TEMAS_SEXTA = listOf(
        "Produto ou serviço principal",
        "Promoção ou oferta",
        "Produto em destaque",
        "Convite para o fim de semana"
    )

    const val VIDEO_SEMANA_2 = "Bastidores"
    const val VIDEO_SEMANA_4 = "Produto sendo feito ou usado"
    const val PRODUCAO = "Fazer e agendar os posts da semana"

    /** 0 para a 1ª ocorrência daquele dia da semana no mês, 1 para a 2ª, etc. */
    fun ocorrenciaNoMes(dia: LocalDate): Int = (dia.dayOfMonth - 1) / 7

    fun itensDoDia(dia: LocalDate): List<ItemAgenda> {
        val n = ocorrenciaNoMes(dia)
        return when (dia.dayOfWeek) {
            DayOfWeek.TUESDAY -> listOf(
                ItemAgenda(dia, TipoTarefa.POST, TEMAS_TERCA[n % TEMAS_TERCA.size], HORARIO_SUGERIDO)
            )
            DayOfWeek.FRIDAY -> listOf(
                ItemAgenda(dia, TipoTarefa.POST, TEMAS_SEXTA[n % TEMAS_SEXTA.size], HORARIO_SUGERIDO)
            )
            DayOfWeek.WEDNESDAY -> when (n) {
                1 -> listOf(ItemAgenda(dia, TipoTarefa.VIDEO, VIDEO_SEMANA_2, HORARIO_SUGERIDO))
                3 -> listOf(ItemAgenda(dia, TipoTarefa.VIDEO, VIDEO_SEMANA_4, HORARIO_SUGERIDO))
                else -> emptyList()
            }
            DayOfWeek.SUNDAY -> listOf(ItemAgenda(dia, TipoTarefa.PRODUCAO, PRODUCAO, null))
            else -> emptyList()
        }
    }

    /** Dia com post ou vídeo para publicar (usado no lembrete das 10h). */
    fun diaDePublicacao(dia: LocalDate): Boolean =
        itensDoDia(dia).any { it.tipo == TipoTarefa.POST || it.tipo == TipoTarefa.VIDEO }

    /** O cliente participa da agenda nesse dia? (ativo e já tinha começado) */
    fun clienteNoDia(c: Cliente, dia: LocalDate): Boolean =
        c.ativo && dia.toEpochDay() >= c.dataInicio
}
