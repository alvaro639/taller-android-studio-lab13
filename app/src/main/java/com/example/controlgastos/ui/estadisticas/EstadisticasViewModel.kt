package com.example.controlgastos.ui.estadisticas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.controlgastos.data.db.TipoMovimiento
import com.example.controlgastos.data.preferences.UserPreferencesRepository
import com.example.controlgastos.data.repository.MovimientoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class CategoriaResumen(val categoria: String, val total: Double)

data class DiaResumen(val etiqueta: String, val ingresos: Double, val gastos: Double)

data class EstadisticasUiState(
  val moneda: String = "S/",
  val totalHoy: Double = 0.0,
  val totalSemana: Double = 0.0,
  val totalMes: Double = 0.0,
  val gastosPorCategoria: List<CategoriaResumen> = emptyList(),
  val ultimos7Dias: List<DiaResumen> = emptyList(),
  val cargando: Boolean = true,
)

class EstadisticasViewModel(
  movimientoRepository: MovimientoRepository,
  userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

  val uiState: StateFlow<EstadisticasUiState> =
    combine(movimientoRepository.getMovimientos(), userPreferencesRepository.preferences) { movimientos, prefs ->
        val ahora = Calendar.getInstance()

        val inicioHoy = Calendar.getInstance().apply { setToStartOfDay() }
        val inicioSemana =
          Calendar.getInstance().apply {
            setToStartOfDay()
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
          }
        val inicioMes =
          Calendar.getInstance().apply {
            setToStartOfDay()
            set(Calendar.DAY_OF_MONTH, 1)
          }

        val gastos = movimientos.filter { it.tipo == TipoMovimiento.GASTO }

        val totalHoy = gastos.filter { it.fecha >= inicioHoy.timeInMillis }.sumOf { it.monto }
        val totalSemana = gastos.filter { it.fecha >= inicioSemana.timeInMillis }.sumOf { it.monto }
        val totalMes = gastos.filter { it.fecha >= inicioMes.timeInMillis }.sumOf { it.monto }

        val porCategoria =
          gastos
            .groupBy { it.categoria }
            .map { (categoria, items) -> CategoriaResumen(categoria, items.sumOf { it.monto }) }
            .sortedByDescending { it.total }

        val ultimos7 =
          (6 downTo 0).map { offset ->
            val dia =
              Calendar.getInstance().apply {
                setToStartOfDay()
                add(Calendar.DAY_OF_MONTH, -offset)
              }
            val inicio = dia.timeInMillis
            val fin = inicio + 24L * 60 * 60 * 1000

            val ingresosDia =
              movimientos.filter { it.tipo == TipoMovimiento.INGRESO && it.fecha in inicio until fin }.sumOf { it.monto }
            val gastosDia = movimientos.filter { it.tipo == TipoMovimiento.GASTO && it.fecha in inicio until fin }.sumOf { it.monto }
            val etiqueta = DIAS_SEMANA[dia.get(Calendar.DAY_OF_WEEK) - 1]
            DiaResumen(etiqueta = etiqueta, ingresos = ingresosDia, gastos = gastosDia)
          }

        EstadisticasUiState(
          moneda = prefs.moneda,
          totalHoy = totalHoy,
          totalSemana = totalSemana,
          totalMes = totalMes,
          gastosPorCategoria = porCategoria,
          ultimos7Dias = ultimos7,
          cargando = false,
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EstadisticasUiState())
}

private fun Calendar.setToStartOfDay() {
  set(Calendar.HOUR_OF_DAY, 0)
  set(Calendar.MINUTE, 0)
  set(Calendar.SECOND, 0)
  set(Calendar.MILLISECOND, 0)
}

private val DIAS_SEMANA = listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")
