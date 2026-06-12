package com.example.controlgastos.data.repository

import com.example.controlgastos.data.db.MovimientoDao
import com.example.controlgastos.data.db.MovimientoEntity
import com.example.controlgastos.data.db.TipoMovimiento
import kotlinx.coroutines.flow.Flow

interface MovimientoRepository {
  fun getMovimientos(): Flow<List<MovimientoEntity>>

  fun getMovimientosFiltrados(categoria: String?, desde: Long?, hasta: Long?): Flow<List<MovimientoEntity>>

  fun getCategorias(): Flow<List<String>>

  suspend fun getMovimiento(id: Long): MovimientoEntity?

  suspend fun guardar(movimiento: MovimientoEntity): Long

  suspend fun actualizar(movimiento: MovimientoEntity)

  suspend fun eliminar(movimiento: MovimientoEntity)
}

class DefaultMovimientoRepository(private val dao: MovimientoDao) : MovimientoRepository {

  override fun getMovimientos(): Flow<List<MovimientoEntity>> = dao.getAll()

  override fun getMovimientosFiltrados(
    categoria: String?,
    desde: Long?,
    hasta: Long?,
  ): Flow<List<MovimientoEntity>> = dao.getFiltrados(categoria, desde, hasta)

  override fun getCategorias(): Flow<List<String>> = dao.getCategorias()

  override suspend fun getMovimiento(id: Long): MovimientoEntity? = dao.getById(id)

  override suspend fun guardar(movimiento: MovimientoEntity): Long = dao.upsert(movimiento)

  override suspend fun actualizar(movimiento: MovimientoEntity) = dao.update(movimiento)

  override suspend fun eliminar(movimiento: MovimientoEntity) = dao.delete(movimiento)
}

/** Categorías por defecto sugeridas, usadas cuando aún no hay movimientos registrados. */
val CATEGORIAS_DEFAULT_GASTO =
  listOf("Alimentación", "Transporte", "Vivienda", "Entretenimiento", "Salud", "Educación", "Otros")

val CATEGORIAS_DEFAULT_INGRESO = listOf("Sueldo", "Freelance", "Inversiones", "Regalo", "Otros")

fun categoriasPorTipo(tipo: TipoMovimiento): List<String> =
  if (tipo == TipoMovimiento.INGRESO) CATEGORIAS_DEFAULT_INGRESO else CATEGORIAS_DEFAULT_GASTO
