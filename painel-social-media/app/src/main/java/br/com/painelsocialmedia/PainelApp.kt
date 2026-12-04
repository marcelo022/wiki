package br.com.painelsocialmedia

import android.app.Application
import br.com.painelsocialmedia.data.AjustesRepository
import br.com.painelsocialmedia.data.AppDatabase
import br.com.painelsocialmedia.data.PainelRepository
import br.com.painelsocialmedia.notificacoes.Lembretes

class PainelApp : Application() {
    val repository: PainelRepository by lazy {
        PainelRepository(AppDatabase.criar(this), AjustesRepository(this))
    }

    override fun onCreate() {
        super.onCreate()
        Lembretes.criarCanal(this)
        Lembretes.agendar(this)
    }
}
