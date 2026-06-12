package com.example.controlgastos.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.controlgastos.data.preferences.UserPreferences
import com.example.controlgastos.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: UserPreferencesRepository) : ViewModel() {

  val uiState: StateFlow<UserPreferences> =
    repository.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

  fun setMoneda(moneda: String) {
    viewModelScope.launch { repository.setMoneda(moneda) }
  }

  fun setModoOscuro(activado: Boolean?) {
    viewModelScope.launch { repository.setModoOscuro(activado) }
  }
}
