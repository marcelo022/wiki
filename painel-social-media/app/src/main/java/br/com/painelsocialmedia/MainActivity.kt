package br.com.painelsocialmedia

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import br.com.painelsocialmedia.notificacoes.Lembretes
import br.com.painelsocialmedia.ui.PainelNavegacao
import br.com.painelsocialmedia.ui.theme.PainelTheme

class MainActivity : ComponentActivity() {

    private val pedirPermissao =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
            if (concedida) Lembretes.agendar(this)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pedirPermissaoDeNotificacao()
        setContent {
            PainelTheme {
                PainelNavegacao()
            }
        }
    }

    /** No Android 13 ou mais novo é preciso pedir permissão para mostrar notificações. */
    private fun pedirPermissaoDeNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
