package com.pgl.proyectolistacompra

import android.app.Application
import com.pgl.proyectolistacompra.data.local.AppDatabase
import com.pgl.proyectolistacompra.data.repository.ListaCompraRepository

class ListaCompraApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { ListaCompraRepository(database.listaCompraDao()) }
}