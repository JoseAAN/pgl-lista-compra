package com.pgl.proyectolistacompra.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
//Relación 1:N con ListaCompraEntity. Si se elimina una lista se borran en cascada sus articulos
@Entity(
    tableName = "articulos",
    foreignKeys = [
        ForeignKey(
            entity = ListaCompraEntity::class,
            parentColumns = ["id"],
            childColumns = ["listaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["listaId"])]
)
data class ArticuloEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val listaId: Int,
    val nombre: String,
    val categoria: String,
    val cantidad: Int = 1,
    val precio: Double = 0.0,
    val nota: String = "",
    val imagenUri: String? = null, //Ruta de la imagen (POR IMPLEMETAR)
    val comprado: Boolean = false // Para añadir al recordatorio en caso de que quede en false al finalizar una lista
)

