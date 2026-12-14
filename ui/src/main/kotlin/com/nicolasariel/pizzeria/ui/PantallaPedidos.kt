package com.nicolasariel.pizzeria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nicolasariel.pizzeria.datos.modelo.Cliente
import com.nicolasariel.pizzeria.datos.modelo.Pedido
import com.nicolasariel.pizzeria.datos.modelo.Producto
import com.nicolasariel.pizzeria.utilidades.Validaciones
import com.nicolasariel.pizzeria.utilidades.formatearPesos

/** Acciones que la pantalla de pedidos delega en quien la usa (Activity/ViewModel). */
data class AccionesPedidos(
    val onRegistrar: (Cliente, Producto, Int, String, (Result<Pedido>) -> Unit) -> Unit,
    val onActualizar: (Pedido) -> Unit,
    val onCancelar: (Pedido) -> Unit,
    val onCompartir: (Pedido) -> Unit,
    val onVerDetalle: (Pedido) -> Unit,
    val onExportarCsv: () -> Unit
)

/**
 * Formulario de pedido (con validación en tiempo real) y listado dinámico con `LazyColumn`.
 * En pantallas anchas el formulario y el listado se muestran lado a lado.
 */
@Composable
fun PantallaPedidos(
    estado: EstadoPizzeria,
    acciones: AccionesPedidos,
    onVolver: () -> Unit,
    onMensajeMostrado: () -> Unit
) {
    MarcoPantalla(
        titulo = "Pedidos",
        estado = estado,
        onMensajeMostrado = onMensajeMostrado,
        onVolver = onVolver
    ) { relleno, expandido ->
        if (expandido) {
            Row(modifier = Modifier.fillMaxSize().padding(relleno)) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
                ) { FormularioPedido(estado, acciones.onRegistrar) }
                LazyColumn(
                    modifier = Modifier.weight(1.2f).testTag("lista_pedidos"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { listaPedidos(estado, acciones) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(relleno).testTag("lista_pedidos"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { FormularioPedido(estado, acciones.onRegistrar) }
                listaPedidos(estado, acciones)
            }
        }
    }
}

private fun LazyListScope.listaPedidos(estado: EstadoPizzeria, acciones: AccionesPedidos) {
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Titulo("Pedidos registrados (${estado.pedidos.size})")
            OutlinedButton(
                onClick = acciones.onExportarCsv,
                enabled = estado.pedidos.isNotEmpty(),
                modifier = Modifier.testTag("btn_exportar_csv")
            ) { Text("Exportar CSV") }
        }
    }
    items(estado.pedidos, key = { it.id }) { pedido ->
        TarjetaPedido(
            pedido = pedido,
            onActualizar = { acciones.onActualizar(pedido) },
            onCancelar = { acciones.onCancelar(pedido) },
            onCompartir = { acciones.onCompartir(pedido) },
            onVerDetalle = { acciones.onVerDetalle(pedido) }
        )
    }
}

@Composable
private fun FormularioPedido(
    estado: EstadoPizzeria,
    onRegistrar: (Cliente, Producto, Int, String, (Result<Pedido>) -> Unit) -> Unit
) {
    var clienteElegido by remember { mutableStateOf<Cliente?>(null) }
    var productoElegido by remember { mutableStateOf<Producto?>(null) }
    var cantidadTexto by remember { mutableStateOf("1") }
    var direccion by remember { mutableStateOf("") }

    val cliente = clienteElegido ?: estado.clientes.firstOrNull()
    val producto = productoElegido ?: estado.productos.firstOrNull()
    val cantidad = cantidadTexto.toIntOrNull()
    val cantidadValida = cantidad != null && Validaciones.validarCantidad(cantidad)
    val direccionValida = Validaciones.validarDireccion(direccion)
    val formularioValido = cliente != null && producto != null && cantidadValida && direccionValida

    Tarjeta {
        Titulo("Nuevo pedido")
        SelectorDesplegable(
            etiqueta = "Cliente",
            textoActual = cliente?.nombre ?: "Sin clientes",
            opciones = estado.clientes,
            textoOpcion = { it.nombre },
            onSeleccion = { clienteElegido = it },
            modifier = Modifier.testTag("selector_cliente")
        )
        SelectorDesplegable(
            etiqueta = "Producto",
            textoActual = producto?.let { "${it.nombre} (${formatearPesos(it.precio)})" } ?: "Sin productos",
            opciones = estado.productos,
            textoOpcion = { "${it.nombre} (${formatearPesos(it.precio)})" },
            onSeleccion = { productoElegido = it },
            modifier = Modifier.testTag("selector_producto")
        )
        OutlinedTextField(
            value = cantidadTexto,
            onValueChange = { cantidadTexto = it.filter(Char::isDigit).take(3) },
            label = { Text("Cantidad (1-100)") },
            isError = !cantidadValida,
            supportingText = { Text(if (!cantidadValida) "Ingrese un número entre 1 y 100" else "Unidades del producto") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_cantidad")
        )
        OutlinedTextField(
            value = direccion,
            onValueChange = { direccion = it.take(80) },
            label = { Text("Dirección de entrega") },
            isError = direccion.isNotEmpty() && !direccionValida,
            supportingText = {
                Text(
                    if (direccion.isNotEmpty() && !direccionValida) "De 5 a 80 caracteres: letras, números y . , # - /"
                    else "Ej.: Av. Siempre Viva 742 (${direccion.length}/80)"
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_direccion")
        )
        Button(
            onClick = {
                if (formularioValido) {
                    onRegistrar(cliente!!, producto!!, cantidad!!, direccion.trim()) { resultado ->
                        if (resultado.isSuccess) {
                            direccion = ""
                            cantidadTexto = "1"
                        }
                    }
                }
            },
            enabled = formularioValido,
            modifier = Modifier.fillMaxWidth().testTag("btn_confirmar_pedido")
        ) { Text("Confirmar pedido") }
    }
}

/**
 * Elemento del listado: título (nombre del cliente), descripción breve (estado del pedido)
 * y botones para actualizar o cancelar el pedido.
 */
@Composable
fun TarjetaPedido(
    pedido: Pedido,
    onActualizar: () -> Unit,
    onCancelar: () -> Unit,
    onCompartir: () -> Unit,
    onVerDetalle: () -> Unit
) {
    var confirmarCancelar by remember { mutableStateOf(false) }

    Tarjeta(modifier = Modifier.testTag("pedido_${pedido.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                pedido.cliente.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onCompartir, modifier = Modifier.testTag("btn_compartir_${pedido.id}")) {
                Icon(Icons.Filled.Share, contentDescription = "Compartir pedido ${pedido.id}")
            }
        }
        Text(
            "Pedido #${pedido.id} · ${pedido.estado.etiqueta}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("estado_${pedido.id}")
        )
        pedido.items.forEach { item ->
            Text(
                "${item.cantidad} × ${item.producto.nombre} = ${formatearPesos(item.subtotal)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text("Total: ${formatearPesos(pedido.total)}", fontWeight = FontWeight.SemiBold)
        pedido.estado.siguiente()?.let {
            Text("Siguiente paso: ${it.etiqueta}", style = MaterialTheme.typography.bodySmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onActualizar,
                enabled = !pedido.estado.esFinal,
                modifier = Modifier.weight(1f).testTag("btn_actualizar_${pedido.id}")
            ) { Text("Actualizar", maxLines = 1) }
            OutlinedButton(
                onClick = { confirmarCancelar = true },
                enabled = !pedido.estado.esFinal,
                modifier = Modifier.weight(1f).testTag("btn_cancelar_${pedido.id}")
            ) { Text("Cancelar", maxLines = 1) }
            TextButton(onClick = onVerDetalle, modifier = Modifier.testTag("btn_detalle_${pedido.id}")) {
                Text("Detalle", maxLines = 1)
            }
        }
    }

    if (confirmarCancelar) {
        AlertDialog(
            onDismissRequest = { confirmarCancelar = false },
            title = { Text("Cancelar pedido #${pedido.id}") },
            text = { Text("¿Seguro que desea cancelar el pedido de ${pedido.cliente.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = { confirmarCancelar = false; onCancelar() },
                    modifier = Modifier.testTag("btn_confirmar_cancelar")
                ) { Text("Sí, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCancelar = false }) { Text("No") }
            }
        )
    }
}
