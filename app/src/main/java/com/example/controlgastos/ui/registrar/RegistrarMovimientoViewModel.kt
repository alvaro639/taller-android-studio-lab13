package com.example.controlgastos.ui.registrar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.controlgastos.data.db.MovimientoEntity
import com.example.controlgastos.data.db.TipoMovimiento
import com.example.controlgastos.data.repository.MovimientoRepository
import com.example.controlgastos.data.repository.categoriasPorTipo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegistrarMovimientoUiState(
  val id: Long? = null,
  val tipo: TipoMovimiento = TipoMovimiento.GASTO,
  val monto: String = "",
  val categoria: String = categoriasPorTipo(TipoMovimiento.GASTO).first(),
  val fecha: Long = System.currentTimeMillis(),
  val descripcion: String = "",
  val categoriasDisponibles: List<String> = categoriasPorTipo(TipoMovimiento.GASTO),
  val errorMonto: Boolean = false,
  val guardado: Boolean = false,
  val eliminado: Boolean = false,
) {
  val esEdicion: Boolean
    get() = id != null
}

class RegistrarMovimientoViewModel(private val repository: MovimientoRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(RegistrarMovimientoUiState())
  val uiState: StateFlow<RegistrarMovimientoUiState> = _uiState.asStateFlow()

  fun cargarMovimiento(id: Long) {
    viewModelScope.launch {
      val movimiento = repository.getMovimiento(id) ?: return@launch
      _uiState.value =
        RegistrarMovimientoUiState(
          id = movimiento.id,
          tipo = movimiento.tipo,
          monto = movimiento.monto.toString(),
          categoria = movimiento.categoria,
          fecha = movimiento.fecha,
          descripcion = movimiento.descripcion,
          categoriasDisponibles = categoriasPorTipo(movimiento.tipo),
        )
    }
  }

  fun onTipoChange(tipo: TipoMovimiento) {
    val categorias = categoriasPorTipo(tipo)
    _uiState.value =
      _uiState.value.copy(
        tipo = tipo,
        categoriasDisponibles = categorias,
        categoria = if (_uiState.value.categoria in categorias) _uiState.value.categoria else categorias.first(),
      )
  }

  fun onMontoChange(monto: String) {
    _uiState.value = _uiState.value.copy(monto = monto, errorMonto = false)
  }

  fun onCategoriaChange(categoria: String) {
    _uiState.value = _uiState.value.copy(categoria = categoria)
  }

  fun onFechaChange(fechaMillis: Long) {
    _uiState.value = _uiState.value.copy(fecha = fechaMillis)
  }

  fun onDescripcionChange(descripcion: String) {
    _uiState.value = _uiState.value.copy(descripcion = descripcion)
  }

  fun guardar() {
    val state = _uiState.value
    val montoDouble = state.monto.replace(",", ".").toDoubleOrNull()
    if (montoDouble == null || montoDouble <= 0.0) {
      _uiState.value = state.copy(errorMonto = true)
      return
    }
    viewModelScope.launch {
      repository.guardar(
        MovimientoEntity(
          id = state.id ?: 0,
          tipo = state.tipo,
          monto = montoDouble,
          categoria = state.categoria,
          fecha = state.fecha,
          descripcion = state.descripcion.trim(),
        )
      )
      _uiState.value = state.copy(guardado = true)
    }
  }

  fun eliminar() {
    val state = _uiState.value
    val id = state.id ?: return
    viewModelScope.launch {
      repository.eliminar(
        MovimientoEntity(
          id = id,
          tipo = state.tipo,
          monto = state.monto.toDoubleOrNull() ?: 0.0,
          categoria = state.categoria,
          fecha = state.fecha,
          descripcion = state.descripcion,
        )
      )
      _uiState.value = state.copy(eliminado = true)
    }
  }
}
