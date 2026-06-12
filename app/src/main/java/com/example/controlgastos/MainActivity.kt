package com.example.controlgastos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.controlgastos.data.AppContainer
import com.example.controlgastos.theme.ControlGastosTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val appContainer = AppContainer(applicationContext)

    setContent { ControlGastosApp(appContainer = appContainer) }
  }
}

@Composable
fun ControlGastosApp(appContainer: AppContainer) {
  val preferences by appContainer.userPreferencesRepository.preferences.collectAsState(initial = null)
  val sistemaOscuro = isSystemInDarkTheme()
  val modoOscuro = preferences?.modoOscuro ?: sistemaOscuro

  ControlGastosTheme(darkTheme = modoOscuro) { MainNavigation(appContainer = appContainer) }
}
