package com.pgl.proyectolistacompra.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pgl.proyectolistacompra.R
import com.pgl.proyectolistacompra.data.local.ArticuloEntity
import com.pgl.proyectolistacompra.ui.theme.AzulCheckSeleccionado
import com.pgl.proyectolistacompra.ui.theme.BotonNegro
import com.pgl.proyectolistacompra.ui.theme.FondoBlanco
import com.pgl.proyectolistacompra.ui.theme.RojoIncompleta

// Dialogo emergente para recuperar o descartar artículos no comprados en listass anteriores
@Composable
fun DialogoProductosPendientes(
    pendientes: List<ArticuloEntity>,
    onAnadirUno: (ArticuloEntity) -> Unit,
    onDescartarUno: (ArticuloEntity) -> Unit,
    onAnadirTodos: () -> Unit,
    onDescartarTodos: () -> Unit,
    onCerrar: () -> Unit
) {
    // Estados para las confirmaciones de acciones masivas
    var mostrarConfirmacionAnadirTodos by remember { mutableStateOf(false) }
    var mostrarConfirmacionDescartarTodos by remember { mutableStateOf(false) }

    // --- DIÁLOGOS SECUNDARIOS DE CONFIRMACIÓN ---

    if (mostrarConfirmacionAnadirTodos) {
        DialogoConfirmacionAccion(
            titulo = stringResource(R.string.confirmar_anadir_todos_titulo),
            mensaje = stringResource(R.string.confirmar_anadir_todos_msg),
            colorConfirmar = BotonNegro,
            onConfirmar = {
                mostrarConfirmacionAnadirTodos = false
                onAnadirTodos()
            },
            onCancelar = { mostrarConfirmacionAnadirTodos = false }
        )
    }

    if (mostrarConfirmacionDescartarTodos) {
        DialogoConfirmacionAccion(
            titulo = stringResource(R.string.confirmar_descartar_todos_titulo),
            mensaje = stringResource(R.string.confirmar_descartar_todos_msg),
            colorConfirmar = RojoIncompleta,
            onConfirmar = {
                mostrarConfirmacionDescartarTodos = false
                onDescartarTodos()
            },
            onCancelar = { mostrarConfirmacionDescartarTodos = false }
        )
    }

    // DIÁLOGO PRINCIPAL DE RECORDATORIOS

    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = FondoBlanco,
        title = {
            Text(
                text = stringResource(R.string.titulo_recordatorio),
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = BotonNegro
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pendientes.forEach { articulo ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = articulo.nombre,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BotonNegro
                            )
                            Text(
                                text = "${articulo.categoria} · x${articulo.cantidad}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }

                        IconButton(onClick = { onAnadirUno(articulo) }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.btn_anadir_articulo),
                                tint = AzulCheckSeleccionado
                            )
                        }

                        IconButton(onClick = { onDescartarUno(articulo) }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.btn_descartar_item),
                                tint = RojoIncompleta
                            )
                        }
                    }
                    HorizontalDivider(color = Color(0xFFE5E5EA))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Acciones masivas sobre todos los artículos pendientes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { mostrarConfirmacionDescartarTodos = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.btn_descartar_todos),
                            color = RojoIncompleta,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = { mostrarConfirmacionAnadirTodos = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BotonNegro),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.btn_anadir_todos),
                            color = FondoBlanco,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) {
                Text(
                    text = stringResource(R.string.btn_hecho),
                    color = BotonNegro,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun DialogoConfirmacionAccion(
    titulo: String,
    mensaje: String,
    colorConfirmar: Color,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = FondoBlanco,
        title = {
            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                color = BotonNegro
            )
        },
        text = {
            Text(
                text = mensaje,
                color = BotonNegro
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = colorConfirmar)
            ) {
                Text(stringResource(R.string.btn_confirmar), color = FondoBlanco)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text(stringResource(R.string.btn_cancelar), color = BotonNegro)
            }
        }
    )
}