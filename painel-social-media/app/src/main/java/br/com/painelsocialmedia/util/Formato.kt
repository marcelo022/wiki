package br.com.painelsocialmedia.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object Formato {
    val BRASIL: Locale = Locale("pt", "BR")

    private val simbolos = DecimalFormatSymbols(BRASIL)
    private val formatoNumero = DecimalFormat("#,##0.00", simbolos)
    private val formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy", BRASIL)

    /** R$ 1.234,56 */
    fun reais(valor: Double): String {
        val negativo = valor < 0
        val texto = "R$ " + formatoNumero.format(kotlin.math.abs(valor))
        return if (negativo) "- $texto" else texto
    }

    /** 1.234,56 (sem o R$), usado em campos de texto e no CSV. */
    fun numero(valor: Double): String = formatoNumero.format(valor)

    /** Valor para mostrar dentro de um campo editável: 249,00 / 99,99 */
    fun campo(valor: Double): String = String.format(BRASIL, "%.2f", valor)

    /** Horas sem casas decimais desnecessárias: 8 / 7,5 */
    fun horas(valor: Double): String =
        if (valor % 1.0 == 0.0) valor.toLong().toString()
        else NumberFormat.getNumberInstance(BRASIL).apply { maximumFractionDigits = 1 }.format(valor)

    /**
     * Converte o texto digitado em número. Aceita "249", "249,90", "1.249,90", "R$ 249,90" e "249.90".
     * Retorna nulo se não for um número válido.
     */
    fun lerValor(texto: String): Double? {
        var t = texto.replace("R$", "").replace(" ", "").replace(" ", "").trim()
        if (t.isEmpty()) return null
        t = if (t.contains(',')) t.replace(".", "").replace(',', '.') else t
        return t.toDoubleOrNull()?.takeIf { !it.isNaN() && !it.isInfinite() }
    }

    fun data(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(formatoData)

    fun data(dia: LocalDate): String = dia.format(formatoData)

    /** "dezembro de 2026" */
    fun mesAno(mes: YearMonth): String =
        mes.month.getDisplayName(TextStyle.FULL, BRASIL) + " de " + mes.year

    /** "terça-feira, 8 de dezembro" */
    fun diaPorExtenso(dia: LocalDate): String {
        val semana = dia.dayOfWeek.getDisplayName(TextStyle.FULL, BRASIL)
        val mes = dia.month.getDisplayName(TextStyle.FULL, BRASIL)
        return "${semana.replaceFirstChar { it.uppercase() }}, ${dia.dayOfMonth} de $mes"
    }

    fun inteiro(n: Int): String = NumberFormat.getIntegerInstance(BRASIL).format(n)

    fun percentual(fracao: Double): String =
        NumberFormat.getPercentInstance(BRASIL).apply { maximumFractionDigits = 0 }.format(fracao)
}

object WhatsApp {
    /** Só os dígitos, com o 55 do Brasil na frente quando faltar. */
    fun numeroInternacional(telefone: String): String? {
        val digitos = telefone.filter { it.isDigit() }.trimStart('0')
        if (digitos.length < 10) return null
        return if (digitos.length <= 11) "55$digitos" else digitos
    }

    fun link(telefone: String): String? = numeroInternacional(telefone)?.let { "https://wa.me/$it" }
}
