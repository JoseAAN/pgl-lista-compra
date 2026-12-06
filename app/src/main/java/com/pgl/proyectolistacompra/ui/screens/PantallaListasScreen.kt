package com.pgl.proyectolistacompra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pgl.proyectolistacompra.R
import com.pgl.proyectolistacompra.data.local.ListaCompraEntity
import com.pgl.proyectolistacompra.ui.navigation.Ruta
import com.pgl.proyectolistacompra.ui.theme.AmarilloPendiente
import com.pgl.proyectolistacompra.ui.theme.BotonNegro
import com.pgl.proyectolistacompra.ui.theme.FondoBlanco
import com.pgl.proyectolistacompra.ui.theme.GrisTextoSecundario
import com.pgl.proyectolistacompra.ui.theme.ListaIconosDisponibles
import com.pgl.proyectolistacompra.ui.theme.NaranjaIconoCesta
import com.pgl.proyectolistacompra.ui.theme.PaletaColoresLista
import com.pgl.proyectolistacompra.ui.theme.RojoIncompleta
import com.pgl.proyectolistacompra.ui.viewmodel.ListasViewModel

// Pantalla principal que muestra el listado de compras activas o el historial de compras
@Composable
fun PantallaListasScreen(
    viewModel: ListasViewModel,
    esHistorial: Boolean,
    onNavegarTab: (String) -> Unit,
    onListaClick: (Int) -> Unit,
    onCrearListaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listas by if (esHistorial) {
        viewModel.historialListas.collectAsStateWithLifecycle()
    } else {
        viewModel.listasActivas.collectAsStateWithLifecycle()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoBlanco)
    ) {
        // PESTAÑAS SUPERIORES (LISTAS / HISTORIAL)

        BarraNavSuperior(
            tabActiva = if (esHistorial) Ruta.Historial.path else Ruta.Listas.path,
            onTabSelected = onNavegarTab
        )

        Spacer(modifier = Modifier.height(8.dp))

        // CONTENIDO PRINCIPAL (ESTADO VACÍO O LISTADO)

        if (listas.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.lista_vacia),
                    style = MaterialTheme.typography.titleMedium,
                    color = GrisTextoSecundario,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(
                    items = listas,
                    key = { lista -> lista.id }
                ) { lista ->
                    ItemListaCompraCard(
                        lista = lista,
                        onClick = { onListaClick(lista.id) }
                    )
                    HorizontalDivider(
                        color = Color(0xFFE5E5EA),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(start = 68.dp)
                    )
                }
            }
        }

        // BOTÓN DE CREACIÓN (SOLO EN LISTAS ACTIVAS)

        if (!esHistorial) {
            Button(
                onClick = onCrearListaClick,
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
                    text = stringResource(R.string.btn_crear_listas),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// COMPONENTES AUXILIARES

@Composable
fun BarraNavSuperior(
    tabActiva: String,
    onTabSelected: (String) -> Unit
) {
    val tabs = listOf(
        Ruta.Listas,
        Ruta.Historial
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { ruta ->
            val seleccionada = tabActiva == ruta.path
            Surface(
                shape = CircleShape,
                color = if (seleccionada) BotonNegro else Color.Transparent,
                modifier = Modifier.clickable { onTabSelected(ruta.path) }
            ) {
                Text(
                    text = stringResource(ruta.labelRes),
                    color = if (seleccionada) FondoBlanco else BotonNegro,
                    fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ItemListaCompraCard(
    lista: ListaCompraEntity,
    onClick: () -> Unit
) {
    val colorCirculo = PaletaColoresLista.getOrElse(lista.colorIndex) { NaranjaIconoCesta }
    val iconoVector =
        ListaIconosDisponibles.getOrElse(lista.iconoIndex) { ListaIconosDisponibles[0] }

    val textoIncompleto = stringResource(R.string.estado_incompleta)
    val textoFinalizado = stringResource(R.string.estado_finalizada)

    val colorEstado = when (lista.estado) {
        textoIncompleto -> RojoIncompleta
        textoFinalizado -> Color(0xFF34C759)
        else -> AmarilloPendiente
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(colorCirculo),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconoVector,
                contentDescription = lista.nombre,
                tint = FondoBlanco,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = lista.nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = BotonNegro
            )

            Text(
                text = lista.estado,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colorEstado
            )

            Text(
                text = lista.fecha,
                fontSize = 13.sp,
                color = GrisTextoSecundario
            )
        }

        Text(
            text = stringResource(R.string.formato_precio, lista.total),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = BotonNegro
        )
    }
}