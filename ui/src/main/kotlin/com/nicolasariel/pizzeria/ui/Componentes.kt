package com.nicolasariel.pizzeria.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Ancho a partir del cual se usa el diseño de dos columnas (tablets y teléfonos en horizontal amplio). */
val AnchoExpandido: Dp = 720.dp

/** Ancho máximo del contenido en una sola columna, para que no se estire en pantallas anchas. */
val AnchoMaximoContenido: Dp = 640.dp

/**
 * Marco común de todas las pantallas: barra superior Material 3 (con botón "volver" opcional),
 * Snackbar para mensajes, indicador de carga y entrada con Fade In.
 *
 * El contenido recibe el relleno de la barra y si el ancho disponible es expandido.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarcoPantalla(
    titulo: String,
    estado: EstadoPizzeria,
    onMensajeMostrado: () -> Unit,
    onVolver: (() -> Unit)? = null,
    contenido: @Composable (relleno: PaddingValues, expandido: Boolean) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    val entrada = remember { MutableTransitionState(false).apply { targetState = true } }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            onMensajeMostrado()
        }
    }

    AnimatedVisibility(
        visibleState = entrada,
        enter = fadeIn(tween(durationMillis = 500)),
        exit = fadeOut(tween(durationMillis = 200))
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(titulo, modifier = Modifier.testTag("titulo_pantalla")) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    navigationIcon = {
                        if (onVolver != null) {
                            IconButton(onClick = onVolver, modifier = Modifier.testTag("btn_volver")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { relleno ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                contenido(relleno, maxWidth >= AnchoExpandido)
                IndicadorCarga(
                    visible = estado.cargando,
                    mensaje = estado.mensajeCarga,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(relleno)
                        .padding(top = 12.dp)
                )
            }
        }
    }
}

/** Tarjeta flotante con spinner y mensaje contextual; aparece y desaparece con Fade. */
@Composable
fun IndicadorCarga(visible: Boolean, mensaje: String, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200))
    ) {
        Card(elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .semantics { contentDescription = mensaje },
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 3.dp)
                Spacer(Modifier.width(12.dp))
                Text(text = mensaje, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = contenido
        )
    }
}

@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium)
        Text(valor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun <T> SelectorDesplegable(
    etiqueta: String,
    textoActual: String,
    opciones: List<T>,
    textoOpcion: (T) -> String,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var abierto by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { abierto = true },
            modifier = modifier.fillMaxWidth()
        ) {
            Text("$etiqueta: $textoActual", maxLines = 1)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(textoOpcion(opcion)) },
                    onClick = {
                        abierto = false
                        onSeleccion(opcion)
                    }
                )
            }
        }
    }
}
