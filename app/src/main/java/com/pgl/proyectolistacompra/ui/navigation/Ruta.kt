package com.pgl.proyectolistacompra.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.ui.graphics.vector.ImageVector
import com.pgl.proyectolistacompra.R

/**
 * Define las rutas tipadas de navegación de la aplicación, asociando cada destino
 * con su identificador, recurso de texto e icono representativo.
 */
sealed class Ruta(
    val path: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    // DESTINOS PRINCIPALES (SIN PARÁMETROS)

    object Listas : Ruta("listas", R.string.tab_listas, Icons.AutoMirrored.Filled.List)
    object Historial : Ruta("historial", R.string.tab_historial, Icons.Default.History)
    object CrearLista : Ruta("crear_lista", R.string.btn_crear_lista, Icons.Default.Add)

    // DESTINOS DINÁMICOS (CON PARÁMETRO listaId)

    object DetalleLista : Ruta(
        path = "detalle/{listaId}",
        labelRes = R.string.titulo_detalle_lista,
        icon = Icons.AutoMirrored.Filled.List
    ) {
        fun crearRuta(listaId: Int) = "detalle/$listaId"
    }

    object AnadirArticulo : Ruta(
        path = "anadir_articulo/{listaId}",
        labelRes = R.string.titulo_anadir_articulo,
        icon = Icons.Default.Add
    ) {
        fun crearRuta(listaId: Int) = "anadir_articulo/$listaId"
    }
}