package com.example.controlgastos.ui.historial

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.controlgastos.data.AppContainer
import com.example.controlgastos.data.db.MovimientoEntity
import com.example.controlgastos.ui.dashboard.MovimientoRow

@Composable
fun HistorialScreen(
  appContainer: AppContainer,
  onMovimientoClick: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val viewModel: HistorialViewModel =
    viewModel { HistorialViewModel(appContainer.movimientoRepository, appContainer.userPreferencesRepository) }
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  HistorialContent(
    state = state,
    onCategoriaFiltro = viewModel::setCategoriaFiltro,
    onLimpiarFiltros = viewModel::limpiarFiltros,
    onMovimientoClick = onMovimientoClick,
    modifier = modifier,
  )
}

@Composable
internal fun HistorialContent(
  state: HistorialUiState,
  onCategoriaFiltro: (String?) -> Unit,
  onLimpiarFiltros: () -> Unit,
  onMovimientoClick: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Text(text = "Historial de movimientos", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(12.dp))

    FiltroCategoria(
      categorias = state.categoriasDisponibles,
      seleccionada = state.filtro.categoria,
      onSeleccionar = onCategoriaFiltro,
    )

    if (state.filtro.activo) {
      Spacer(modifier = Modifier.height(4.dp))
      TextButton(onClick = onLimpiarFiltros) { Text("Limpiar filtros") }
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (state.cargando) {
      Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
      }
    } else if (state.movimientos.isEmpty()) {
      Text(
        text = "No se encontraron movimientos para los filtros seleccionados.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      LazyColumn(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp)) {
        items(state.movimientos, key = { it.id }) { movimiento ->
          MovimientoRowClickable(movimiento = movimiento, moneda = state.moneda, onClick = { onMovimientoClick(movimiento.id) })
          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }
  }
}

@Composable
private fun MovimientoRowClickable(movimiento: MovimientoEntity, moneda: String, onClick: () -> Unit) {
  MovimientoRow(movimiento = movimiento, moneda = moneda, modifier = Modifier.fillMaxWidth().clickable(onClick = onClick))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltroCategoria(categorias: List<String>, seleccionada: String?, onSeleccionar: (String?) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  Row(verticalAlignment = Alignment.CenterVertically) {
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = Modifier.fillMaxWidth()) {
      OutlinedTextField(
        value = seleccionada ?: "Todas las categorías",
        onValueChange = {},
        readOnly = true,
        label = { Text("Filtrar por categoría") },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
      )
      ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        DropdownMenuItem(
          text = { Text("Todas las categorías") },
          onClick = {
            onSeleccionar(null)
            expanded = false
          },
        )
        categorias.forEach { categoria ->
          DropdownMenuItem(
            text = { Text(categoria) },
            onClick = {
              onSeleccionar(categoria)
              expanded = false
            },
          )
        }
      }
    }
  }
}
