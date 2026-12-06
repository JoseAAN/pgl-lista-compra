package com.pgl.proyectolistacompra.data.repository

import com.pgl.proyectolistacompra.data.local.ArticuloEntity
import com.pgl.proyectolistacompra.data.local.ListaCompraDao
import com.pgl.proyectolistacompra.data.local.ListaCompraEntity
import kotlinx.coroutines.flow.Flow

// Repositorio que conecta los Viewmodels con la BD local Room.
class ListaCompraRepository(private val dao: ListaCompraDao) {

    // Flujos

    val listasActivas: Flow<List<ListaCompraEntity>> = dao.obtenerListasActivas()
    val historialListas: Flow<List<ListaCompraEntity>> = dao.obtenerHistorialListas()
    val nombresGuardados: Flow<List<String>> = dao.obtenerNombresArticulosGuardados()

    // OPERACIONES SOBRE LISTAS

    suspend fun obtenerListaPorId(id: Int): ListaCompraEntity? {
        return dao.obtenerListaPorId(id)
    }

    suspend fun insertarLista(lista: ListaCompraEntity): Long {
        return dao.insertarLista(lista)
    }

    suspend fun actualizarLista(lista: ListaCompraEntity) {
        dao.actualizarLista(lista)
    }

    suspend fun eliminarLista(lista: ListaCompraEntity) {
        dao.eliminarArticulosDeLista(lista.id)
        dao.eliminarLista(lista)
    }

    // OPERACIONES SOBRE ARTÍCULOS

    fun obtenerArticulosDeLista(listaId: Int): Flow<List<ArticuloEntity>> {
        return dao.obtenerArticulosDeLista(listaId)
    }

    suspend fun obtenerArticulosPendientesAnteriores(listaActualId: Int): List<ArticuloEntity> {
        return dao.obtenerArticulosPendientesAnteriores(listaActualId)
    }

    suspend fun descartarArticuloPendiente(articuloId: Int) {
        dao.descartarPendientePorId(articuloId)
    }

    suspend fun insertarArticulo(articulo: ArticuloEntity) {
        dao.insertarArticulo(articulo)
    }

    suspend fun actualizarArticulo(articulo: ArticuloEntity) {
        dao.actualizarArticulo(articulo)
    }

    suspend fun eliminarArticulo(articulo: ArticuloEntity) {
        dao.eliminarArticulo(articulo)
    }
}