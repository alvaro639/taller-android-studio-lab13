package com.example.controlgastos.ui.estadisticas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.controlgastos.data.AppContainer
import com.example.controlgastos.util.formatMonto

@Composable
fun EstadisticasScreen(appContainer: AppContainer, modifier: Modifier = Modifier) {
  val viewModel: EstadisticasViewModel =
    viewModel { EstadisticasViewModel(appContainer.movimientoRepository, appContainer.userPreferencesRepository) }
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  EstadisticasContent(state = state, modifier = modifier)
}

@Composable
internal fun EstadisticasContent(state: EstadisticasUiState, modifier: Modifier = Modifier) {
  Column(modifier = modifier.fillMaxSize()) {
    Text(text = "Estadísticas", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(16.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ResumenChip(titulo = "Hoy", monto = state.totalHoy, moneda = state.moneda, modifier = Modifier.weight(1f))
      ResumenChip(titulo = "Esta semana", monto = state.totalSemana, moneda = state.moneda, modifier = Modifier.weight(1f))
      ResumenChip(titulo = "Este mes", monto = state.totalMes, moneda = state.moneda, modifier = Modifier.weight(1f))
    }

    Spacer(modifier = Modifier.height(24.dp))
    Text(text = "Movimientos por día (últimos 7 días)", style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))
    GraficoBarras(dias = state.ultimos7Dias)

    Spacer(modifier = Modifier.height(24.dp))
    Text(text = "Gastos por categoría", style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))

    if (state.gastosPorCategoria.isEmpty()) {
      Text(
        text = "No hay gastos registrados todavía.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      val maxTotal = state.gastosPorCategoria.maxOf { it.total }
      state.gastosPorCategoria.forEach { resumen ->
        CategoriaBarra(resumen = resumen, maxTotal = maxTotal, moneda = state.moneda)
        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun ResumenChip(titulo: String, monto: Double, moneda: String, modifier: Modifier = Modifier) {
  Card(modifier = modifier) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(text = titulo, style = MaterialTheme.typography.labelMedium)
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = formatMonto(monto, moneda), style = MaterialTheme.typography.titleMedium)
    }
  }
}

@Composable
private fun GraficoBarras(dias: List<DiaResumen>) {
  val maxValor = (dias.maxOfOrNull { maxOf(it.ingresos, it.gastos) } ?: 0.0).let { if (it <= 0.0) 1.0 else it }
  val colorIngreso = Color(0xFF2E7D32)
  val colorGasto = Color(0xFFC62828)

  Column {
    Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
      val barAreaWidth = size.width / dias.size
      val barWidth = barAreaWidth / 3f

      dias.forEachIndexed { index, dia ->
        val baseX = index * barAreaWidth
        val ingresoHeight = (dia.ingresos / maxValor).toFloat() * size.height
        val gastoHeight = (dia.gastos / maxValor).toFloat() * size.height

        drawRect(
          color = colorIngreso,
          topLeft = Offset(baseX + barWidth * 0.3f, size.height - ingresoHeight),
          size = Size(barWidth, ingresoHeight),
        )
        drawRect(
          color = colorGasto,
          topLeft = Offset(baseX + barWidth * 1.5f, size.height - gastoHeight),
          size = Size(barWidth, gastoHeight),
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth()) {
      dias.forEach { dia ->
        Text(
          text = dia.etiqueta,
          style = MaterialTheme.typography.labelSmall,
          modifier = Modifier.weight(1f),
          textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      LeyendaColor(color = colorIngreso, texto = "Ingresos")
      Spacer(modifier = Modifier.width(16.dp))
      LeyendaColor(color = colorGasto, texto = "Gastos")
    }
  }
}

@Composable
private fun LeyendaColor(color: Color, texto: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Canvas(modifier = Modifier.height(12.dp).width(12.dp)) { drawRect(color = color, size = size) }
    Spacer(modifier = Modifier.width(4.dp))
    Text(text = texto, style = MaterialTheme.typography.labelSmall)
  }
}

@Composable
private fun CategoriaBarra(resumen: CategoriaResumen, maxTotal: Double, moneda: String) {
  Column {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(text = resumen.categoria, style = MaterialTheme.typography.bodyMedium)
      Text(text = formatMonto(resumen.total, moneda), style = MaterialTheme.typography.bodyMedium)
    }
    Spacer(modifier = Modifier.height(4.dp))
    val fraction = if (maxTotal > 0) (resumen.total / maxTotal).toFloat() else 0f
    Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
      drawRect(color = Color(0xFFC62828).copy(alpha = 0.25f), size = size)
      drawRect(color = Color(0xFFC62828), size = Size(size.width * fraction, size.height))
    }
  }
}
