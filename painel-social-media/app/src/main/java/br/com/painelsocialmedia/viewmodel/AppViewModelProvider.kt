package br.com.painelsocialmedia.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.painelsocialmedia.PainelApp

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { InicioViewModel(app().repository) }
        initializer { ClientesViewModel(app().repository) }
        initializer { ClienteDetalheViewModel(createSavedStateHandle(), app().repository) }
        initializer { ClienteFormViewModel(createSavedStateHandle(), app().repository) }
        initializer { AgendaViewModel(app().repository) }
        initializer { AjustesViewModel(app(), app().repository) }
    }
}

private fun CreationExtras.app(): PainelApp = this[APPLICATION_KEY] as PainelApp
