package com.nicolasariel.pizzeria.datos.repositorio

import com.nicolasariel.pizzeria.datos.modelo.CambioPedido
import com.nicolasariel.pizzeria.datos.modelo.CategoriaProducto
import com.nicolasariel.pizzeria.datos.modelo.Cliente
import com.nicolasariel.pizzeria.datos.modelo.EstadoPedido
import com.nicolasariel.pizzeria.datos.modelo.ItemPedido
import com.nicolasariel.pizzeria.datos.modelo.Pedido
import com.nicolasariel.pizzeria.datos.modelo.Producto
import com.nicolasariel.pizzeria.datos.modelo.Repartidor
import com.nicolasariel.pizzeria.datos.modelo.Resumen
import com.nicolasariel.pizzeria.utilidades.Validaciones
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Repositorio en memoria de la pizzería. Es la **única fuente de verdad** compartida por
 * las Activities, el Service, el Content Provider y el Broadcast Receiver.
 *
 * - Las operaciones `suspend` simulan latencia ([latenciaMs]) para mostrar progreso en la UI.
 * - Las operaciones de lectura síncronas ([instantaneaPedidos], [buscarPedido]) existen para
 *   componentes que no pueden suspender (Content Provider) y son seguras entre hilos.
 * - Cada alta o cambio de estado se publica en [cambios] (lo escucha el Service de notificaciones).
 */
class PizzeriaRepositorio(
    private val latenciaMs: Long = 600L
) {
    private val candado = Any()
    private val clientes = mutableListOf<Cliente>()
    private val productos = mutableListOf<Producto>()
    private val repartidores = mutableListOf<Repartidor>()
    private val pedidos = mutableListOf<Pedido>()
    private var siguienteIdPedido = 1
    private var ultimaSincronizacion: LocalTime? = null

    private val _cambios = MutableSharedFlow<CambioPedido>(extraBufferCapacity = 32)

    /** Flujo de eventos: alta de pedido (`anterior == null`) y cambios de estado. */
    val cambios: SharedFlow<CambioPedido> = _cambios.asSharedFlow()

    init {
        clientes += listOf(
            Cliente("Ana Pérez", "ana.perez@duoc.cl", "+56 (912) 345-6781"),
            Cliente("Luis Soto", "luis.soto@duoc.cl", "+56 (923) 456-7892"),
            Cliente("María Díaz", "maria.diaz@duoc.cl", "+56 (934) 567-8903")
        )
        productos += listOf(
            Producto(1, "Pizza Margarita", CategoriaProducto.PIZZA, 8990),
            Producto(2, "Pizza Pepperoni", CategoriaProducto.PIZZA, 10990),
            Producto(3, "Pizza Hawaiana", CategoriaProducto.PIZZA, 9990),
            Producto(4, "Coca-Cola 1.5L", CategoriaProducto.BEBIDA, 2290),
            Producto(5, "Jugo Natural", CategoriaProducto.BEBIDA, 1990),
            Producto(6, "Queso extra", CategoriaProducto.INGREDIENTE, 1200)
        )
        repartidores += listOf(
            Repartidor(1, "Diego Rojas", "+56 (941) 111-2223", "Centro"),
            Repartidor(2, "Camila Vera", "+56 (942) 222-3334", "Norte"),
            Repartidor(3, "Tomás Lagos", "+56 (943) 333-4445", "Sur")
        )
        pedidos += Pedido(
            id = siguienteIdPedido++,
            cliente = clientes[0],
            items = listOf(ItemPedido(productos[0], 2)),
            direccion = "Av. Providencia 1234, Santiago",
            estado = EstadoPedido.ENTREGADO,
            repartidor = repartidores[0]
        )
        pedidos += Pedido(
            id = siguienteIdPedido++,
            cliente = clientes[1],
            items = listOf(ItemPedido(productos[1], 1), ItemPedido(productos[3], 2)),
            direccion = "Los Aromos 45, Ñuñoa"
        )
    }

    // ---------------------------------------------------------------- lecturas (suspend)

    suspend fun obtenerClientes(): List<Cliente> {
        simularCarga()
        return synchronized(candado) { clientes.toList() }
    }

    suspend fun obtenerProductos(): List<Producto> {
        simularCarga()
        return synchronized(candado) { productos.toList() }
    }

    suspend fun obtenerRepartidores(): List<Repartidor> {
        simularCarga()
        return synchronized(candado) { repartidores.toList() }
    }

    suspend fun obtenerPedidos(): List<Pedido> {
        simularCarga()
        return instantaneaPedidos()
    }

    suspend fun obtenerResumen(): Resumen {
        simularCarga()
        return synchronized(candado) {
            Resumen(
                totalClientes = clientes.size,
                pedidosActivos = pedidos.count { !it.estado.esFinal },
                pedidosEntregados = pedidos.count { it.estado == EstadoPedido.ENTREGADO },
                pedidosCancelados = pedidos.count { it.estado == EstadoPedido.CANCELADO },
                repartidoresDisponibles = repartidores.count { it.disponible },
                ingresos = pedidos.filter { it.estado != EstadoPedido.CANCELADO }.sumOf { it.total },
                ultimoCliente = clientes.lastOrNull()?.nombre,
                ultimaSincronizacion = ultimaSincronizacion?.format(FORMATO_HORA)
            )
        }
    }

    // ---------------------------------------------------------------- lecturas (síncronas)

    /** Copia de los pedidos, del más reciente al más antiguo. Apta para llamarse desde cualquier hilo. */
    fun instantaneaPedidos(): List<Pedido> =
        synchronized(candado) { pedidos.sortedByDescending { it.id } }

    fun buscarPedido(id: Int): Pedido? =
        synchronized(candado) { pedidos.firstOrNull { it.id == id } }

    // ---------------------------------------------------------------- escrituras

    /** Registra un cliente. Falla si el correo ya existe (sin distinguir mayúsculas). */
    suspend fun registrarCliente(cliente: Cliente): Result<Unit> {
        simularCarga()
        if (!Validaciones.validarCorreo(cliente.correo)) {
            return Result.failure(IllegalArgumentException("Correo inválido"))
        }
        return synchronized(candado) {
            if (clientes.any { it.correo.equals(cliente.correo, ignoreCase = true) }) {
                Result.failure(IllegalStateException("Ya existe un cliente con ese correo"))
            } else {
                clientes += cliente
                Result.success(Unit)
            }
        }
    }

    /** Registra un pedido de un cliente (identificado por correo) con un producto, su cantidad y la dirección. */
    suspend fun registrarPedido(
        correoCliente: String,
        idProducto: Int,
        cantidad: Int,
        direccion: String
    ): Result<Pedido> {
        simularCarga()
        if (!Validaciones.validarCantidad(cantidad)) {
            return Result.failure(IllegalArgumentException("La cantidad debe estar entre 1 y 100"))
        }
        if (!Validaciones.validarDireccion(direccion)) {
            return Result.failure(IllegalArgumentException("Dirección de entrega inválida"))
        }
        val resultado = synchronized(candado) {
            val cliente = clientes.firstOrNull { it.correo == correoCliente }
                ?: return@synchronized Result.failure<Pedido>(NoSuchElementException("Cliente no encontrado"))
            val producto = productos.firstOrNull { it.id == idProducto }
                ?: return@synchronized Result.failure<Pedido>(NoSuchElementException("Producto no encontrado"))
            val pedido = Pedido(
                id = siguienteIdPedido++,
                cliente = cliente,
                items = listOf(ItemPedido(producto, cantidad)),
                direccion = direccion.trim()
            )
            pedidos += pedido
            Result.success(pedido)
        }
        resultado.onSuccess { _cambios.tryEmit(CambioPedido(it, anterior = null)) }
        return resultado
    }

    /**
     * Avanza el pedido al siguiente estado del flujo. Al pasar a `EN_CAMINO` se asigna el primer
     * repartidor disponible (falla si no hay); al llegar a `ENTREGADO` el repartidor queda libre.
     */
    suspend fun avanzarEstado(idPedido: Int): Result<Pedido> {
        simularCarga()
        return transicion(idPedido) { actual ->
            val siguiente = actual.estado.siguiente()
                ?: return@transicion Result.failure(
                    IllegalStateException("El pedido #${actual.id} ya está ${actual.estado.etiqueta.lowercase()}")
                )
            if (siguiente == EstadoPedido.EN_CAMINO) {
                val libre = repartidores.firstOrNull { it.disponible }
                    ?: return@transicion Result.failure(IllegalStateException("No hay repartidores disponibles"))
                ocuparRepartidor(libre.id, ocupado = true)
                Result.success(actual.copy(estado = siguiente, repartidor = libre.copy(disponible = false)))
            } else {
                if (siguiente == EstadoPedido.ENTREGADO) actual.repartidor?.let { ocuparRepartidor(it.id, false) }
                Result.success(actual.copy(estado = siguiente))
            }
        }
    }

    /** Cancela un pedido que aún no terminó y libera a su repartidor. */
    suspend fun cancelarPedido(idPedido: Int): Result<Pedido> {
        simularCarga()
        return transicion(idPedido) { actual ->
            if (actual.estado.esFinal) {
                return@transicion Result.failure(
                    IllegalStateException("El pedido #${actual.id} ya está ${actual.estado.etiqueta.lowercase()}")
                )
            }
            actual.repartidor?.let { ocuparRepartidor(it.id, false) }
            Result.success(actual.copy(estado = EstadoPedido.CANCELADO))
        }
    }

    /**
     * Sincroniza los pedidos con el "servidor" (simulado) y devuelve cuántos siguen activos.
     * La invoca el Broadcast Receiver al detectar una conexión Wi-Fi.
     */
    fun sincronizarPedidos(ahora: LocalTime = LocalTime.now()): Int = synchronized(candado) {
        ultimaSincronizacion = ahora
        pedidos.count { !it.estado.esFinal }
    }

    // ---------------------------------------------------------------- internos

    /** Aplica [cambiar] sobre el pedido bajo el candado y publica el evento si hubo éxito. */
    private inline fun transicion(
        idPedido: Int,
        cambiar: (Pedido) -> Result<Pedido>
    ): Result<Pedido> {
        val (resultado, anterior) = synchronized(candado) {
            val indice = pedidos.indexOfFirst { it.id == idPedido }
            if (indice < 0) return Result.failure(NoSuchElementException("Pedido no encontrado"))
            val actual = pedidos[indice]
            val nuevo = cambiar(actual)
            nuevo.onSuccess { pedidos[indice] = it }
            nuevo to actual.estado
        }
        resultado.onSuccess { _cambios.tryEmit(CambioPedido(it, anterior)) }
        return resultado
    }

    private fun ocuparRepartidor(id: Int, ocupado: Boolean) {
        val i = repartidores.indexOfFirst { it.id == id }
        if (i >= 0) repartidores[i] = repartidores[i].copy(disponible = !ocupado)
    }

    private suspend fun simularCarga() {
        if (latenciaMs > 0) delay(latenciaMs)
    }

    private companion object {
        val FORMATO_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
