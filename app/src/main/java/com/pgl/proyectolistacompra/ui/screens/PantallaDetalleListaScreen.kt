package com.pgl.proyectolistacompra.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pgl.proyectolistacompra.R
import com.pgl.proyectolistacompra.data.local.ArticuloEntity
import com.pgl.proyectolistacompra.ui.components.DialogoProductosPendientes
import com.pgl.proyectolistacompra.ui.theme.AzulCheckSeleccionado
import com.pgl.proyectolistacompra.ui.theme.BotonNegro
import com.pgl.proyectolistacompra.ui.theme.ColorCategBebida
import com.pgl.proyectolistacompra.ui.theme.ColorCategEmbutido
import com.pgl.proyectolistacompra.ui.theme.ColorCategFrutas
import com.pgl.proyectolistacompra.ui.theme.ColorCategHigiene
import com.pgl.proyectolistacompra.ui.theme.ColorCategLacteos
import com.pgl.proyectolistacompra.ui.theme.FondoBlanco
import com.pgl.proyectolistacompra.ui.theme.GrisClaroChip
import com.pgl.proyectolistacompra.ui.theme.GrisTextoSecundario
import com.pgl.proyectolistacompra.ui.theme.RojoIncompleta
import com.pgl.proyectolistacompra.ui.viewmodel.DetalleListaUiState
import com.pgl.proyectolistacompra.ui.viewmodel.DetalleListaViewModel

/** Pantalla de gestión de listas. Adapta la interfaz en base a 3 estados:
 * -Preparación: Permite editar listas y articulos, sus cantidades y los recordatorios pendientes
 * -Modo Compra: Marcar los productos según los vas adquiriendo en el supermercado
 * -Historial: Consultar y reutilizar listas anteriores
 */
@Composable
fun PantallaDetalleListaScreen(
    listaId: Int,
    viewModel: DetalleListaViewModel,
    recordatoriosPendientes: List<ArticuloEntity>,
    onRefrescarRecordatorios: () -> Unit,
    onAceptarRecordatorio: (ArticuloEntity) -> Unit,
    onDescartarUnRecordatorio: (ArticuloEntity) -> Unit,
    onAnadirTodosRecordatorios: () -> Unit,
    onDescartarTodosRecordatorios: () -> Unit,
    onAnadirArticuloClick: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ESTADOS DE UI Y RECURSOS

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val mensajeErrorNoEncontrada = stringResource(R.string.error_lista_no_encontrada)
    val estadoPendiente = stringResource(R.string.estado_pendiente)
    val estadoFinalizada = stringResource(R.string.estado_finalizada)
    val estadoIncompleta = stringResource(R.string.estado_incompleta)

    // false = Preparando lista | true = Comprando en el supermercado
    var enModoCompra by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoPendientes by rememberSaveable { mutableStateOf(false) }
    var mostrarConfirmacionFinalizar by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoRenombrar by rememberSaveable { mutableStateOf(false) }
    var mostrarConfirmacionEliminar by rememberSaveable { mutableStateOf(false) }
    var nombreEditado by rememberSaveable { mutableStateOf("") }
    var articuloEnEdicion by remember { mutableStateOf<ArticuloEntity?>(null) }

    val msgCompraFinalizada = stringResource(R.string.toast_compra_finalizada)
    val msgArticuloEditado = stringResource(R.string.toast_articulo_editado)
    val msgListaRenombrada = stringResource(R.string.toast_lista_renombrada, nombreEditado.trim())

    LaunchedEffect(listaId) {
        viewModel.cargarDetalleLista(listaId, mensajeErrorNoEncontrada)
        onRefrescarRecordatorios()
    }

    // DIÁLOGOS GLOBALES (RECORDATORIOS Y EDICIÓN DE ARTÍCULO)

    if (mostrarDialogoPendientes && recordatoriosPendientes.isNotEmpty()) {
        DialogoProductosPendientes(
            pendientes = recordatoriosPendientes,
            onAnadirUno = onAceptarRecordatorio,
            onDescartarUno = onDescartarUnRecordatorio,
            onAnadirTodos = {
                onAnadirTodosRecordatorios()
                mostrarDialogoPendientes = false
            },
            onDescartarTodos = {
                onDescartarTodosRecordatorios()
                mostrarDialogoPendientes = false
            },
            onCerrar = { mostrarDialogoPendientes = false }
        )
    }

    articuloEnEdicion?.let { articulo ->
        DialogoEditarArticulo(
            articulo = articulo,
            onGuardar = { articuloActualizado ->
                viewModel.editarArticulo(articuloActualizado)
                Toast.makeText(context, msgArticuloEditado, Toast.LENGTH_SHORT).show()
                articuloEnEdicion = null
            },
            onCancelar = { articuloEnEdicion = null }
        )
    }

    // RENDERIZADO SEGÚN ESTADO DE CARGA

    when (val estado = uiState) {
        is DetalleListaUiState.Cargando -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(FondoBlanco),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = BotonNegro)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.cargando_datos),
                        color = GrisTextoSecundario,
                        fontSize = 16.sp
                    )
                }
            }
        }

        is DetalleListaUiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(FondoBlanco)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = estado.mensajeError,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BotonNegro
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onVolver,
                        colors = ButtonDefaults.buttonColors(containerColor = BotonNegro)
                    ) {
                        Text(text = stringResource(R.string.btn_volver), color = FondoBlanco)
                    }
                }
            }
        }

        is DetalleListaUiState.Exito -> {
            val esSoloLectura = estado.lista.estado != estadoPendiente
            val hayArticulosSinMarcar =
                estado.articuloPorCategoria.values.flatten().any { !it.comprado }

            val msgListaReutilizada =
                stringResource(R.string.toast_lista_reutilizada, estado.lista.nombre)
            val msgConfirmarEliminarLista =
                stringResource(R.string.confirmar_eliminar_lista_msg, estado.lista.nombre)
            val msgListaEliminada =
                stringResource(R.string.toast_lista_eliminada, estado.lista.nombre)

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(FondoBlanco)
            ) {
                // CABECERA SUPERIOR

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_volver),
                            tint = BotonNegro
                        )
                    }

                    // Título editable (en preparación) y etiqueta de fase
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (!esSoloLectura && !enModoCompra) {
                                    Modifier.clickable {
                                        nombreEditado = estado.lista.nombre
                                        mostrarDialogoRenombrar = true
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = estado.lista.nombre,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = BotonNegro
                            )
                            if (!esSoloLectura && !enModoCompra) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.desc_renombrar_lista),
                                    tint = GrisTextoSecundario,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = when {
                                esSoloLectura -> stringResource(R.string.badge_solo_lectura)
                                enModoCompra -> estado.lista.estado
                                else -> stringResource(R.string.titulo_preparar_lista)
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (esSoloLectura) GrisTextoSecundario else AzulCheckSeleccionado
                        )
                    }

                    // Importe total acumulado
                    Text(
                        text = stringResource(R.string.formato_precio, estado.lista.total),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BotonNegro,
                        modifier = Modifier.padding(end = 4.dp)
                    )

                    // Acción de descartar lista (solo disponible durante la preparación)
                    if (!esSoloLectura && !enModoCompra) {
                        IconButton(onClick = { mostrarConfirmacionEliminar = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = stringResource(R.string.desc_eliminar_lista),
                                tint = RojoIncompleta,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // CONTROLES DE FASE

                if (!esSoloLectura) {
                    if (!enModoCompra) {
                        // Fase 1: Preparación (Añadir artículos y avisos de pendientes)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onAnadirArticuloClick,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = BotonNegro
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_anadir_articulo),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BotonNegro
                                )
                            }

                            if (recordatoriosPendientes.isNotEmpty()) {
                                Surface(
                                    onClick = { mostrarDialogoPendientes = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = AzulCheckSeleccionado.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = AzulCheckSeleccionado,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(
                                                R.string.btn_ver_pendientes,
                                                recordatoriosPendientes.size
                                            ),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AzulCheckSeleccionado
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Fase 2: Comprando (Permite volver atrás para añadir o editar productos)
                        OutlinedButton(
                            onClick = { enModoCompra = false },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = BotonNegro
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_editar_articulos),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BotonNegro
                            )
                        }
                    }
                }

                // LISTADO DE ARTÍCULOS AGRUPADOS POR CATEGORÍA

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    estado.articuloPorCategoria.forEach { (categoria, articulos) ->
                        item(key = "cat_$categoria") {
                            CabeceraCategoria(nombreCategoria = categoria)
                        }
                        items(
                            items = articulos,
                            key = { articulo -> articulo.id }
                        ) { articulo ->
                            val msgArticuloEliminado =
                                stringResource(R.string.toast_articulo_eliminado, articulo.nombre)
                            FilaArticuloItem(
                                articulo = articulo,
                                esSoloLectura = esSoloLectura,
                                enModoCompra = enModoCompra,
                                onToggleComprado = { viewModel.toggleArticuloComprado(articulo) },
                                onEditarArticulo = { articuloEnEdicion = articulo },
                                onIncrementarCantidad = {
                                    viewModel.cambiarCantidadArticulo(articulo, 1)
                                },
                                onDecrementarCantidad = {
                                    viewModel.cambiarCantidadArticulo(articulo, -1)
                                },
                                onEliminarArticulo = {
                                    viewModel.eliminarArticulo(articulo)
                                    Toast.makeText(
                                        context,
                                        msgArticuloEliminado,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                            HorizontalDivider(
                                color = Color(0xFFE5E5EA),
                                thickness = 0.8.dp
                            )
                        }
                    }
                }

                // ACCIÓN PRINCIPAL INFERIOR

                if (!esSoloLectura) {
                    if (!enModoCompra) {
                        Button(
                            onClick = { enModoCompra = true },
                            enabled = estado.articuloPorCategoria.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BotonNegro,
                                contentColor = FondoBlanco
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                                .height(54.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_ir_a_comprar),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Button(
                            onClick = { mostrarConfirmacionFinalizar = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BotonNegro,
                                contentColor = FondoBlanco
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                                .height(54.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.btn_finalizar_lista),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    // Botón de reutilización en listas cerradas del historial
                    Button(
                        onClick = {
                            viewModel.reutilizarListaHistorial(
                                estadoPendiente = estadoPendiente,
                                onCompletado = {
                                    Toast.makeText(
                                        context,
                                        msgListaReutilizada,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onVolver()
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BotonNegro,
                            contentColor = FondoBlanco
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .height(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_reutilizar_lista),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // DIÁLOGOS DE CONFIRMACIÓN SOBRE LA LISTA

            if (mostrarDialogoRenombrar) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogoRenombrar = false },
                    containerColor = FondoBlanco,
                    title = {
                        Text(
                            text = stringResource(R.string.titulo_renombrar_lista),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = BotonNegro
                        )
                    },
                    text = {
                        OutlinedTextField(
                            value = nombreEditado,
                            onValueChange = { nombreEditado = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = GrisClaroChip,
                                unfocusedContainerColor = GrisClaroChip,
                                focusedBorderColor = BotonNegro,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = BotonNegro,
                                unfocusedTextColor = BotonNegro
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val nombreLimpio = nombreEditado.trim()
                                if (nombreLimpio.isNotEmpty()) {
                                    viewModel.renombrarLista(nombreLimpio)
                                    Toast.makeText(
                                        context,
                                        msgListaRenombrada,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                mostrarDialogoRenombrar = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BotonNegro)
                        ) {
                            Text(
                                text = stringResource(R.string.btn_hecho),
                                color = FondoBlanco,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarDialogoRenombrar = false }) {
                            Text(
                                text = stringResource(R.string.btn_cancelar),
                                color = BotonNegro,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )
            }

            if (mostrarConfirmacionEliminar) {
                AlertDialog(
                    onDismissRequest = { mostrarConfirmacionEliminar = false },
                    containerColor = FondoBlanco,
                    title = {
                        Text(
                            text = stringResource(R.string.confirmar_eliminar_lista_titulo),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = BotonNegro
                        )
                    },
                    text = {
                        Text(
                            text = msgConfirmarEliminarLista,
                            fontSize = 16.sp,
                            color = BotonNegro
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                mostrarConfirmacionEliminar = false
                                viewModel.eliminarListaActual(
                                    onCompletado = {
                                        Toast.makeText(
                                            context,
                                            msgListaEliminada,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onVolver()
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RojoIncompleta)
                        ) {
                            Text(
                                text = stringResource(R.string.btn_eliminar),
                                color = FondoBlanco,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarConfirmacionEliminar = false }) {
                            Text(
                                text = stringResource(R.string.btn_cancelar),
                                color = BotonNegro,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )
            }

            if (mostrarConfirmacionFinalizar) {
                AlertDialog(
                    onDismissRequest = { mostrarConfirmacionFinalizar = false },
                    containerColor = FondoBlanco,
                    title = {
                        Text(
                            text = stringResource(R.string.confirmar_finalizar_titulo),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = BotonNegro
                        )
                    },
                    text = {
                        Text(
                            text = if (hayArticulosSinMarcar) {
                                stringResource(R.string.confirmar_finalizar_msg_incompleta)
                            } else {
                                stringResource(R.string.confirmar_finalizar_msg_completa)
                            },
                            fontSize = 16.sp,
                            color = BotonNegro
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                mostrarConfirmacionFinalizar = false
                                viewModel.finalizarCompra(
                                    estadoFinalizada = estadoFinalizada,
                                    estadoIncompleta = estadoIncompleta,
                                    onCompletado = {
                                        Toast.makeText(
                                            context,
                                            msgCompraFinalizada,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onVolver()
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BotonNegro)
                        ) {
                            Text(
                                text = stringResource(R.string.btn_confirmar),
                                color = FondoBlanco,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarConfirmacionFinalizar = false }) {
                            Text(
                                text = stringResource(R.string.btn_cancelar),
                                color = BotonNegro,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )
            }
        }
    }
}

// COMPONENTES AUXILIARES PRIVADOS

@Composable
private fun CabeceraCategoria(nombreCategoria: String) {
    val catBebidas = stringResource(R.string.cat_bebidas)
    val catLacteos = stringResource(R.string.cat_lacteos)
    val catFrutas = stringResource(R.string.cat_frutas)
    val catEmbutido = stringResource(R.string.cat_embutido)
    val catHigiene = stringResource(R.string.cat_higiene)

    val colorCategoria = when (nombreCategoria) {
        catBebidas -> ColorCategBebida
        catLacteos -> ColorCategLacteos
        catFrutas -> ColorCategFrutas
        catEmbutido -> ColorCategEmbutido
        catHigiene -> ColorCategHigiene
        else -> BotonNegro
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(colorCategoria)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = nombreCategoria,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colorCategoria
        )
    }
}

@Composable
private fun FilaArticuloItem(
    articulo: ArticuloEntity,
    esSoloLectura: Boolean,
    enModoCompra: Boolean,
    onToggleComprado: () -> Unit,
    onEditarArticulo: () -> Unit,
    onIncrementarCantidad: () -> Unit,
    onDecrementarCantidad: () -> Unit,
    onEliminarArticulo: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!esSoloLectura && enModoCompra) {
                    Modifier.clickable { onToggleComprado() }
                } else {
                    Modifier
                }
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Checkbox circular visible en modo compra y en historial
        if (enModoCompra || esSoloLectura) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (articulo.comprado) AzulCheckSeleccionado else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (articulo.comprado) AzulCheckSeleccionado else GrisTextoSecundario,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (articulo.comprado) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = FondoBlanco,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
        }

        // Nombre y nota del producto (pulsable para editar en preparación)
        Column(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (!esSoloLectura && !enModoCompra) {
                        Modifier.clickable { onEditarArticulo() }
                    } else {
                        Modifier
                    }
                )
        ) {
            Text(
                text = articulo.nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = if (articulo.comprado && (enModoCompra || esSoloLectura)) GrisTextoSecundario else BotonNegro,
                textDecoration = if (articulo.comprado && (enModoCompra || esSoloLectura)) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                }
            )
            if (articulo.nota.isNotBlank()) {
                Text(
                    text = articulo.nota,
                    fontSize = 13.sp,
                    color = GrisTextoSecundario
                )
            }
        }

        // Selector rápido (-/+) en preparación; etiqueta fija (xN) en compra o historial
        if (!esSoloLectura && !enModoCompra) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(GrisClaroChip)
            ) {
                IconButton(
                    onClick = onDecrementarCantidad,
                    enabled = articulo.cantidad > 1,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = stringResource(R.string.desc_restar_cantidad),
                        tint = if (articulo.cantidad > 1) BotonNegro else GrisTextoSecundario,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "${articulo.cantidad}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BotonNegro,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                IconButton(
                    onClick = onIncrementarCantidad,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.desc_sumar_cantidad),
                        tint = BotonNegro,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(GrisClaroChip)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "x${articulo.cantidad}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BotonNegro
                )
            }
        }

        if (articulo.precio > 0.0) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.formato_precio, articulo.precio * articulo.cantidad),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BotonNegro
            )
        }

        // Botón de eliminación individual (solo en preparación)
        if (!esSoloLectura && !enModoCompra) {
            Spacer(modifier = Modifier.width(2.dp))
            IconButton(onClick = onEliminarArticulo) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.btn_descartar_item),
                    tint = RojoIncompleta
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoEditarArticulo(
    articulo: ArticuloEntity,
    onGuardar: (ArticuloEntity) -> Unit,
    onCancelar: () -> Unit
) {
    val categorias = listOf(
        stringResource(R.string.cat_bebidas),
        stringResource(R.string.cat_lacteos),
        stringResource(R.string.cat_frutas),
        stringResource(R.string.cat_embutido),
        stringResource(R.string.cat_higiene),
        stringResource(R.string.cat_otros)
    )

    var nombre by rememberSaveable(articulo.id) { mutableStateOf(articulo.nombre) }
    var categoriaSeleccionada by rememberSaveable(articulo.id) { mutableStateOf(articulo.categoria) }
    var cantidadTexto by rememberSaveable(articulo.id) { mutableStateOf(articulo.cantidad.toString()) }
    var precioTexto by rememberSaveable(articulo.id) {
        mutableStateOf(if (articulo.precio > 0.0) articulo.precio.toString() else "")
    }
    var nota by rememberSaveable(articulo.id) { mutableStateOf(articulo.nota) }

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = FondoBlanco,
        title = {
            Text(
                text = stringResource(R.string.titulo_editar_articulo),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = BotonNegro
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(stringResource(R.string.label_nombre_articulo)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categorias.forEach { cat ->
                        val seleccionada = categoriaSeleccionada == cat
                        FilterChip(
                            selected = seleccionada,
                            onClick = { categoriaSeleccionada = cat },
                            label = {
                                Text(
                                    text = cat,
                                    fontSize = 13.sp,
                                    fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BotonNegro,
                                selectedLabelColor = FondoBlanco,
                                containerColor = GrisClaroChip,
                                labelColor = BotonNegro
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = cantidadTexto,
                        onValueChange = { nuevo ->
                            if (nuevo.length <= 3 && nuevo.all { it.isDigit() }) {
                                cantidadTexto = nuevo
                            }
                        },
                        label = { Text(stringResource(R.string.label_cantidad)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = precioTexto,
                        onValueChange = { precioTexto = sanitizarPrecio(it) },
                        label = { Text(stringResource(R.string.label_precio)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it },
                    label = { Text(stringResource(R.string.label_nota)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nombreLimpio = nombre.trim()
                    if (nombreLimpio.isNotEmpty()) {
                        val cantidadFinal = (cantidadTexto.toIntOrNull() ?: 1).coerceAtLeast(1)
                        val precioFinal = precioTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onGuardar(
                            articulo.copy(
                                nombre = nombreLimpio,
                                categoria = categoriaSeleccionada,
                                cantidad = cantidadFinal,
                                precio = precioFinal,
                                nota = nota.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BotonNegro)
            ) {
                Text(
                    text = stringResource(R.string.btn_hecho),
                    color = FondoBlanco,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text(
                    text = stringResource(R.string.btn_cancelar),
                    color = BotonNegro,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}