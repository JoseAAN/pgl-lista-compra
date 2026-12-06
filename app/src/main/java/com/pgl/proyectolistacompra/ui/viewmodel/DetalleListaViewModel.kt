package com.pgl.proyectolistacompra.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pgl.proyectolistacompra.data.local.ArticuloEntity
import com.pgl.proyectolistacompra.data.local.ListaCompraEntity
import com.pgl.proyectolistacompra.data.repository.ListaCompraRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Representa los posibles estados de la pantalla de detalle de una lista.

sealed interface DetalleListaUiState {
    object Cargando : DetalleListaUiState
    data class Exito(
        val lista: ListaCompraEntity,
        val articuloPorCategoria: Map<String, List<ArticuloEntity>>
    ) : DetalleListaUiState

    data class Error(val mensajeError: String) : DetalleListaUiState
}

/**
 * ViewModel encargado de gestionar el ciclo de vida completo de una lista individual:
 * carga reactiva, edición de artículos, modo compra, cierre, reutilización y borrado.
 */
class DetalleListaViewModel(private val repository: ListaCompraRepository) : ViewModel() {

    // ESTADOS Y FLUJOS REACTIVOS

    private val _uiState = MutableStateFlow<DetalleListaUiState>(DetalleListaUiState.Cargando)
    val uiState: StateFlow<DetalleListaUiState> = _uiState.asStateFlow()

    val nombresGuardados: StateFlow<List<String>> = repository.nombresGuardados.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // CARGA Y OBSERVACIÓN DE LA LISTA

    fun cargarDetalleLista(listaId: Int, mensajeNoEncontrado: String) {
        viewModelScope.launch {
            _uiState.value = DetalleListaUiState.Cargando
            val listaInicial = withContext(Dispatchers.IO) {
                repository.obtenerListaPorId(listaId)
            }

            if (listaInicial == null) {
                _uiState.value = DetalleListaUiState.Error(mensajeNoEncontrado)
                return@launch
            }

            repository.obtenerArticulosDeLista(listaId).collectLatest { articulos ->
                val agrupados = articulos.groupBy { it.categoria }
                val totalCalculado = articulos.sumOf { it.precio * it.cantidad }

                // Conserva cambios recientes en la cabecera (como un renombrado) al recalcular el total
                val listaBase = (_uiState.value as? DetalleListaUiState.Exito)?.lista ?: listaInicial
                val listaActualizada = listaBase.copy(total = totalCalculado)

                if (listaBase.total != totalCalculado) {
                    repository.actualizarLista(listaActualizada)
                }

                _uiState.value = DetalleListaUiState.Exito(
                    lista = listaActualizada,
                    articuloPorCategoria = agrupados
                )
            }
        }
    }

    // OPERACIONES SOBRE ARTÍCULOS

    fun toggleArticuloComprado(articulo: ArticuloEntity) {
        viewModelScope.launch {
            repository.actualizarArticulo(articulo.copy(comprado = !articulo.comprado))
        }
    }

    fun cambiarCantidadArticulo(articulo: ArticuloEntity, delta: Int) {
        val nuevaCantidad = articulo.cantidad + delta
        if (nuevaCantidad >= 1) {
            viewModelScope.launch {
                repository.actualizarArticulo(articulo.copy(cantidad = nuevaCantidad))
            }
        }
    }

    fun agregarArticulo(
        listaId: Int,
        nombre: String,
        categoria: String,
        cantidad: Int,
        precio: Double,
        nota: String,
        imagenUri: String? = null
    ) {
        viewModelScope.launch {
            val nuevo = ArticuloEntity(
                listaId = listaId,
                nombre = nombre,
                categoria = categoria,
                cantidad = cantidad,
                precio = precio,
                nota = nota,
                imagenUri = imagenUri,
                comprado = false
            )
            repository.insertarArticulo(nuevo)
        }
    }

    fun editarArticulo(articuloEditado: ArticuloEntity) {
        viewModelScope.launch {
            repository.actualizarArticulo(articuloEditado)
        }
    }

    fun eliminarArticulo(articulo: ArticuloEntity) {
        viewModelScope.launch {
            repository.eliminarArticulo(articulo)
        }
    }

    // OPERACIONES SOBRE LA LISTA

    fun renombrarLista(nuevoNombre: String) {
        val nombreLimpio = nuevoNombre.trim()
        val estadoActual = _uiState.value
        if (nombreLimpio.isNotEmpty() && estadoActual is DetalleListaUiState.Exito) {
            val listaActualizada = estadoActual.lista.copy(nombre = nombreLimpio)
            viewModelScope.launch {
                repository.actualizarLista(listaActualizada)
                _uiState.value = estadoActual.copy(lista = listaActualizada)
            }
        }
    }

    fun finalizarCompra(
        estadoFinalizada: String,
        estadoIncompleta: String,
        onCompletado: () -> Unit
    ) {
        val estadoActual = _uiState.value
        if (estadoActual is DetalleListaUiState.Exito) {
            viewModelScope.launch {
                val todosArticulos = estadoActual.articuloPorCategoria.values.flatten()
                val nuevoEstado = if (todosArticulos.any { !it.comprado }) {
                    estadoIncompleta
                } else {
                    estadoFinalizada
                }
                repository.actualizarLista(estadoActual.lista.copy(estado = nuevoEstado))
                onCompletado()
            }
        }
    }

    fun reutilizarListaHistorial(
        estadoPendiente: String,
        onCompletado: () -> Unit
    ) {
        val estadoActual = _uiState.value
        if (estadoActual is DetalleListaUiState.Exito) {
            val fechaActual = SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault()).format(Date())
            val listaOriginal = estadoActual.lista
            val articulosOriginales = estadoActual.articuloPorCategoria.values.flatten()

            viewModelScope.launch {
                val nuevaLista = listaOriginal.copy(
                    id = 0,
                    estado = estadoPendiente,
                    fecha = fechaActual
                )
                val nuevoListaId = repository.insertarLista(nuevaLista).toInt()

                articulosOriginales.forEach { articulo ->
                    repository.insertarArticulo(
                        articulo.copy(
                            id = 0,
                            listaId = nuevoListaId,
                            comprado = false
                        )
                    )
                }
                onCompletado()
            }
        }
    }

    fun eliminarListaActual(onCompletado: () -> Unit) {
        val estadoActual = _uiState.value
        if (estadoActual is DetalleListaUiState.Exito) {
            viewModelScope.launch {
                repository.eliminarLista(estadoActual.lista)
                onCompletado()
            }
        }
    }
}

// Factory para instanciar [DetalleListaViewModel] inyectando el repositorio.
class DetalleListaViewModelFactory(
    private val repository: ListaCompraRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetalleListaViewModel::class.java)) {
            return DetalleListaViewModel(repository) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida: ${modelClass.name}")
    }
}