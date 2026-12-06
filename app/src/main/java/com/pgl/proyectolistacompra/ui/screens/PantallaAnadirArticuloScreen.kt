package com.pgl.proyectolistacompra.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pgl.proyectolistacompra.R
import com.pgl.proyectolistacompra.ui.theme.BotonNegro
import com.pgl.proyectolistacompra.ui.theme.FondoBlanco
import com.pgl.proyectolistacompra.ui.theme.GrisClaroChip
import com.pgl.proyectolistacompra.ui.theme.GrisTextoSecundario
import com.pgl.proyectolistacompra.ui.theme.MoradoCabeceraArticulo
import com.pgl.proyectolistacompra.ui.viewmodel.DetalleListaViewModel

// Pantalla de formulario para añadir articulos a la lista.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaAnadirArticuloScreen(
    listaId: Int,
    viewModel: DetalleListaViewModel,
    onCancelar: () -> Unit,
    onArticuloGuardado: () -> Unit = {},
    onVozClick: () -> Unit = {},
    onFotoClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val nombresGuardados by viewModel.nombresGuardados.collectAsStateWithLifecycle()

    val categorias = listOf(
        stringResource(R.string.cat_bebidas),
        stringResource(R.string.cat_lacteos),
        stringResource(R.string.cat_frutas),
        stringResource(R.string.cat_embutido),
        stringResource(R.string.cat_higiene),
        stringResource(R.string.cat_otros)
    )

    // ESTADOS DEL FORMULARIO

    var nombre by rememberSaveable { mutableStateOf("") }
    var categoriaSeleccionada by rememberSaveable { mutableStateOf(categorias[0]) }
    var cantidadTexto by rememberSaveable { mutableStateOf("1") }
    var precioTexto by rememberSaveable { mutableStateOf("") }
    var nota by rememberSaveable { mutableStateOf("")}

    val context = LocalContext.current
    val nombreLimpio = nombre.trim()
    val cantidadFinal = (cantidadTexto.toIntOrNull() ?: 1).coerceAtLeast(1)
    val msgArticuloAnadido = stringResource(
        R.string.toast_articulo_anadido,
        nombreLimpio,
        cantidadFinal
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoBlanco)
            .verticalScroll(rememberScrollState())
    ) {
        // CABECERA MORADA: NOMBRE DEL ARTÍCULO

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MoradoCabeceraArticulo,
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.label_nombre_articulo),
                color = FondoBlanco.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_nombre_articulo),
                            color = GrisTextoSecundario
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = FondoBlanco,
                        unfocusedContainerColor = FondoBlanco,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = BotonNegro,
                        unfocusedTextColor = BotonNegro
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onFotoClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(FondoBlanco.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = stringResource(R.string.desc_hacer_foto),
                        tint = FondoBlanco
                    )
                }
            }
        }

        // CUERPO DEL FORMULARIO

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Chips de sugerencias rápidas basadas en el historial de artículos
            if (nombresGuardados.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    nombresGuardados.take(6).forEach { sugerencia ->
                        Surface(
                            shape = CircleShape,
                            color = GrisClaroChip,
                            modifier = Modifier.clickable { nombre = sugerencia }
                        ) {
                            Text(
                                text = sugerencia,
                                fontSize = 14.sp,
                                color = BotonNegro,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Selector de categoría
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categorias.forEach { cat ->
                    val seleccionada = categoriaSeleccionada == cat
                    FilterChip(
                        selected = seleccionada,
                        onClick = { categoriaSeleccionada = cat },
                        label = {
                            Text(
                                text = cat,
                                fontSize = 15.sp,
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

            // Selector de cantidad (botones - / + y teclado numérico)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_cantidad),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BotonNegro
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val cantidadActual = cantidadTexto.toIntOrNull() ?: 1

                    IconButton(
                        onClick = {
                            if (cantidadActual > 1) {
                                cantidadTexto = (cantidadActual - 1).toString()
                            }
                        },
                        enabled = cantidadActual > 1,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GrisClaroChip)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = stringResource(R.string.desc_restar_cantidad),
                            tint = if (cantidadActual > 1) BotonNegro else GrisTextoSecundario
                        )
                    }

                    OutlinedTextField(
                        value = cantidadTexto,
                        onValueChange = { nuevoTexto ->
                            if (nuevoTexto.length <= 3 && nuevoTexto.all { it.isDigit() }) {
                                cantidadTexto = nuevoTexto
                            }
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BotonNegro,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = GrisClaroChip,
                            unfocusedContainerColor = GrisClaroChip,
                            focusedBorderColor = BotonNegro,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.width(76.dp)
                    )

                    IconButton(
                        onClick = { cantidadTexto = (cantidadActual + 1).toString() },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GrisClaroChip)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.desc_sumar_cantidad),
                            tint = BotonNegro
                        )
                    }
                }
            }

            // Campo opcional de precio unitario
            OutlinedTextField(
                value = precioTexto,
                onValueChange = { precioTexto = sanitizarPrecio(it) },
                label = { Text(text = stringResource(R.string.label_precio)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nota,
                onValueChange = { nota = it },
                label = { Text(text = stringResource(R.string.label_nota)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // BOTONES DE ACCIÓN INFERIORES

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancelar,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text(
                        text = stringResource(R.string.btn_cancelar),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BotonNegro
                    )
                }

                Button(
                    onClick = {
                        if (nombreLimpio.isNotEmpty()) {
                            val precioDouble = precioTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
                            viewModel.agregarArticulo(
                                listaId = listaId,
                                nombre = nombreLimpio,
                                categoria = categoriaSeleccionada,
                                cantidad = cantidadFinal,
                                precio = precioDouble,
                                nota = nota.trim()
                            )
                            Toast.makeText(context, msgArticuloAnadido, Toast.LENGTH_SHORT).show()

                            // Limpia los campos para permitir añadir varios productos seguidos
                            nombre = ""
                            cantidadTexto = "1"
                            precioTexto = ""
                            nota =""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BotonNegro,
                        contentColor = FondoBlanco
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text(
                        text = stringResource(R.string.btn_hecho),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Filtra la entrada de precio permitiendo únicamente dígitos y un único separador decimal
 * (punto o coma) con un máximo de dos cifras decimales.
 */
internal fun sanitizarPrecio(nuevoTexto: String): String {
    val conPunto = nuevoTexto.replace(',', '.')
    val resultado = StringBuilder()
    var puntoUsado = false
    var decimales = 0

    for (c in conPunto) {
        if (c.isDigit()) {
            if (puntoUsado) {
                if (decimales < 2) {
                    resultado.append(c)
                    decimales++
                }
            } else if (resultado.length < 6) {
                resultado.append(c)
            }
        } else if (c == '.' && !puntoUsado) {
            if (resultado.isEmpty()) resultado.append('0')
            resultado.append('.')
            puntoUsado = true
        }
    }
    return resultado.toString()
}