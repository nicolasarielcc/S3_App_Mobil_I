package com.nicolasariel.pizzeria.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nicolasariel.pizzeria.datos.modelo.Cliente
import com.nicolasariel.pizzeria.datos.modelo.Pedido
import com.nicolasariel.pizzeria.datos.modelo.Producto
import com.nicolasariel.pizzeria.datos.modelo.Repartidor
import com.nicolasariel.pizzeria.datos.modelo.Resumen
import com.nicolasariel.pizzeria.datos.repositorio.PizzeriaRepositorio
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** Estado observable de la aplicación. Compose se recompone al cambiar cualquiera de sus campos. */
data class EstadoPizzeria(
    val cargando: Boolean = false,
    val mensajeCarga: String = "",
    val resumen: Resumen? = null,
    val clientes: List<Cliente> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val repartidores: List<Repartidor> = emptyList(),
    /** Mensaje de una sola vez (se muestra en un Snackbar y luego se limpia). */
    val mensaje: String? = null
)

/**
 * ViewModel de la capa de presentación (MVVM). Expone [estado] a la UI y delega las reglas de
 * negocio al [PizzeriaRepositorio], que es compartido con el resto de componentes de Android.
 */
class PizzeriaViewModel(
    private val repositorio: PizzeriaRepositorio = PizzeriaRepositorio()
) : ViewModel() {

    var estado by mutableStateOf(EstadoPizzeria())
        private set

    private var operacionesEnCurso = 0

    /** Recarga resumen, clientes, productos, pedidos y repartidores en paralelo. */
    fun cargar() {
        lanzar("Cargando datos...") { refrescar() }
    }

    fun registrarCliente(cliente: Cliente, alTerminar: (Result<Unit>) -> Unit) {
        lanzar("Guardando cliente...") {
            val resultado = repositorio.registrarCliente(cliente)
            refrescar()
            estado = estado.copy(
                mensaje = resultado.fold(
                    onSuccess = { "Cliente registrado correctamente" },
                    onFailure = { it.message ?: "No se pudo registrar el cliente" }
                )
            )
            alTerminar(resultado)
        }
    }

    fun registrarPedido(
        cliente: Cliente,
        producto: Producto,
        cantidad: Int,
        direccion: String,
        alTerminar: (Result<Pedido>) -> Unit = {}
    ) {
        lanzar("Registrando pedido...") {
            val resultado = repositorio.registrarPedido(cliente.correo, producto.id, cantidad, direccion)
            refrescar()
            estado = estado.copy(
                mensaje = resultado.fold(
                    onSuccess = { "Pedido #${it.id} registrado" },
                    onFailure = { it.message ?: "No se pudo registrar el pedido" }
                )
            )
            alTerminar(resultado)
        }
    }

    /** Lleva el pedido al siguiente estado (el repositorio valida y asigna repartidor). */
    fun avanzarPedido(idPedido: Int) {
        lanzar("Actualizando pedido...") {
            val resultado = repositorio.avanzarEstado(idPedido)
            refrescar()
            estado = estado.copy(
                mensaje = resultado.fold(
                    onSuccess = { "Pedido #${it.id}: ${it.estado.etiqueta}" },
                    onFailure = { it.message ?: "No se pudo actualizar el pedido" }
                )
            )
        }
    }

    fun cancelarPedido(idPedido: Int) {
        lanzar("Cancelando pedido...") {
            val resultado = repositorio.cancelarPedido(idPedido)
            refrescar()
            estado = estado.copy(
                mensaje = resultado.fold(
                    onSuccess = { "Pedido #${it.id} cancelado" },
                    onFailure = { it.message ?: "No se pudo cancelar el pedido" }
                )
            )
        }
    }

    fun mensajeMostrado() {
        estado = estado.copy(mensaje = null)
    }

    private suspend fun refrescar() = coroutineScope {
        val resumen = async { repositorio.obtenerResumen() }
        val clientes = async { repositorio.obtenerClientes() }
        val productos = async { repositorio.obtenerProductos() }
        val pedidos = async { repositorio.obtenerPedidos() }
        val repartidores = async { repositorio.obtenerRepartidores() }
        estado = estado.copy(
            resumen = resumen.await(),
            clientes = clientes.await(),
            productos = productos.await(),
            pedidos = pedidos.await(),
            repartidores = repartidores.await()
        )
    }

    /**
     * Ejecuta una operación asíncrona activando el indicador de progreso. Las operaciones no se
     * cancelan entre sí (una escritura nunca se pierde por lanzar otra); el indicador se apaga
     * cuando termina la última.
     */
    private fun lanzar(mensaje: String, bloque: suspend () -> Unit) {
        operacionesEnCurso++
        estado = estado.copy(cargando = true, mensajeCarga = mensaje)
        viewModelScope.launch {
            try {
                bloque()
            } finally {
                operacionesEnCurso--
                if (operacionesEnCurso == 0) estado = estado.copy(cargando = false)
            }
        }
    }
}

/** Fábrica para crear el ViewModel con el repositorio compartido de la aplicación. */
fun fabricaPizzeriaViewModel(repositorio: PizzeriaRepositorio): ViewModelProvider.Factory =
    viewModelFactory { initializer { PizzeriaViewModel(repositorio) } }
