package com.nicolasariel.pizzeria.ui

import com.nicolasariel.pizzeria.datos.modelo.EstadoPedido
import com.nicolasariel.pizzeria.datos.repositorio.PizzeriaRepositorio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PizzeriaViewModelTest {

    private lateinit var repo: PizzeriaRepositorio
    private lateinit var vm: PizzeriaViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repo = PizzeriaRepositorio(latenciaMs = 0)
        vm = PizzeriaViewModel(repo)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargarLlenaTodoElEstadoYApagaElIndicador() {
        vm.cargar()
        val e = vm.estado
        assertFalse(e.cargando)
        assertEquals(3, e.clientes.size)
        assertEquals(6, e.productos.size)
        assertEquals(2, e.pedidos.size)
        assertEquals(3, e.repartidores.size)
        assertEquals(1, e.resumen?.pedidosActivos)
    }

    @Test
    fun registrarPedidoValidoActualizaLaListaYAvisa() {
        vm.cargar()
        var resultado: Result<*>? = null
        vm.registrarPedido(vm.estado.clientes[0], vm.estado.productos[1], 2, "Av. Siempre Viva 742") { resultado = it }

        assertTrue(resultado!!.isSuccess)
        assertEquals(3, vm.estado.pedidos.size)
        assertEquals("Pedido #3 registrado", vm.estado.mensaje)
    }

    @Test
    fun registrarPedidoInvalidoInformaElErrorYNoAgrega() {
        vm.cargar()
        var resultado: Result<*>? = null
        vm.registrarPedido(vm.estado.clientes[0], vm.estado.productos[0], 500, "Av. Siempre Viva 742") { resultado = it }

        assertTrue(resultado!!.isFailure)
        assertEquals(2, vm.estado.pedidos.size)
        assertEquals("La cantidad debe estar entre 1 y 100", vm.estado.mensaje)
    }

    @Test
    fun avanzarPedidoCambiaSuEstado() {
        vm.cargar()
        vm.avanzarPedido(2)
        assertEquals(EstadoPedido.LISTO, vm.estado.pedidos.first { it.id == 2 }.estado)
        assertEquals("Pedido #2: Listo para despacho", vm.estado.mensaje)
    }

    @Test
    fun avanzarUnPedidoTerminadoMuestraElMotivo() {
        vm.cargar()
        vm.avanzarPedido(1)
        assertEquals("El pedido #1 ya está entregado", vm.estado.mensaje)
    }

    @Test
    fun cancelarPedidoLoMarcaCanceladoYActualizaElResumen() {
        vm.cargar()
        vm.cancelarPedido(2)
        assertEquals(EstadoPedido.CANCELADO, vm.estado.pedidos.first { it.id == 2 }.estado)
        assertEquals(0, vm.estado.resumen?.pedidosActivos)
        assertEquals(1, vm.estado.resumen?.pedidosCancelados)
    }

    @Test
    fun registrarClienteDuplicadoFallaConMensaje() {
        vm.cargar()
        var resultado: Result<*>? = null
        vm.registrarCliente(vm.estado.clientes[0].copy(nombre = "Otra Persona")) { resultado = it }
        assertTrue(resultado!!.isFailure)
        assertEquals("Ya existe un cliente con ese correo", vm.estado.mensaje)
        assertEquals(3, vm.estado.clientes.size)
    }

    @Test
    fun mensajeMostradoLimpiaElMensaje() {
        vm.cargar()
        vm.avanzarPedido(2)
        vm.mensajeMostrado()
        assertNull(vm.estado.mensaje)
    }
}
