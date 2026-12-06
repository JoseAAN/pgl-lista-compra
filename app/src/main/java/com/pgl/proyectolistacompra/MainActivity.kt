package com.pgl.proyectolistacompra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pgl.proyectolistacompra.ui.navigation.AppListaCompraMainScreen
import com.pgl.proyectolistacompra.ui.theme.ProyectoListaCompraTheme
import com.pgl.proyectolistacompra.ui.viewmodel.ListaViewModelFactory
import com.pgl.proyectolistacompra.ui.viewmodel.ListasViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ListaCompraApplication
        val factory = ListaViewModelFactory(app.repository)

        setContent {
            ProyectoListaCompraTheme {
                val listasViewModel: ListasViewModel = viewModel(factory = factory)
                AppListaCompraMainScreen(listasViewModel = listasViewModel)
            }
        }
    }
}