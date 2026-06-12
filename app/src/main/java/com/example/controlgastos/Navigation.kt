package com.example.controlgastos

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.controlgastos.data.AppContainer
import com.example.controlgastos.ui.dashboard.DashboardScreen
import com.example.controlgastos.ui.estadisticas.EstadisticasScreen
import com.example.controlgastos.ui.historial.HistorialScreen
import com.example.controlgastos.ui.registrar.RegistrarMovimientoScreen
import com.example.controlgastos.ui.settings.SettingsScreen

private data class BottomTab(val key: NavKey, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val bottomTabs =
  listOf(
    BottomTab(Dashboard, "Inicio", Icons.Filled.Home),
    BottomTab(Historial, "Historial", Icons.Filled.History),
    BottomTab(Estadisticas, "Estadísticas", Icons.Filled.BarChart),
    BottomTab(Configuracion, "Ajustes", Icons.Filled.Settings),
  )

@Composable
fun MainNavigation(appContainer: AppContainer) {
  val backStack = rememberNavBackStack(Dashboard)
  var selectedTab by remember { mutableStateOf<NavKey>(Dashboard) }

  Scaffold(
    bottomBar = {
      // La barra inferior solo se muestra en las pantallas principales (no en Registrar Movimiento)
      val top = backStack.lastOrNull()
      if (top !is RegistrarMovimiento) {
        NavigationBar {
          bottomTabs.forEach { tab ->
            NavigationBarItem(
              selected = top == tab.key,
              onClick = {
                if (top != tab.key) {
                  backStack.clear()
                  backStack.add(tab.key)
                  selectedTab = tab.key
                }
              },
              icon = { Icon(tab.icon, contentDescription = tab.label) },
              label = { Text(tab.label) },
            )
          }
        }
      }
    },
    floatingActionButton = {
      val top = backStack.lastOrNull()
      if (top !is RegistrarMovimiento) {
        FloatingActionButton(onClick = { backStack.add(RegistrarMovimiento(null)) }) {
          Icon(Icons.Filled.Add, contentDescription = "Registrar movimiento")
        }
      }
    },
  ) { paddingValues ->
    NavDisplay(
      backStack = backStack,
      onBack = { backStack.removeLastOrNull() },
      entryProvider =
        entryProvider {
          entry<Dashboard> {
            DashboardScreen(appContainer = appContainer, modifier = Modifier.safeDrawingPadding().padding(paddingValues).padding(16.dp))
          }
          entry<Historial> {
            HistorialScreen(
              appContainer = appContainer,
              onMovimientoClick = { id -> backStack.add(RegistrarMovimiento(id)) },
              modifier = Modifier.safeDrawingPadding().padding(paddingValues).padding(16.dp),
            )
          }
          entry<Estadisticas> {
            EstadisticasScreen(appContainer = appContainer, modifier = Modifier.safeDrawingPadding().padding(paddingValues).padding(16.dp))
          }
          entry<Configuracion> {
            SettingsScreen(appContainer = appContainer, modifier = Modifier.safeDrawingPadding().padding(paddingValues).padding(16.dp))
          }
          entry<RegistrarMovimiento> { key ->
            RegistrarMovimientoScreen(
              appContainer = appContainer,
              movimientoId = key.movimientoId,
              onGuardado = { backStack.removeLastOrNull() },
              onEliminado = { backStack.removeLastOrNull() },
              onCancelar = { backStack.removeLastOrNull() },
              modifier = Modifier.safeDrawingPadding().padding(paddingValues).padding(16.dp),
            )
          }
        },
    )
  }
}
