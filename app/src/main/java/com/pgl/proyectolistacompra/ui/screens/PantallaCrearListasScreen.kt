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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pgl.proyectolistacompra.R
import com.pgl.proyectolistacompra.ui.theme.BotonNegro
import com.pgl.proyectolistacompra.ui.theme.FondoBlanco
import com.pgl.proyectolistacompra.ui.theme.GrisClaroChip
import com.pgl.proyectolistacompra.ui.theme.GrisTextoSecundario
import com.pgl.proyectolistacompra.ui.theme.ListaIconosDisponibles
import com.pgl.proyectolistacompra.ui.theme.PaletaColoresLista
import com.pgl.proyectolistacompra.ui.viewmodel.ListasViewModel

// Pantalla para crear nuevas listas, personalizando nombre, color de la tarjeta e icono.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaCrearListasScreen(
    viewModel: ListasViewModel,
    onCancelar: () -> Unit,
    onListaCreada: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // ESTADOS Y RECURSOS

    var nombreLista by rememberSaveable { mutableStateOf("") }
    var colorSeleccionado by rememberSaveable { mutableIntStateOf(0) }
    var iconoSeleccionado by rememberSaveable { mutableIntStateOf(0) }

    val context = LocalContext.current
    val nombrePorDefecto = stringResource(R.string.hint_nueva_lista)
    val nombreFinal = nombreLista.trim().ifBlank { nombrePorDefecto }
    val msgListaCreada = stringResource(R.string.toast_lista_creada, nombreFinal)
    val estadoInicial = stringResource(R.string.estado_pendiente)

    val colorActual = PaletaColoresLista.getOrElse(colorSeleccionado) { PaletaColoresLista[0] }
    val iconoActual = ListaIconosDisponibles.getOrElse(iconoSeleccionado) { ListaIconosDisponibles[0] }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoBlanco)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.titulo_crear_lista),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = BotonNegro
        )

        Spacer(modifier = Modifier.height(20.dp))

        // VISTA PREVIA Y NOMBRE DE LA LISTA

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(colorActual),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconoActual,
                contentDescription = nombreFinal,
                tint = FondoBlanco,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = nombreLista,
            onValueChange = { nombreLista = it },
            placeholder = {
                Text(
                    text = nombrePorDefecto,
                    fontSize = 18.sp,
                    color = GrisTextoSecundario
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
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

        Spacer(modifier = Modifier.height(24.dp))

        // SELECTOR DE COLOR

        Text(
            text = stringResource(R.string.label_color),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = BotonNegro,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PaletaColoresLista.forEachIndexed { index, color ->
                val estaSeleccionado = index == colorSeleccionado
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(color)
                        .then(
                            if (estaSeleccionado) {
                                Modifier.border(3.dp, BotonNegro, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .clickable { colorSeleccionado = index },
                    contentAlignment = Alignment.Center
                ) {
                    if (estaSeleccionado) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = FondoBlanco,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SELECTOR DE ICONO

        Text(
            text = stringResource(R.string.label_icono),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = BotonNegro,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ListaIconosDisponibles.forEachIndexed { index, icono ->
                val estaSeleccionado = index == iconoSeleccionado
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (estaSeleccionado) colorActual else GrisClaroChip)
                        .clickable { iconoSeleccionado = index },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        tint = if (estaSeleccionado) FondoBlanco else BotonNegro,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // BOTONES DE ACCIÓN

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
                    viewModel.crearLista(
                        nombre = nombreFinal,
                        colorIndex = colorSeleccionado,
                        iconoIndex = iconoSeleccionado,
                        estadoInicial = estadoInicial,
                        onListaCreada = { nuevoId ->
                            Toast.makeText(context, msgListaCreada, Toast.LENGTH_SHORT).show()
                            onListaCreada(nuevoId)
                        }
                    )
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