package com.nicolasariel.pizzeria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nicolasariel.pizzeria.datos.modelo.Pedido
import com.nicolasariel.pizzeria.utilidades.formatearPesos

/**
 * Confirmación/detalle de un pedido. Se abre desde la lista, desde una notificación o desde
 * un enlace externo `pizzeria://pedido/{id}`. Si el pedido no existe, lo informa.
 */
@Composable
fun PantallaDetallePedido(
    idPedido: Int?,
    estado: EstadoPizzeria,
    onCompartir: (Pedido) -> Unit,
    onActualizar: (Pedido) -> Unit,
    onVolver: () -> Unit,
    onMensajeMostrado: () -> Unit
) {
    val pedido = estado.pedidos.firstOrNull { it.id == idPedido }

    MarcoPantalla(
        titulo = if (idPedido != null) "Pedido #$idPedido" else "Pedido",
        estado = estado,
        onMensajeMostrado = onMensajeMostrado,
        onVolver = onVolver
    ) { relleno, _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(relleno)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = AnchoMaximoContenido),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    pedido != null -> {
                        Tarjeta(modifier = Modifier.testTag("detalle_pedido")) {
                            Text(
                                pedido.cliente.nombre,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                pedido.estado.etiqueta,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("detalle_estado")
                            )
                            FilaDato("Correo", pedido.cliente.correo)
                            FilaDato("Entrega en", pedido.direccion)
                            FilaDato("Repartidor", pedido.repartidor?.nombre ?: "Sin asignar")
                            pedido.items.forEach {
                                FilaDato("${it.cantidad} × ${it.producto.nombre}", formatearPesos(it.subtotal))
                            }
                            FilaDato("Total", formatearPesos(pedido.total))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onCompartir(pedido) },
                                modifier = Modifier.weight(1f).testTag("btn_compartir_detalle")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null)
                                Text("  Compartir", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onActualizar(pedido) },
                                enabled = !pedido.estado.esFinal,
                                modifier = Modifier.weight(1f).testTag("btn_actualizar_detalle")
                            ) { Text("Actualizar", maxLines = 1) }
                        }
                    }
                    estado.cargando -> Text("Buscando pedido...")
                    else -> Tarjeta(modifier = Modifier.testTag("pedido_no_encontrado")) {
                        Titulo("Pedido no encontrado")
                        Text("El pedido solicitado no existe o ya no está disponible.")
                    }
                }
            }
        }
    }
}
