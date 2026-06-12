package com.example.controlgastos.data

import android.content.Context
import com.example.controlgastos.data.db.ControlGastosDatabase
import com.example.controlgastos.data.preferences.DefaultUserPreferencesRepository
import com.example.controlgastos.data.preferences.UserPreferencesRepository
import com.example.controlgastos.data.repository.DefaultMovimientoRepository
import com.example.controlgastos.data.repository.MovimientoRepository

/**
 * Contenedor simple de dependencias. Se obtiene una sola instancia desde
 * [com.example.controlgastos.MainActivity] y se pasa hacia abajo a las pantallas.
 */
class AppContainer(context: Context) {
  private val database: ControlGastosDatabase = ControlGastosDatabase.getInstance(context)

  val movimientoRepository: MovimientoRepository = DefaultMovimientoRepository(database.movimientoDao())

  val userPreferencesRepository: UserPreferencesRepository = DefaultUserPreferencesRepository(context)
}
