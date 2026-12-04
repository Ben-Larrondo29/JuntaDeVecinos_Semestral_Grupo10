package com.example.juntavecinos.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.juntavecinos.dao.AdminDao
import com.example.juntavecinos.dao.AvisoDao
import com.example.juntavecinos.dao.MovimientoDao
import com.example.juntavecinos.dao.ReservaDao
import com.example.juntavecinos.dao.VecinoDao

@Database(
    entities = [
        Vecino::class,
        Reserva::class,
        Movimiento::class,
        Administrador::class,
        Aviso::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vecinoDao(): VecinoDao
    abstract fun reservaDao(): ReservaDao
    abstract fun movimientoDao(): MovimientoDao
    abstract fun adminDao(): AdminDao
    abstract fun avisoDao(): AvisoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "junta_vecinos_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}