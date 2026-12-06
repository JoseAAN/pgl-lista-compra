package com.pgl.proyectolistacompra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listas_compra")
data class ListaCompraEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val estado: String, //Estados: "Pendiente", "Finalizada" o "Incompleta"
    val fecha: String,
    val colorIndex: Int = 0, // Indice de la paleta de colores de la tarjeta
    val iconoIndex: Int = 0, // Indice del catálogo de iconos de la lista
    val total: Double = 0.0
)