package com.example.controlgastos.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.controlgastos.data.db.MovimientoEntity
import com.example.controlgastos.data.preferences.UserPreferencesRepository
import com.example.controlgastos.data.repository.MovimientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class HistorialFiltro(val categoria: String? = null, val desde: Long? = null, val hasta: Long? = null) {
  val activo: Boolean
    get() = categoria != null || desde != null || hasta != null
}

data class HistorialUiState(
  val movimientos: List<MovimientoEntity> = emptyList(),
  val categoriasDisponibles: List<String> = emptyList(),
  val filtro: HistorialFiltro = HistorialFiltro(),
  val moneda: String = "S/",
  val cargando: Boolean = true,
)

class HistorialViewModel(
  private val repository: MovimientoRepository,
  userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

  private val filtro = MutableStateFlow(HistorialFiltro())

  val uiState: StateFlow<HistorialUiState> =
    combine(
        filtro.flatMapLatest { f -> repository.getMovimientosFiltrados(f.categoria, f.desde, f.hasta) },
        repository.getCategorias(),
        filtro,
        userPreferencesRepository.preferences,
      ) { movimientos, categorias, filtroActual, prefs ->
        HistorialUiState(
          movimientos = movimientos,
          categoriasDisponibles = categorias,
          filtro = filtroActual,
          moneda = prefs.moneda,
          cargando = false,
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistorialUiState())

  fun setCategoriaFiltro(categoria: String?) {
    filtro.value = filtro.value.copy(categoria = categoria)
  }

  fun setRangoFechas(desde: Long?, hasta: Long?) {
    filtro.value = filtro.value.copy(desde = desde, hasta = hasta)
  }

  fun limpiarFiltros() {
    filtro.value = HistorialFiltro()
  }
}
