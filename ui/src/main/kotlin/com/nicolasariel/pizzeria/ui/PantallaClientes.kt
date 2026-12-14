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
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.material3.MaterialTheme
import com.nicolasariel.pizzeria.datos.modelo.Cliente
import com.nicolasariel.pizzeria.utilidades.Validaciones

/**
 * Pantalla de clientes: formulario de registro (validación en tiempo real de nombre, correo y teléfono)
 * y listado de clientes registrados. Se adapta a pantallas anchas mostrando ambos bloques en dos columnas.
 */
@Composable
fun PantallaClientes(
    estado: EstadoPizzeria,
    onRegistrar: (Cliente, (Result<Unit>) -> Unit) -> Unit,
    onVolver: () -> Unit,
    onMensajeMostrado: () -> Unit
) {
    MarcoPantalla(
        titulo = "Clientes",
        estado = estado,
        onMensajeMostrado = onMensajeMostrado,
        onVolver = onVolver
    ) { relleno, expandido ->
        val relleno16 = PaddingValues(16.dp)
        if (expandido) {
            Row(modifier = Modifier.fillMaxSize().padding(relleno)) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
                ) { FormularioCliente(onRegistrar) }
                LazyColumn(
                    modifier = Modifier.weight(1f).testTag("lista_clientes"),
                    contentPadding = relleno16,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { listaClientes(estado) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(relleno).testTag("lista_clientes"),
                contentPadding = relleno16,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { FormularioCliente(onRegistrar) }
                listaClientes(estado)
            }
        }
    }
}

/** Elementos de la lista de clientes: encabezado con el total y una tarjeta por cliente. */
private fun LazyListScope.listaClientes(estado: EstadoPizzeria) {
    item { Titulo("Listado de clientes (${estado.clientes.size})") }
    items(estado.clientes, key = { it.correo }) { cliente ->
        Tarjeta(modifier = Modifier.testTag("cliente_${cliente.correo}")) {
            Text(cliente.nombre, fontWeight = FontWeight.SemiBold)
            Text(cliente.correo, style = MaterialTheme.typography.bodySmall)
            Text(cliente.telefono, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Formulario de alta de cliente; el botón se habilita solo cuando todos los campos son válidos. */
@Composable
private fun FormularioCliente(onRegistrar: (Cliente, (Result<Unit>) -> Unit) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    val nombreValido = Validaciones.validarNombre(nombre)
    val correoValido = Validaciones.validarCorreo(correo)
    val telefonoValido = Validaciones.validarTelefono(telefono)

    Tarjeta {
        Titulo("Registrar cliente")
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            isError = nombre.isNotEmpty() && !nombreValido,
            supportingText = { Text(if (nombre.isNotEmpty() && !nombreValido) "Entre 3 y 60 letras" else "Nombre y apellido") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_nombre")
        )
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo") },
            isError = correo.isNotEmpty() && !correoValido,
            supportingText = { Text(if (correo.isNotEmpty() && !correoValido) "Formato: nombre@dominio.com" else "nombre@dominio.com") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_correo")
        )
        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            isError = telefono.isNotEmpty() && !telefonoValido,
            supportingText = { Text(if (telefono.isNotEmpty() && !telefonoValido) "Entre 10 y 12 dígitos" else "Se guarda como +XX (XXX) XXX-XXXX") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_telefono")
        )
        Button(
            onClick = {
                onRegistrar(
                    Cliente(nombre.trim(), correo.trim(), Validaciones.formatearTelefono(telefono))
                ) { resultado ->
                    if (resultado.isSuccess) {
                        nombre = ""; correo = ""; telefono = ""
                    }
                }
            },
            enabled = nombreValido && correoValido && telefonoValido,
            modifier = Modifier.fillMaxWidth().testTag("btn_registrar_cliente")
        ) { Text("Registrar cliente") }
    }
}
