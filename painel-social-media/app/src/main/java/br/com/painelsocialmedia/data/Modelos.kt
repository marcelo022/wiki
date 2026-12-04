package br.com.painelsocialmedia.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Planos oferecidos. O nome do enum é o que fica salvo no banco. */
enum class Plano(val titulo: String) {
    POSTS("Posts"),
    POSTS_ANUNCIOS("Posts + Anúncios");

    companion object {
        fun de(valor: String): Plano = entries.firstOrNull { it.name == valor } ?: POSTS
    }
}

/** Situação do contrato com o cliente. */
enum class StatusCliente(val titulo: String) {
    ATIVO("Ativo"),
    PAUSADO("Pausado"),
    ENCERRADO("Encerrado");

    companion object {
        fun de(valor: String): StatusCliente = entries.firstOrNull { it.name == valor } ?: ATIVO
    }
}

/** Etiqueta mostrada na lista de clientes (calculada a partir do status e das opções). */
enum class Etiqueta(val titulo: String) {
    ATIVO("Ativo"),
    GRATIS("Grátis"),
    DESCONTO("Desconto"),
    PAUSADO("Pausado"),
    ENCERRADO("Encerrado")
}

@Entity(tableName = "clientes")
data class Cliente(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val tipo: String = "",
    val whatsapp: String = "",
    val plano: String = Plano.POSTS.name,
    /** Valor que EU recebo por mês (não inclui a verba de anúncios paga à Meta). */
    val valor: Double = 0.0,
    val status: String = StatusCliente.ATIVO.name,
    /** Data de início, em dias desde 01/01/1970 (LocalDate.toEpochDay). */
    val dataInicio: Long,
    val mesGratis: Boolean = false,
    val primeiroMesDesconto: Boolean = false,
    /** Dia em que o 1º mês com desconto começou (para avisar quando acabar). */
    val dataDesconto: Long? = null,
    val seguidoresInicio: Int? = null,
    val seguidoresFim: Int? = null,
    val observacoes: String = ""
) {
    val planoEnum: Plano get() = Plano.de(plano)
    val statusEnum: StatusCliente get() = StatusCliente.de(status)
    val ativo: Boolean get() = statusEnum == StatusCliente.ATIVO

    /** Ativo e pagante: entra no faturamento. */
    val pagante: Boolean get() = ativo && !mesGratis

    val etiqueta: Etiqueta
        get() = when (statusEnum) {
            StatusCliente.PAUSADO -> Etiqueta.PAUSADO
            StatusCliente.ENCERRADO -> Etiqueta.ENCERRADO
            StatusCliente.ATIVO -> when {
                mesGratis -> Etiqueta.GRATIS
                primeiroMesDesconto -> Etiqueta.DESCONTO
                else -> Etiqueta.ATIVO
            }
        }
}

@Entity(tableName = "ferramentas")
data class Ferramenta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val custo: Double
)

/** Uma tarefa da agenda marcada como feita para um cliente em um dia. */
@Entity(
    tableName = "tarefas_feitas",
    primaryKeys = ["clienteId", "dia", "tipo"],
    foreignKeys = [
        ForeignKey(
            entity = Cliente::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("clienteId"), Index("dia")]
)
data class TarefaFeita(
    val clienteId: Long,
    val dia: Long,
    val tipo: String
)

/** Valores editáveis em Ajustes (guardados no DataStore). */
data class Ajustes(
    val precoPosts: Double = 249.0,
    val precoAnuncios: Double = 249.0,
    val verbaAnuncios: Double = 150.0,
    val valorDesconto: Double = 199.0,
    val horasPosts: Double = 8.0,
    val horasAnuncios: Double = 10.0,
    val limiteGratis: Int = 3
) {
    fun precoDo(plano: Plano): Double = when (plano) {
        Plano.POSTS -> precoPosts
        Plano.POSTS_ANUNCIOS -> precoAnuncios
    }

    fun horasDo(plano: Plano): Double = when (plano) {
        Plano.POSTS -> horasPosts
        Plano.POSTS_ANUNCIOS -> horasAnuncios
    }
}
