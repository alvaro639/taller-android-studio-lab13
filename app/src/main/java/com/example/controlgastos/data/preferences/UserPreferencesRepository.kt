package com.example.controlgastos.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
  val moneda: String = "S/",
  val modoOscuro: Boolean? = null, // null = seguir al sistema
)

interface UserPreferencesRepository {
  val preferences: Flow<UserPreferences>

  suspend fun setMoneda(moneda: String)

  suspend fun setModoOscuro(activado: Boolean?)
}

class DefaultUserPreferencesRepository(private val context: Context) : UserPreferencesRepository {

  private object Keys {
    val MONEDA = stringPreferencesKey("moneda")
    val MODO_OSCURO = booleanPreferencesKey("modo_oscuro")
    val MODO_OSCURO_SET = booleanPreferencesKey("modo_oscuro_set")
  }

  override val preferences: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      UserPreferences(
        moneda = prefs[Keys.MONEDA] ?: "S/",
        modoOscuro = if (prefs[Keys.MODO_OSCURO_SET] == true) prefs[Keys.MODO_OSCURO] else null,
      )
    }

  override suspend fun setMoneda(moneda: String) {
    context.dataStore.edit { it[Keys.MONEDA] = moneda }
  }

  override suspend fun setModoOscuro(activado: Boolean?) {
    context.dataStore.edit { prefs ->
      if (activado == null) {
        prefs[Keys.MODO_OSCURO_SET] = false
      } else {
        prefs[Keys.MODO_OSCURO_SET] = true
        prefs[Keys.MODO_OSCURO] = activado
      }
    }
  }
}

val MONEDAS_DISPONIBLES = listOf("S/", "$", "€", "MX$", "$ ARS")
