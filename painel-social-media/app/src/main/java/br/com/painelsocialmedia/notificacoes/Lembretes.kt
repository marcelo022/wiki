package br.com.painelsocialmedia.notificacoes

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import br.com.painelsocialmedia.MainActivity
import br.com.painelsocialmedia.R
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Lembretes diários:
 *  - 10h: se for dia de post ou vídeo, avisa o que publicar.
 *  - 18h: se for domingo, avisa que é dia de produzir os posts da semana.
 * Os alarmes são reagendados todos os dias pelo próprio receiver e depois de reiniciar o celular.
 */
object Lembretes {
    const val CANAL = "lembretes_agenda"
    const val EXTRA_TIPO = "tipo"
    const val TIPO_POST = "post"
    const val TIPO_PRODUCAO = "producao"

    private const val ID_NOTIF_POST = 1001
    private const val ID_NOTIF_PRODUCAO = 1002
    private const val ID_NOTIF_TESTE = 1003

    private val HORA_POST: LocalTime = LocalTime.of(10, 0)
    private val HORA_PRODUCAO: LocalTime = LocalTime.of(18, 0)

    fun criarCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL,
            context.getString(R.string.canal_lembretes),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Avisos dos dias de post e do dia de produção" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun agendar(context: Context) {
        agendarProximo(context, TIPO_POST, HORA_POST, codigo = 1)
        agendarProximo(context, TIPO_PRODUCAO, HORA_PRODUCAO, codigo = 2)
    }

    fun agendarProximo(context: Context, tipo: String, hora: LocalTime = horaDo(tipo), codigo: Int = codigoDo(tipo)) {
        val agora = LocalDateTime.now()
        var alvo = LocalDate.now().atTime(hora)
        if (!alvo.isAfter(agora)) alvo = alvo.plusDays(1)
        val millis = alvo.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val intent = Intent(context, LembreteReceiver::class.java).putExtra(EXTRA_TIPO, tipo)
        val pi = PendingIntent.getBroadcast(
            context, codigo, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(AlarmManager::class.java)
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
    }

    private fun horaDo(tipo: String) = if (tipo == TIPO_PRODUCAO) HORA_PRODUCAO else HORA_POST
    private fun codigoDo(tipo: String) = if (tipo == TIPO_PRODUCAO) 2 else 1

    fun podeNotificar(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun mostrarPost(context: Context, texto: String) =
        mostrar(context, ID_NOTIF_POST, "Hoje é dia de post", texto)

    fun mostrarProducao(context: Context, texto: String) =
        mostrar(context, ID_NOTIF_PRODUCAO, "Dia de produzir os posts da semana", texto)

    fun mostrarTeste(context: Context) =
        mostrar(context, ID_NOTIF_TESTE, "Painel Social Media", "As notificações estão funcionando!")

    private fun mostrar(context: Context, id: Int, titulo: String, texto: String) {
        if (!podeNotificar(context)) return
        val abrir = PendingIntent.getActivity(
            context, id,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setColor(0xFF00A862.toInt())
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notif)
        } catch (e: SecurityException) {
            // Permissão retirada pelo usuário entre a checagem e o envio: não há o que mostrar.
        }
    }
}
