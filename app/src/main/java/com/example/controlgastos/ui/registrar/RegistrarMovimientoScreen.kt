package com.example.controlgastos.ui.registrar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.controlgastos.data.AppContainer
import com.example.controlgastos.data.db.TipoMovimiento
import com.example.controlgastos.util.formatFecha
import java.util.Calendar

@Composable
fun RegistrarMovimientoScreen(
  appContainer: AppContainer,
  movimientoId: Long?,
  onGuardado: () -> Unit,
  onEliminado: () -> Unit,
  onCancelar: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val viewModel: RegistrarMovimientoViewModel =
    viewModel { RegistrarMovimientoViewModel(appContainer.movimientoRepository) }
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(movimientoId) { movimientoId?.let { viewModel.cargarMovimiento(it) } }
  LaunchedEffect(state.guardado) { if (state.guardado) onGuardado() }
  LaunchedEffect(state.eliminado) { if (state.eliminado) onEliminado() }

  RegistrarMovimientoContent(
    state = state,
    onTipoChange = viewModel::onTipoChange,
    onMontoChange = viewModel::onMontoChange,
    onCategoriaChange = viewModel::onCategoriaChange,
    onFechaChange = viewModel::onFechaChange,
    onDescripcionChange = viewModel::onDescripcionChange,
    onGuardar = viewModel::guardar,
    onEliminar = viewModel::eliminar,
    onCancelar = onCancelar,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RegistrarMovimientoContent(
  state: RegistrarMovimientoUiState,
  onTipoChange: (TipoMovimiento) -> Unit,
  onMontoChange: (String) -> Unit,
  onCategoriaChange: (String) -> Unit,
  onFechaChange: (Long) -> Unit,
  onDescripcionChange: (String) -> Unit,
  onGuardar: () -> Unit,
  onEliminar: () -> Unit,
  onCancelar: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var mostrarDialogoEliminar by remember { mutableStateOf(false) }
  var categoriaExpanded by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
    Text(
      text = if (state.esEdicion) "Editar movimiento" else "Registrar movimiento",
      style = MaterialTheme.typography.headlineMedium,
    )
    Spacer(modifier = Modifier.height(16.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = state.tipo == TipoMovimiento.GASTO,
        onClick = { onTipoChange(TipoMovimiento.GASTO) },
        label = { Text("Gasto") },
      )
      FilterChip(
        selected = state.tipo == TipoMovimiento.INGRESO,
        onClick = { onTipoChange(TipoMovimiento.INGRESO) },
        label = { Text("Ingreso") },
      )
    }
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
      value = state.monto,
      onValueChange = onMontoChange,
      label = { Text("Monto") },
      isError = state.errorMonto,
      supportingText = { if (state.errorMonto) Text("Ingresa un monto válido mayor a 0") },
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(12.dp))

    ExposedDropdownMenuBox(
      expanded = categoriaExpanded,
      onExpandedChange = { categoriaExpanded = it },
    ) {
      OutlinedTextField(
        value = state.categoria,
        onValueChange = {},
        readOnly = true,
        label = { Text("Categoría") },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoriaExpanded) },
        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
      )
      ExposedDropdownMenu(expanded = categoriaExpanded, onDismissRequest = { categoriaExpanded = false }) {
        state.categoriasDisponibles.forEach { categoria ->
          DropdownMenuItem(
            text = { Text(categoria) },
            onClick = {
              onCategoriaChange(categoria)
              categoriaExpanded = false
            },
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(12.dp))

    val calendar = remember(state.fecha) { Calendar.getInstance().apply { timeInMillis = state.fecha } }
    OutlinedButton(onClick = { /* selector de fecha simple: avanza un día como demo */ }, modifier = Modifier.fillMaxWidth()) {
      Text("Fecha: ${formatFecha(state.fecha)}")
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(
        onClick = {
          calendar.add(Calendar.DAY_OF_MONTH, -1)
          onFechaChange(calendar.timeInMillis)
        },
        modifier = Modifier.weight(1f),
      ) {
        Text("Día anterior")
      }
      OutlinedButton(
        onClick = {
          calendar.add(Calendar.DAY_OF_MONTH, 1)
          onFechaChange(calendar.timeInMillis)
        },
        modifier = Modifier.weight(1f),
      ) {
        Text("Día siguiente")
      }
    }
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
      value = state.descripcion,
      onValueChange = onDescripcionChange,
      label = { Text("Descripción (opcional)") },
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(24.dp))

    Button(onClick = onGuardar, modifier = Modifier.fillMaxWidth()) {
      Text(if (state.esEdicion) "Guardar cambios" else "Guardar movimiento")
    }
    Spacer(modifier = Modifier.height(8.dp))

    if (state.esEdicion) {
      OutlinedButton(
        onClick = { mostrarDialogoEliminar = true },
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Eliminar movimiento")
      }
      Spacer(modifier = Modifier.height(8.dp))
    }

    TextButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
  }

  if (mostrarDialogoEliminar) {
    AlertDialog(
      onDismissRequest = { mostrarDialogoEliminar = false },
      title = { Text("Eliminar movimiento") },
      text = { Text("¿Seguro que deseas eliminar este movimiento? Esta acción no se puede deshacer.") },
      confirmButton = {
        TextButton(
          onClick = {
            mostrarDialogoEliminar = false
            onEliminar()
          }
        ) {
          Text("Eliminar")
        }
      },
      dismissButton = { TextButton(onClick = { mostrarDialogoEliminar = false }) { Text("Cancelar") } },
    )
  }
}

/**
 * `menuAnchor()` solo existe en la API de ExposedDropdownMenuBoxScope; este helper evita
 * problemas de scope cuando se compone fuera de ese contexto directo.
 */
private fun Modifier.menuAnchorCompat(): Modifier = this
