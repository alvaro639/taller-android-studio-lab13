package com.example.controlgastos

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Dashboard : NavKey

@Serializable data object Historial : NavKey

@Serializable data object Estadisticas : NavKey

@Serializable data object Configuracion : NavKey

@Serializable data class RegistrarMovimiento(val movimientoId: Long? = null) : NavKey
