package com.example.controlgastos.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.controlgastos.data.AppContainer
import com.example.controlgastos.data.db.MovimientoEntity
import com.example.controlgastos.data.db.TipoMovimiento
import com.example.controlgastos.util.formatFecha
import com.example.controlgastos.util.formatMonto

@Composable
fun DashboardScreen(appContainer: AppContainer, modifier: Modifier = Modifier) {
  val viewModel: DashboardViewModel =
    viewModel {
      DashboardViewModel(appContainer.movimientoRepository, appContainer.userPreferencesRepository)
    }
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  DashboardContent(state = state, modifier = modifier)
}

@Composable
internal fun DashboardContent(state: DashboardUiState, modifier: Modifier = Modifier) {
  if (state.cargando) {
    Column(
      modifier = modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      CircularProgressIndicator()
    }
    return
  }

  LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
    item {
      Text(text = "Resumen financiero", style = MaterialTheme.typography.headlineMedium)
      Spacer(modifier = Modifier.height(16.dp))
    }

    item {
      Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(text = "Saldo actual", style = MaterialTheme.typography.labelLarge)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = formatMonto(state.saldo, state.moneda),
            style = MaterialTheme.typography.displaySmall,
            color = if (state.saldo >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }

    item {
      Row(modifier = Modifier.fillMaxWidth()) {
        ResumenCard(
          titulo = "Ingresos",
          monto = state.totalIngresos,
          moneda = state.moneda,
          icon = Icons.Filled.ArrowUpward,
          color = Color(0xFF2E7D32),
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.height(0.dp))
        Spacer(modifier = Modifier.width(12.dp))
        ResumenCard(
          titulo = "Gastos",
          monto = state.totalGastos,
          moneda = state.moneda,
          icon = Icons.Filled.ArrowDownward,
          color = Color(0xFFC62828),
          modifier = Modifier.weight(1f),
        )
      }
      Spacer(modifier = Modifier.height(20.dp))
    }

    item {
      Text(text = "Últimos movimientos", style = MaterialTheme.typography.titleMedium)
      Spacer(modifier = Modifier.height(8.dp))
    }

    if (state.ultimosMovimientos.isEmpty()) {
      item {
        Text(
          text = "Aún no hay movimientos registrados.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      items(state.ultimosMovimientos, key = { it.id }) { movimiento ->
        MovimientoRow(movimiento = movimiento, moneda = state.moneda)
        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun ResumenCard(
  titulo: String,
  monto: Double,
  moneda: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = color)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = titulo, style = MaterialTheme.typography.labelLarge)
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = formatMonto(monto, moneda), style = MaterialTheme.typography.titleLarge, color = color)
    }
  }
}

@Composable
internal fun MovimientoRow(movimiento: MovimientoEntity, moneda: String, modifier: Modifier = Modifier) {
  Card(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.padding(12.dp).fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(text = movimiento.categoria, style = MaterialTheme.typography.bodyLarge)
        if (movimiento.descripcion.isNotBlank()) {
          Text(
            text = movimiento.descripcion,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = formatFecha(movimiento.fecha),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      val esIngreso = movimiento.tipo == TipoMovimiento.INGRESO
      val signo = if (esIngreso) "+" else "-"
      Text(
        text = "$signo ${formatMonto(movimiento.monto, moneda)}",
        style = MaterialTheme.typography.titleMedium,
        color = if (esIngreso) Color(0xFF2E7D32) else Color(0xFFC62828),
      )
    }
  }
}
