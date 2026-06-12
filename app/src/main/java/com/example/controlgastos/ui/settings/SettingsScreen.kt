package com.example.controlgastos.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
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
import com.example.controlgastos.data.preferences.MONEDAS_DISPONIBLES
import com.example.controlgastos.data.preferences.UserPreferences

@Composable
fun SettingsScreen(appContainer: AppContainer, modifier: Modifier = Modifier) {
  val viewModel: SettingsViewModel = viewModel { SettingsViewModel(appContainer.userPreferencesRepository) }
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  SettingsContent(
    state = state,
    onMonedaChange = viewModel::setMoneda,
    onModoOscuroChange = viewModel::setModoOscuro,
    modifier = modifier,
  )
}

@Composable
internal fun SettingsContent(
  state: UserPreferences,
  onMonedaChange: (String) -> Unit,
  onModoOscuroChange: (Boolean?) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(text = "Configuración", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(20.dp))

    Text(text = "Moneda", style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))
    MonedaSelector(monedaActual = state.moneda, onMonedaChange = onMonedaChange)

    Spacer(modifier = Modifier.height(24.dp))
    Text(text = "Tema de la aplicación", style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))

    ThemeOption(label = "Seguir el sistema", seleccionado = state.modoOscuro == null, onClick = { onModoOscuroChange(null) })
    ThemeOption(label = "Modo claro", seleccionado = state.modoOscuro == false, onClick = { onModoOscuroChange(false) })
    ThemeOption(label = "Modo oscuro", seleccionado = state.modoOscuro == true, onClick = { onModoOscuroChange(true) })
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonedaSelector(monedaActual: String, onMonedaChange: (String) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = monedaActual,
      onValueChange = {},
      readOnly = true,
      label = { Text("Moneda") },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      MONEDAS_DISPONIBLES.forEach { moneda ->
        DropdownMenuItem(
          text = { Text(moneda) },
          onClick = {
            onMonedaChange(moneda)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
private fun ThemeOption(label: String, seleccionado: Boolean, onClick: () -> Unit) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    RadioButton(selected = seleccionado, onClick = onClick)
    Text(text = label)
  }
}
