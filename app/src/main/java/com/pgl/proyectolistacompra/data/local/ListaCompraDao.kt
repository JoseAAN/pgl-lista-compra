package com.pgl.proyectolistacompra.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ListaCompraDao {
    // OPERACIONES SOBRE LISTAS

    @Query("SELECT * FROM listas_compra WHERE estado = 'Pendiente' ORDER BY id DESC")
    fun obtenerListasActivas(): Flow<List<ListaCompraEntity>>

    @Query("SELECT * FROM listas_compra WHERE estado != 'Pendiente' ORDER BY id DESC")
    fun obtenerHistorialListas(): Flow<List<ListaCompraEntity>>

    @Query("SELECT * FROM listas_compra WHERE id = :id")
    suspend fun obtenerListaPorId(id: Int): ListaCompraEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarLista(lista: ListaCompraEntity): Long

    @Update
    suspend fun actualizarLista(lista: ListaCompraEntity)

    @Query("DELETE FROM articulos WHERE listaId = :listaId")
    suspend fun eliminarArticulosDeLista(listaId: Int)

    @Delete
    suspend fun eliminarLista(lista: ListaCompraEntity)

    // OPERACIONES SOBRE ARTICULOS

    @Query("SELECT * FROM articulos WHERE listaId = :listaId ORDER BY categoria ASC")
    fun obtenerArticulosDeLista(listaId: Int): Flow<List<ArticuloEntity>>

    // Recupera artículos no adquiridos de listas cerradas para mostrarlos como recordatorios
    @Query(
        """
            SELECT a.* FROM articulos a 
            INNER JOIN listas_compra l ON a.listaId = l.id
            WHERE a.comprado = 0 
            AND l.estado != 'Pendiente'
            AND a.listaId != :listaActualId
            """
    )
    suspend fun obtenerArticulosPendientesAnteriores(listaActualId: Int): List<ArticuloEntity>

    @Query("SELECT DISTINCT nombre FROM articulos ORDER BY nombre ASC")
    fun obtenerNombresArticulosGuardados(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarArticulo(articulo: ArticuloEntity)

    @Update
    suspend fun actualizarArticulo(articulo: ArticuloEntity)

    @Query("UPDATE articulos SET comprado = 1 WHERE id = :articuloId")
    suspend fun descartarPendientePorId(articuloId: Int)

    @Delete
    suspend fun eliminarArticulo(articulo: ArticuloEntity)
}