package com.pgl.proyectolistacompra.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pgl.proyectolistacompra.ListaCompraApplication
import com.pgl.proyectolistacompra.R
import com.pgl.proyectolistacompra.ui.screens.PantallaAnadirArticuloScreen
import com.pgl.proyectolistacompra.ui.screens.PantallaCrearListasScreen
import com.pgl.proyectolistacompra.ui.screens.PantallaDetalleListaScreen
import com.pgl.proyectolistacompra.ui.screens.PantallaListasScreen
import com.pgl.proyectolistacompra.ui.theme.FondoBlanco
import com.pgl.proyectolistacompra.ui.viewmodel.DetalleListaViewModel
import com.pgl.proyectolistacompra.ui.viewmodel.DetalleListaViewModelFactory
import com.pgl.proyectolistacompra.ui.viewmodel.ListasViewModel
import kotlinx.coroutines.launch

// Contenedor principal de la aplicación. Gestiona el menu lateral, la barra superior y el grafo de navegación entre pantallas
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListaCompraMainScreen(listasViewModel: ListasViewModel) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    // Factory compartida para instanciar DetalleListaViewModel en las pantallas de detalle
    val context = LocalContext.current
    val detalleViewModelFactory = remember(context) {
        val app = context.applicationContext as ListaCompraApplication
        DetalleListaViewModelFactory(app.repository)
    }

    val opcionesMenu = listOf(
        Ruta.Listas,
        Ruta.Historial,
        Ruta.CrearLista
    )

    // MENÚ LATERAL DESPLEGABLE

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = FondoBlanco) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                opcionesMenu.forEach { opcion ->
                    val etiqueta = stringResource(opcion.labelRes)
                    NavigationDrawerItem(
                        icon = { Icon(opcion.icon, contentDescription = etiqueta) },
                        label = { Text(text = etiqueta) },
                        selected = rutaActual == opcion.path,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            if (rutaActual != opcion.path) {
                                navController.navigate(opcion.path) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        // ESTRUCTURA BASE Y GRAFO DE NAVEGACIÓN

        Scaffold(
            containerColor = FondoBlanco,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.tab_listas),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(R.string.menu_abrir)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = FondoBlanco
                    )
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Ruta.Listas.path,
                modifier = Modifier.padding(innerPadding)
            ) {
                // Pantallas principales: Listas activas e Historial
                composable(Ruta.Listas.path) {
                    PantallaListasScreen(
                        viewModel = listasViewModel,
                        esHistorial = false,
                        onNavegarTab = { rutaDestino ->
                            if (rutaDestino != Ruta.Listas.path) {
                                navController.navigate(rutaDestino) { launchSingleTop = true }
                            }
                        },
                        onListaClick = { listaId ->
                            navController.navigate(Ruta.DetalleLista.crearRuta(listaId))
                        },
                        onCrearListaClick = {
                            navController.navigate(Ruta.CrearLista.path)
                        }
                    )
                }

                composable(Ruta.Historial.path) {
                    PantallaListasScreen(
                        viewModel = listasViewModel,
                        esHistorial = true,
                        onNavegarTab = { rutaDestino ->
                            if (rutaDestino != Ruta.Historial.path) {
                                navController.navigate(rutaDestino) { launchSingleTop = true }
                            }
                        },
                        onListaClick = { listaId ->
                            navController.navigate(Ruta.DetalleLista.crearRuta(listaId))
                        },
                        onCrearListaClick = {
                            navController.navigate(Ruta.CrearLista.path)
                        }
                    )
                }

                // Creación de nueva lista
                composable(Ruta.CrearLista.path) {
                    PantallaCrearListasScreen(
                        viewModel = listasViewModel,
                        onCancelar = { navController.popBackStack() },
                        onListaCreada = { navController.popBackStack() }
                    )
                }

                // Detalle de lista (preparación, modo compra e historial de solo lectura)
                composable(
                    route = Ruta.DetalleLista.path,
                    arguments = listOf(navArgument("listaId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val listaId = backStackEntry.arguments?.getInt("listaId") ?: 0
                    val detalleViewModel: DetalleListaViewModel = viewModel(
                        factory = detalleViewModelFactory
                    )
                    val recordatorios by listasViewModel.recordatorioArticulos.collectAsStateWithLifecycle()

                    PantallaDetalleListaScreen(
                        listaId = listaId,
                        viewModel = detalleViewModel,
                        recordatoriosPendientes = recordatorios,
                        onRefrescarRecordatorios = {
                            listasViewModel.refrescarRecordatoriosPendientes(listaId)
                        },
                        onAceptarRecordatorio = { articulo ->
                            listasViewModel.anadirDesdeRecordatorio(listaId, articulo)
                        },
                        onDescartarUnRecordatorio = { articulo ->
                            listasViewModel.descartarUnRecordatorio(articulo.id)
                        },
                        onAnadirTodosRecordatorios = {
                            listasViewModel.anadirTodosDesdeRecordatorio(listaId)
                        },
                        onDescartarTodosRecordatorios = {
                            listasViewModel.descartarTodosLosRecordatorios()
                        },
                        onAnadirArticuloClick = {
                            navController.navigate(Ruta.AnadirArticulo.crearRuta(listaId))
                        },
                        onVolver = { navController.popBackStack() }
                    )
                }

                // Formulario de adición continua de artículos
                composable(
                    route = Ruta.AnadirArticulo.path,
                    arguments = listOf(navArgument("listaId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val listaId = backStackEntry.arguments?.getInt("listaId") ?: 0
                    val detalleViewModel: DetalleListaViewModel = viewModel(
                        factory = detalleViewModelFactory
                    )

                    PantallaAnadirArticuloScreen(
                        listaId = listaId,
                        viewModel = detalleViewModel,
                        onCancelar = { navController.popBackStack() },
                        onArticuloGuardado = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}