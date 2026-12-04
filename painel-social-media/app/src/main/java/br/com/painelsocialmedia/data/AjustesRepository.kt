package br.com.painelsocialmedia.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

class AjustesRepository(private val context: Context) {

    private object Chaves {
        val PRECO_POSTS = doublePreferencesKey("preco_posts")
        val PRECO_ANUNCIOS = doublePreferencesKey("preco_anuncios")
        val VERBA_ANUNCIOS = doublePreferencesKey("verba_anuncios")
        val VALOR_DESCONTO = doublePreferencesKey("valor_desconto")
        val HORAS_POSTS = doublePreferencesKey("horas_posts")
        val HORAS_ANUNCIOS = doublePreferencesKey("horas_anuncios")
        val LIMITE_GRATIS = intPreferencesKey("limite_gratis")
    }

    val ajustes: Flow<Ajustes> = context.dataStore.data.map { p ->
        val padrao = Ajustes()
        Ajustes(
            precoPosts = p[Chaves.PRECO_POSTS] ?: padrao.precoPosts,
            precoAnuncios = p[Chaves.PRECO_ANUNCIOS] ?: padrao.precoAnuncios,
            verbaAnuncios = p[Chaves.VERBA_ANUNCIOS] ?: padrao.verbaAnuncios,
            valorDesconto = p[Chaves.VALOR_DESCONTO] ?: padrao.valorDesconto,
            horasPosts = p[Chaves.HORAS_POSTS] ?: padrao.horasPosts,
            horasAnuncios = p[Chaves.HORAS_ANUNCIOS] ?: padrao.horasAnuncios,
            limiteGratis = p[Chaves.LIMITE_GRATIS] ?: padrao.limiteGratis
        )
    }

    suspend fun atual(): Ajustes = ajustes.first()

    suspend fun salvar(a: Ajustes) {
        context.dataStore.edit { p ->
            p[Chaves.PRECO_POSTS] = a.precoPosts
            p[Chaves.PRECO_ANUNCIOS] = a.precoAnuncios
            p[Chaves.VERBA_ANUNCIOS] = a.verbaAnuncios
            p[Chaves.VALOR_DESCONTO] = a.valorDesconto
            p[Chaves.HORAS_POSTS] = a.horasPosts
            p[Chaves.HORAS_ANUNCIOS] = a.horasAnuncios
            p[Chaves.LIMITE_GRATIS] = a.limiteGratis
        }
    }
}
