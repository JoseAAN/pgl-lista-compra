package com.pgl.proyectolistacompra.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = MoradoCabeceraArticulo,
    secondary = AzulCheckSeleccionado,
    tertiary = NaranjaIconoCesta
)

private val LightColorScheme = lightColorScheme(
    primary = BotonNegro,
    secondary = MoradoCabeceraArticulo,
    tertiary = NaranjaIconoCesta,
    background = FondoBlanco,
    surface = FondoBlanco,
    onPrimary = FondoBlanco,
    onBackground = BotonNegro,
    onSurface = BotonNegro
)

@Composable
fun ProyectoListaCompraTheme(
    darkTheme: Boolean = false, // Mantenemos tema claro de alto contraste para facilitar la lectura
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}