package br.com.painelsocialmedia.notificacoes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Depois de reiniciar o celular (ou atualizar o app), os alarmes precisam ser agendados de novo. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Lembretes.criarCanal(context)
            Lembretes.agendar(context)
        }
    }
}
