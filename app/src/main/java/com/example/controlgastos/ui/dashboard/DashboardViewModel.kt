package com.example.controlgastos.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.controlgastos.data.db.MovimientoEntity
import com.example.controlgastos.data.db.TipoMovimiento
import com.example.controlgastos.data.preferences.UserPreferencesRepository
import com.example.controlgastos.data.repository.MovimientoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
  val saldo: Double = 0.0,
  val totalIngresos: Double = 0.0,
  val totalGastos: Double = 0.0,
  val moneda: String = "S/",
  val ultimosMovimientos: List<MovimientoEntity> = emptyList(),
  val cargando: Boolean = true,
)

class DashboardViewModel(
  movimientoRepository: MovimientoRepository,
  userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

  val uiState: StateFlow<DashboardUiState> =
    combine(movimientoRepository.getMovimientos(), userPreferencesRepository.preferences) {
        movimientos,
        prefs,
      ->
        val ingresos = movimientos.filter { it.tipo == TipoMovimiento.INGRESO }.sumOf { it.monto }
        val gastos = movimientos.filter { it.tipo == TipoMovimiento.GASTO }.sumOf { it.monto }
        DashboardUiState(
          saldo = ingresos - gastos,
          totalIngresos = ingresos,
          totalGastos = gastos,
          moneda = prefs.moneda,
          ultimosMovimientos = movimientos.take(5),
          cargando = false,
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())
}
