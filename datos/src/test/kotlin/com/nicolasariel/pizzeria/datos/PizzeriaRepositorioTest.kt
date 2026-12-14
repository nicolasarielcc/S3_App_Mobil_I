package com.nicolasariel.pizzeria.datos

import com.nicolasariel.pizzeria.datos.modelo.CambioPedido
import com.nicolasariel.pizzeria.datos.modelo.Cliente
import com.nicolasariel.pizzeria.datos.modelo.EstadoPedido
import com.nicolasariel.pizzeria.datos.repositorio.PizzeriaRepositorio
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PizzeriaRepositorioTest {

    private val repo = PizzeriaRepositorio(latenciaMs = 0)
    private val direccion = "Av. Siempre Viva 742"

    private suspend fun correo() = repo.obtenerClientes().first().correo

    @Test
    fun resumenInicialTieneDatosDemo() = runBlocking {
        val resumen = repo.obtenerResumen()
        assertEquals(3, resumen.totalClientes)
        assertEquals(1, resumen.pedidosActivos)
        assertEquals(1, resumen.pedidosEntregados)
        assertEquals(0, resumen.pedidosCancelados)
        assertEquals(3, resumen.repartidoresDisponibles)
        assertTrue(resumen.ingresos > 0)
        assertNull(resumen.ultimaSincronizacion)
    }

    @Test
    fun noPermiteRegistrarCorreoDuplicadoSinDistinguirMayusculas() = runBlocking {
        val nuevo = Cliente("Otra Persona", "ANA.PEREZ@duoc.cl", "+56 (900) 000-0000")
        assertTrue(repo.registrarCliente(nuevo).isFailure)
    }

    @Test
    fun registraClienteNuevo() = runBlocking {
        val nuevo = Cliente("Pedro Gil", "pedro.gil@duoc.cl", "+56 (911) 111-1111")
        assertTrue(repo.registrarCliente(nuevo).isSuccess)
        assertEquals(4, repo.obtenerClientes().size)
    }

    @Test
    fun registrarPedidoRechazaCantidadFueraDeRango() = runBlocking {
        assertTrue(repo.registrarPedido(correo(), 1, 0, direccion).isFailure)
        assertTrue(repo.registrarPedido(correo(), 1, 101, direccion).isFailure)
    }

    @Test
    fun registrarPedidoRechazaDireccionInvalida() = runBlocking {
        assertTrue(repo.registrarPedido(correo(), 1, 1, "ab").isFailure)
    }

    @Test
    fun registrarPedidoRechazaClienteOProductoInexistente() = runBlocking {
        assertTrue(repo.registrarPedido("nadie@duoc.cl", 1, 1, direccion).isFailure)
        assertTrue(repo.registrarPedido(correo(), 999, 1, direccion).isFailure)
    }

    @Test
    fun registraPedidoConTotalYEstadoInicial() = runBlocking {
        val pedido = repo.registrarPedido(correo(), 2, 3, direccion).getOrThrow()
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.estado)
        assertEquals(3 * 10990, repo.buscarPedido(pedido.id)?.total)
        assertEquals(direccion, pedido.direccion)
    }

    @Test
    fun avanzaPorTodoElFlujoYAsignaYLiberaRepartidor() = runBlocking {
        val id = repo.registrarPedido(correo(), 1, 1, direccion).getOrThrow().id

        assertEquals(EstadoPedido.LISTO, repo.avanzarEstado(id).getOrThrow().estado)

        val enCamino = repo.avanzarEstado(id).getOrThrow()
        assertEquals(EstadoPedido.EN_CAMINO, enCamino.estado)
        assertNotNull(enCamino.repartidor)
        assertEquals(2, repo.obtenerRepartidores().count { it.disponible })

        assertEquals(EstadoPedido.ENTREGADO, repo.avanzarEstado(id).getOrThrow().estado)
        assertEquals(3, repo.obtenerRepartidores().count { it.disponible })
    }

    @Test
    fun noAvanzaUnPedidoTerminado() = runBlocking {
        assertTrue(repo.avanzarEstado(1).isFailure) // el pedido demo #1 ya está entregado
    }

    @Test
    fun noDespachaSiNoHayRepartidoresDisponibles() = runBlocking {
        val ids = (1..3).map { repo.registrarPedido(correo(), 1, 1, direccion).getOrThrow().id }
        ids.forEach { repeat(2) { _ -> repo.avanzarEstado(it).getOrThrow() } } // 3 repartidores ocupados
        val cuarto = repo.registrarPedido(correo(), 1, 1, direccion).getOrThrow().id
        repo.avanzarEstado(cuarto).getOrThrow() // LISTO
        val resultado = repo.avanzarEstado(cuarto)
        assertTrue(resultado.isFailure)
        assertEquals("No hay repartidores disponibles", resultado.exceptionOrNull()?.message)
        assertEquals(EstadoPedido.LISTO, repo.buscarPedido(cuarto)?.estado)
    }

    @Test
    fun cancelaPedidoActivoYLiberaRepartidor() = runBlocking {
        val id = repo.registrarPedido(correo(), 1, 1, direccion).getOrThrow().id
        repeat(2) { repo.avanzarEstado(id).getOrThrow() } // EN_CAMINO
        assertEquals(2, repo.obtenerRepartidores().count { it.disponible })

        assertEquals(EstadoPedido.CANCELADO, repo.cancelarPedido(id).getOrThrow().estado)
        assertEquals(3, repo.obtenerRepartidores().count { it.disponible })
    }

    @Test
    fun noCancelaPedidoYaEntregadoOInexistente() = runBlocking {
        assertTrue(repo.cancelarPedido(1).isFailure)
        assertTrue(repo.cancelarPedido(999).isFailure)
        assertTrue(repo.avanzarEstado(999).isFailure)
    }

    @Test
    fun publicaEventoAlCrearYAlCambiarDeEstado() = runBlocking {
        val recibidos = mutableListOf<Pair<Int, EstadoPedido?>>()
        val job = launch(Dispatchers.Unconfined) {
            repo.cambios.collect { recibidos += it.pedido.id to it.anterior }
        }
        val id = repo.registrarPedido(correo(), 1, 1, direccion).getOrThrow().id
        repo.avanzarEstado(id)
        job.cancel()
        assertEquals(listOf(id to null, id to EstadoPedido.EN_PREPARACION), recibidos)
    }

    @Test
    fun noPublicaEventoCuandoLaOperacionFalla() = runBlocking {
        val eventos = mutableListOf<Any>()
        val job = launch(Dispatchers.Unconfined) { repo.cambios.collect { eventos += it } }
        repo.cancelarPedido(1) // ya entregado
        job.cancel()
        assertTrue(eventos.isEmpty())
    }

    @Test
    fun eventoDeEnCaminoLlevaAlRepartidor() = runBlocking {
        val id = repo.registrarPedido(correo(), 1, 1, direccion).getOrThrow().id
        repo.avanzarEstado(id)
        var evento: CambioPedido? = null
        val recolector = launch(Dispatchers.Unconfined) { evento = withTimeout(1000) { repo.cambios.first() } }
        repo.avanzarEstado(id)
        recolector.join()
        assertEquals(EstadoPedido.EN_CAMINO, evento?.pedido?.estado)
        assertNotNull(evento?.pedido?.repartidor)
    }

    @Test
    fun instantaneaEstaOrdenadaDelMasNuevoAlMasAntiguo() = runBlocking {
        repo.registrarPedido(correo(), 1, 1, direccion).getOrThrow()
        assertEquals(listOf(3, 2, 1), repo.instantaneaPedidos().map { it.id })
    }

    @Test
    fun sincronizarRegistraLaHoraYCuentaPedidosActivos() = runBlocking {
        val activos = repo.sincronizarPedidos(LocalTime.of(10, 30, 15))
        assertEquals(1, activos)
        assertEquals("10:30:15", repo.obtenerResumen().ultimaSincronizacion)
    }

    @Test
    fun accesoConcurrenteNoPierdePedidos() = runBlocking {
        val correo = correo()
        val hilos = (1..8).map {
            Thread { repeat(25) { runBlocking { repo.registrarPedido(correo, 1, 1, direccion) } } }
        }
        hilos.forEach { it.start() }
        hilos.forEach { it.join() }
        assertEquals(2 + 8 * 25, repo.instantaneaPedidos().size)
        assertEquals(202, repo.instantaneaPedidos().map { it.id }.toSet().size)
    }
}
