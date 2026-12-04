package br.com.painelsocialmedia.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.painelsocialmedia.ui.screens.AgendaScreen
import br.com.painelsocialmedia.ui.screens.AjustesScreen
import br.com.painelsocialmedia.ui.screens.ClienteDetalheScreen
import br.com.painelsocialmedia.ui.screens.ClienteFormScreen
import br.com.painelsocialmedia.ui.screens.ClientesScreen
import br.com.painelsocialmedia.ui.screens.InicioScreen

private enum class Aba(val rota: String, val titulo: String, val icone: ImageVector) {
    INICIO("inicio", "Início", Icons.Filled.Home),
    CLIENTES("clientes", "Clientes", Icons.Filled.Person),
    AGENDA("agenda", "Agenda", Icons.Filled.DateRange),
    AJUSTES("ajustes", "Ajustes", Icons.Filled.Settings)
}

object Rotas {
    const val DETALHE = "cliente/{id}"
    const val FORM = "cliente_form?id={id}"
    fun detalhe(id: Long) = "cliente/$id"
    fun form(id: Long = 0L) = "cliente_form?id=$id"
}

@Composable
fun PainelNavegacao() {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val destino = entrada?.destination
    val mostrarBarra = Aba.entries.any { aba -> destino?.hierarchy?.any { it.route == aba.rota } == true }

    Scaffold(
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar {
                    Aba.entries.forEach { aba ->
                        NavigationBarItem(
                            selected = destino?.hierarchy?.any { it.route == aba.rota } == true,
                            onClick = {
                                nav.navigate(aba.rota) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(aba.icone, contentDescription = null) },
                            label = { Text(aba.titulo) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Aba.INICIO.rota,
            modifier = Modifier
                .padding(bottom = padding.calculateBottomPadding())
                .consumeWindowInsets(PaddingValues(bottom = padding.calculateBottomPadding()))
        ) {
            composable(Aba.INICIO.rota) {
                InicioScreen(abrirCliente = { nav.navigate(Rotas.detalhe(it)) })
            }
            composable(Aba.CLIENTES.rota) {
                ClientesScreen(
                    abrirCliente = { nav.navigate(Rotas.detalhe(it)) },
                    novoCliente = { nav.navigate(Rotas.form()) }
                )
            }
            composable(Aba.AGENDA.rota) { AgendaScreen() }
            composable(Aba.AJUSTES.rota) { AjustesScreen() }
            composable(
                Rotas.DETALHE,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                ClienteDetalheScreen(
                    voltar = { nav.popBackStack() },
                    editar = { id -> nav.navigate(Rotas.form(id)) }
                )
            }
            composable(
                Rotas.FORM,
                arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })
            ) {
                ClienteFormScreen(voltar = { nav.popBackStack() })
            }
        }
    }
}
