package com.nicolasariel.pizzeria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as itemsGrid
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nicolasariel.pizzeria.datos.modelo.EstadoPedido
import com.nicolasariel.pizzeria.datos.modelo.Pedido
import com.nicolasariel.pizzeria.datos.modelo.Repartidor

/**
 * Seguimiento de repartidores: estado de cada repartidor y las entregas pendientes
 * (pedidos listos para despachar y pedidos en camino).
 */
@Composable
fun PantallaRepartidores(
    estado: EstadoPizzeria,
    onAvanzar: (Pedido) -> Unit,
    onVerDetalle: (Pedido) -> Unit,
    onVolver: () -> Unit,
    onMensajeMostrado: () -> Unit
) {
    val porDespachar = estado.pedidos.filter { it.estado == EstadoPedido.LISTO }
    val enCamino = estado.pedidos.filter { it.estado == EstadoPedido.EN_CAMINO }

    MarcoPantalla(
        titulo = "Repartidores",
        estado = estado,
        onMensajeMostrado = onMensajeMostrado,
        onVolver = onVolver
    ) { relleno, expandido ->
        LazyVerticalGrid(
            columns = if (expandido) GridCells.Fixed(2) else GridCells.Fixed(1),
            modifier = Modifier.fillMaxSize().padding(relleno).testTag("lista_repartidores"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { Titulo("Equipo de reparto (${estado.repartidores.size})") }
            itemsGrid(estado.repartidores, key = { "r${it.id}" }) { repartidor ->
                TarjetaRepartidor(repartidor, enCamino.firstOrNull { it.repartidor?.id == repartidor.id })
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Titulo("Listos para despachar (${porDespachar.size})") }
            itemsGrid(porDespachar, key = { "l${it.id}" }) { pedido ->
                TarjetaEntrega(pedido, "Despachar", "btn_despachar_${pedido.id}", { onAvanzar(pedido) }, { onVerDetalle(pedido) })
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Titulo("En camino (${enCamino.size})") }
            itemsGrid(enCamino, key = { "c${it.id}" }) { pedido ->
                TarjetaEntrega(pedido, "Marcar entregado", "btn_entregar_${pedido.id}", { onAvanzar(pedido) }, { onVerDetalle(pedido) })
            }
        }
    }
}

@Composable
private fun TarjetaRepartidor(repartidor: Repartidor, entrega: Pedido?) {
    Tarjeta(modifier = Modifier.testTag("repartidor_${repartidor.id}")) {
        Text(repartidor.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Zona ${repartidor.zona} · ${repartidor.telefono}", style = MaterialTheme.typography.bodySmall)
        val oscuro = isSystemInDarkTheme()
        val verde = if (oscuro) Color(0xFF81C784) else Color(0xFF2E7D32)
        val ambar = if (oscuro) Color(0xFFFFB74D) else Color(0xFF9A5B00)
        Text(
            if (repartidor.disponible) "Disponible" else "En ruta: pedido #${entrega?.id ?: "—"}",
            color = if (repartidor.disponible) verde else ambar,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TarjetaEntrega(
    pedido: Pedido,
    textoAccion: String,
    etiquetaPrueba: String,
    onAccion: () -> Unit,
    onVerDetalle: () -> Unit
) {
    Tarjeta {
        Text("Pedido #${pedido.id} · ${pedido.cliente.nombre}", fontWeight = FontWeight.SemiBold)
        Text(pedido.direccion, style = MaterialTheme.typography.bodySmall)
        pedido.repartidor?.let { Text("Repartidor: ${it.nombre}", style = MaterialTheme.typography.bodySmall) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onAccion, modifier = Modifier.weight(1f).testTag(etiquetaPrueba)) {
                Text(textoAccion, maxLines = 1)
            }
            androidx.compose.material3.OutlinedButton(onClick = onVerDetalle) { Text("Detalle", maxLines = 1) }
        }
    }
}
