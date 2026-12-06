package com.pgl.proyectolistacompra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ListaCompraEntity::class, ArticuloEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun listaCompraDao(): ListaCompraDao

    companion object {
        //Garantiza que los cambios en INSTANCE sean visibles entre distintos hilos
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Patrón Singleton para evitar que se abran múltiples instancias de la BD
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lista_compra_room.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}