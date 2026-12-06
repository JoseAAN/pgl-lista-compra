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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel principal encargado de gestionar las listas activas, el historial
 * y los recordatorios de artículos pendientes de compras anteriores.
 */
class ListasViewModel(private val repository: ListaCompraRepository) : ViewModel() {

    // FLUJOS DE LISTAS Y ESTADOS REACTIVOS

    val listasActivas: StateFlow<List<ListaCompraEntity>> = repository.listasActivas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val historialListas: StateFlow<List<ListaCompraEntity>> = repository.historialListas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _recordatorioArticulos = MutableStateFlow<List<ArticuloEntity>>(emptyList())
    val recordatorioArticulos: StateFlow<List<ArticuloEntity>> =
        _recordatorioArticulos.asStateFlow()

    // CREACIÓN DE LISTAS

    fun crearLista(
        nombre: String,
        colorIndex: Int,
        iconoIndex: Int,
        estadoInicial: String,
        onListaCreada: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val fechaActual = SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault()).format(Date())
            val nuevaLista = ListaCompraEntity(
                nombre = nombre,
                estado = estadoInicial,
                fecha = fechaActual,
                colorIndex = colorIndex,
                iconoIndex = iconoIndex,
                total = 0.0
            )
            val nuevoId = withContext(Dispatchers.IO) {
                repository.insertarLista(nuevaLista).toInt()
            }

            cargarRecordatoriosPendientes(nuevoId)
            onListaCreada(nuevoId)
        }
    }

    // GESTIÓN DE RECORDATORIOS PENDIENTES

    fun refrescarRecordatoriosPendientes(listaActualId: Int = -1) {
        viewModelScope.launch {
            cargarRecordatoriosPendientes(listaActualId)
        }
    }

    private suspend fun cargarRecordatoriosPendientes(listaActualId: Int) {
        val pendientes = withContext(Dispatchers.IO) {
            repository.obtenerArticulosPendientesAnteriores(listaActualId)
        }
        _recordatorioArticulos.value = pendientes
    }

    fun anadirDesdeRecordatorio(listaId: Int, articuloAnterior: ArticuloEntity) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val copia = articuloAnterior.copy(id = 0, listaId = listaId, comprado = false)
                repository.insertarArticulo(copia)
                repository.descartarArticuloPendiente(articuloAnterior.id)
            }
            _recordatorioArticulos.value =
                _recordatorioArticulos.value.filter { it.id != articuloAnterior.id }
        }
    }

    fun anadirTodosDesdeRecordatorio(listaId: Int) {
        val pendientesActuales = _recordatorioArticulos.value
        if (pendientesActuales.isEmpty()) return

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                pendientesActuales.forEach { articuloAnterior ->
                    val copia = articuloAnterior.copy(id = 0, listaId = listaId, comprado = false)
                    repository.insertarArticulo(copia)
                    repository.descartarArticuloPendiente(articuloAnterior.id)
                }
            }
            _recordatorioArticulos.value = emptyList()
        }
    }

    fun descartarUnRecordatorio(articuloId: Int) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.descartarArticuloPendiente(articuloId)
            }
            _recordatorioArticulos.value =
                _recordatorioArticulos.value.filter { it.id != articuloId }
        }
    }

    fun descartarTodosLosRecordatorios() {
        val pendientesActuales = _recordatorioArticulos.value
        if (pendientesActuales.isEmpty()) return

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                pendientesActuales.forEach { articulo ->
                    repository.descartarArticuloPendiente(articulo.id)
                }
            }
            _recordatorioArticulos.value = emptyList()
        }
    }
}

// Factory para instanciar [ListasViewModel] inyectando el repositorio.
class ListaViewModelFactory(
    private val repository: ListaCompraRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ListasViewModel::class.java)) {
            return ListasViewModel(repository) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida: ${modelClass.name}")
    }
}
