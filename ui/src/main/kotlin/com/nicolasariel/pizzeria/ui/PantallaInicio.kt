package com.nicolasariel.pizzeria.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nicolasariel.pizzeria.utilidades.formatearPesos

/**
 * Pantalla principal: logotipo (`Image`), resumen breve (`Text`) y botones (`Button`) que
 * navegan a pedidos, clientes y repartidores. En pantallas anchas los botones van en fila.
 */
@Composable
fun PantallaInicio(
    estado: EstadoPizzeria,
    servicioActivo: Boolean,
    onCambiarServicio: (Boolean) -> Unit,
    onIrPedidos: () -> Unit,
    onIrClientes: () -> Unit,
    onIrRepartidores: () -> Unit,
    onMensajeMostrado: () -> Unit
) {
    MarcoPantalla(
        titulo = "Pizzería",
        estado = estado,
        onMensajeMostrado = onMensajeMostrado
    ) { relleno, expandido ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(relleno)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_pizzeria),
                contentDescription = "Logotipo de la pizzería",
                modifier = Modifier
                    .size(if (expandido) 160.dp else 120.dp)
                    .testTag("logo")
            )
            Text(
                text = "Bienvenidos a la mejor pizzería de la ciudad",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = textoResumen(estado),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("resumen_texto")
            )

            Column(
                modifier = Modifier.widthIn(max = AnchoMaximoContenido),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                estado.resumen?.let { r ->
                    Tarjeta {
                        FilaDato("Pedidos activos", r.pedidosActivos.toString())
                        FilaDato("Pedidos entregados", r.pedidosEntregados.toString())
                        FilaDato("Clientes registrados", r.totalClientes.toString())
                        FilaDato("Repartidores disponibles", r.repartidoresDisponibles.toString())
                        FilaDato("Ingresos acumulados", formatearPesos(r.ingresos))
                        FilaDato("Última sincronización Wi-Fi", r.ultimaSincronizacion ?: "—")
                    }
                }

                Tarjeta {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Seguimiento de pedidos", fontWeight = FontWeight.SemiBold)
                            Text(
                                if (servicioActivo) "Servicio activo: avisa cuando un pedido va en camino o llega"
                                else "Servicio detenido",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = servicioActivo,
                            onCheckedChange = onCambiarServicio,
                            modifier = Modifier
                                .testTag("switch_servicio")
                                .semantics { contentDescription = "Activar seguimiento de pedidos" }
                        )
                    }
                }

                if (expandido) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BotonNavegacion("Pedidos", Icons.Filled.ShoppingCart, "btn_pedidos", onIrPedidos, Modifier.weight(1f))
                        BotonNavegacion("Clientes", Icons.Filled.Person, "btn_clientes", onIrClientes, Modifier.weight(1f))
                        BotonNavegacion("Repartidores", Icons.Filled.Place, "btn_repartidores", onIrRepartidores, Modifier.weight(1f))
                    }
                } else {
                    BotonNavegacion("Pedidos", Icons.Filled.ShoppingCart, "btn_pedidos", onIrPedidos, Modifier.fillMaxWidth())
                    BotonNavegacion("Clientes", Icons.Filled.Person, "btn_clientes", onIrClientes, Modifier.fillMaxWidth())
                    BotonNavegacion("Repartidores", Icons.Filled.Place, "btn_repartidores", onIrRepartidores, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun BotonNavegacion(
    texto: String,
    icono: ImageVector,
    etiquetaPrueba: String,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Button(onClick = onClick, modifier = modifier.testTag(etiquetaPrueba)) {
        Icon(icono, contentDescription = null)
        Text("  $texto")
    }
}

private fun textoResumen(estado: EstadoPizzeria): String {
    val r = estado.resumen ?: return "Gestiona pedidos, clientes y repartidores desde un solo lugar."
    return "Gestiona pedidos, clientes y repartidores. Hoy hay ${r.pedidosActivos} " +
        (if (r.pedidosActivos == 1) "pedido activo" else "pedidos activos") +
        " y ${r.repartidoresDisponibles} " +
        (if (r.repartidoresDisponibles == 1) "repartidor disponible." else "repartidores disponibles.")
}
