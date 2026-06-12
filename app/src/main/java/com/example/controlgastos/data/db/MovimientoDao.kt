package com.example.controlgastos.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

  @Query("SELECT * FROM movimientos ORDER BY fecha DESC")
  fun getAll(): Flow<List<MovimientoEntity>>

  @Query("SELECT * FROM movimientos WHERE id = :id")
  suspend fun getById(id: Long): MovimientoEntity?

  @Query(
    "SELECT * FROM movimientos WHERE " +
      "(:categoria IS NULL OR categoria = :categoria) AND " +
      "(:desde IS NULL OR fecha >= :desde) AND " +
      "(:hasta IS NULL OR fecha <= :hasta) " +
      "ORDER BY fecha DESC"
  )
  fun getFiltrados(categoria: String?, desde: Long?, hasta: Long?): Flow<List<MovimientoEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(movimiento: MovimientoEntity): Long

  @Update suspend fun update(movimiento: MovimientoEntity)

  @Delete suspend fun delete(movimiento: MovimientoEntity)

  @Query("SELECT DISTINCT categoria FROM movimientos ORDER BY categoria ASC")
  fun getCategorias(): Flow<List<String>>
}
