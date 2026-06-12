package com.example.controlgastos.util

import java.text.SimpleDateFormat
import java.util.Locale

fun formatMonto(monto: Double, moneda: String): String = "$moneda ${String.format(Locale.getDefault(), "%.2f", monto)}"

private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
private val dateTimeFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

fun formatFecha(epochMillis: Long): String = dateFormatter.format(epochMillis)

fun formatHora(epochMillis: Long): String = timeFormatter.format(epochMillis)

fun formatFechaHora(epochMillis: Long): String = dateTimeFormatter.format(epochMillis)
