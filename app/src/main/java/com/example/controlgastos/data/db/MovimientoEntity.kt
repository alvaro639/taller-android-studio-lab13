package com.example.controlgastos.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TipoMovimiento {
  INGRESO,
  GASTO,
}

@Entity(tableName = "movimientos")
data class MovimientoEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val tipo: TipoMovimiento,
  val monto: Double,
  val categoria: String,
  /** Fecha en formato epoch millis (UTC) */
  val fecha: Long,
  val descripcion: String,
)
