package com.example.controlgastos.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
  @TypeConverter
  fun tipoToString(tipo: TipoMovimiento): String = tipo.name

  @TypeConverter
  fun stringToTipo(value: String): TipoMovimiento = TipoMovimiento.valueOf(value)
}

@Database(entities = [MovimientoEntity::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class ControlGastosDatabase : RoomDatabase() {
  abstract fun movimientoDao(): MovimientoDao

  companion object {
    @Volatile private var INSTANCE: ControlGastosDatabase? = null

    fun getInstance(context: Context): ControlGastosDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                ControlGastosDatabase::class.java,
                "controlgastos.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
