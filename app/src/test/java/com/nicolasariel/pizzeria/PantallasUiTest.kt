package com.nicolasariel.pizzeria

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nicolasariel.pizzeria.datos.modelo.EstadoPedido
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Formulario con validación en tiempo real, listado dinámico y acciones actualizar/cancelar. */
@RunWith(AndroidJUnit4::class)
class PantallasUiTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = ApplicationProvider.getApplicationContext<PizzeriaApp>()

    private val errorDireccion = "De 5 a 80 caracteres: letras, números y . , # - /"

    // ---------------------------------------------------------------- formulario de pedido

    @Test
    fun elBotonConfirmarEstaDeshabilitadoHastaIngresarUnaDireccionValida() {
        lanzar<PedidosActivity>(compose)
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsNotEnabled()

        compose.onNodeWithTag("campo_direccion").performTextInput("ab")
        compose.onNodeWithText(errorDireccion).assertIsDisplayed()
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsNotEnabled()

        compose.onNodeWithTag("campo_direccion").performTextReplacement("Av. Siempre Viva 742")
        compose.onNodeWithText(errorDireccion).assertDoesNotExist()
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsEnabled()
    }

    @Test
    fun laCantidadSeValidaMientrasSeEscribe() {
        lanzar<PedidosActivity>(compose)
        compose.onNodeWithTag("campo_direccion").performTextInput("Av. Siempre Viva 742")
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsEnabled()

        compose.onNodeWithTag("campo_cantidad").performTextReplacement("0")
        compose.onNodeWithText("Ingrese un número entre 1 y 100").assertIsDisplayed()
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsNotEnabled()

        compose.onNodeWithTag("campo_cantidad").performTextReplacement("101")
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsNotEnabled()

        compose.onNodeWithTag("campo_cantidad").performTextClearance()
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsNotEnabled()

        compose.onNodeWithTag("campo_cantidad").performTextReplacement("100")
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsEnabled()
    }

    @Test
    fun soloAceptaDigitosEnLaCantidad() {
        lanzar<PedidosActivity>(compose)
        compose.onNodeWithTag("campo_cantidad").performTextReplacement("1a2b")
        compose.onNodeWithTag("campo_cantidad").assertTextContains("12")
    }

    @Test
    fun confirmarUnPedidoLoAgregaAlListadoYLimpiaElFormulario() {
        lanzar<PedidosActivity>(compose)
        compose.onNodeWithTag("campo_cantidad").performTextReplacement("3")
        compose.onNodeWithTag("campo_direccion").performTextInput("Av. Siempre Viva 742")
        compose.onNodeWithTag("btn_confirmar_pedido").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Pedido #3 registrado").assertIsDisplayed()
        compose.irA("lista_pedidos", "estado_3").assertTextEquals("Pedido #3 · En preparación")
        val creado = app.repositorio.buscarPedido(3)!!
        assertEquals("Av. Siempre Viva 742", creado.direccion)
        assertEquals(3, creado.items.single().cantidad)

        compose.onNodeWithTag("campo_direccion").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(""))
        )
        compose.onNodeWithTag("btn_confirmar_pedido").assertIsNotEnabled()
    }

    // ---------------------------------------------------------------- listado: actualizar y cancelar

    @Test
    fun cadaElementoMuestraClienteEstadoYBotones() {
        lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "pedido_2")
        compose.assertTarjetaContiene("pedido_2", "Luis Soto", "Total: \$15.570", "Siguiente paso: Listo para despacho")
        compose.onNodeWithTag("estado_2").assertTextEquals("Pedido #2 · En preparación")
        compose.onNodeWithTag("btn_actualizar_2").assertIsEnabled()
        compose.onNodeWithTag("btn_cancelar_2").assertIsEnabled()
    }

    @Test
    fun actualizarAvanzaElPedidoPorTodoElFlujoYAsignaRepartidor() {
        lanzar<PedidosActivity>(compose)
        val esperados = listOf("Listo para despacho", "En camino", "Entregado")
        esperados.forEach { etiqueta ->
            compose.irA("lista_pedidos", "btn_actualizar_2").performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("estado_2").assertTextEquals("Pedido #2 · $etiqueta")
        }
        assertNotNull(app.repositorio.buscarPedido(2)!!.repartidor)
        compose.onNodeWithTag("btn_actualizar_2").assertIsNotEnabled()
        compose.onNodeWithTag("btn_cancelar_2").assertIsNotEnabled()
    }

    @Test
    fun cancelarPideConfirmacionYNoCancelaSiSeDice_No() {
        lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "btn_cancelar_2").performClick()
        compose.onNodeWithText("Cancelar pedido #2").assertIsDisplayed()

        compose.onNodeWithText("No").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Cancelar pedido #2").assertDoesNotExist()
        assertEquals(EstadoPedido.EN_PREPARACION, app.repositorio.buscarPedido(2)!!.estado)
    }

    @Test
    fun cancelarConConfirmacionMarcaElPedidoCancelado() {
        lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "btn_cancelar_2").performClick()
        compose.onNodeWithTag("btn_confirmar_cancelar").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Pedido #2 cancelado").assertIsDisplayed()
        compose.onNodeWithTag("estado_2").assertTextEquals("Pedido #2 · Cancelado")
        compose.onNodeWithTag("btn_actualizar_2").assertIsNotEnabled()
        assertEquals(EstadoPedido.CANCELADO, app.repositorio.buscarPedido(2)!!.estado)
    }

    @Test
    fun unPedidoEntregadoNoSePuedeActualizarNiCancelar() {
        lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "estado_1").assertTextEquals("Pedido #1 · Entregado")
        compose.onNodeWithTag("btn_actualizar_1").assertIsNotEnabled()
        compose.onNodeWithTag("btn_cancelar_1").assertIsNotEnabled()
    }

    @Test
    fun despachaSinRepartidoresLibresMuestraElMotivo() {
        runBlocking {
            // Ocupa a los 3 repartidores con pedidos en camino.
            repeat(3) {
                val id = app.repositorio.registrarPedido("ana.perez@duoc.cl", 1, 1, "Av. Siempre Viva 742").getOrThrow().id
                repeat(2) { app.repositorio.avanzarEstado(id).getOrThrow() }
            }
        }
        lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "btn_actualizar_2").performClick() // LISTO
        compose.waitForIdle()
        compose.irA("lista_pedidos", "btn_actualizar_2").performClick() // sin repartidores
        compose.waitForIdle()

        compose.onNodeWithText("No hay repartidores disponibles").assertIsDisplayed()
        compose.onNodeWithTag("estado_2").assertTextEquals("Pedido #2 · Listo para despacho")
    }

    // ---------------------------------------------------------------- clientes

    @Test
    fun clientesValidaCorreoYTelefonoEnTiempoReal() {
        lanzar<ClientesActivity>(compose)
        compose.onNodeWithTag("btn_registrar_cliente").assertIsNotEnabled()

        compose.onNodeWithTag("campo_nombre").performTextInput("Pedro Gil")
        compose.onNodeWithTag("campo_correo").performTextInput("pedro@")
        compose.onNodeWithText("Formato: nombre@dominio.com").assertIsDisplayed()
        compose.onNodeWithTag("campo_telefono").performTextInput("123")
        compose.onNodeWithText("Entre 10 y 12 dígitos").assertIsDisplayed()
        compose.onNodeWithTag("btn_registrar_cliente").assertIsNotEnabled()

        compose.onNodeWithTag("campo_correo").performTextReplacement("pedro.gil@duoc.cl")
        compose.onNodeWithTag("campo_telefono").performTextReplacement("9111111111")
        compose.onNodeWithTag("btn_registrar_cliente").assertIsEnabled()
    }

    @Test
    fun registrarClienteLoAgregaConTelefonoFormateado() {
        lanzar<ClientesActivity>(compose)
        compose.onNodeWithTag("campo_nombre").performTextInput("Pedro Gil")
        compose.onNodeWithTag("campo_correo").performTextInput("pedro.gil@duoc.cl")
        compose.onNodeWithTag("campo_telefono").performTextInput("9111111111")
        compose.onNodeWithTag("btn_registrar_cliente").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Cliente registrado correctamente").assertIsDisplayed()
        compose.irA("lista_clientes", "cliente_pedro.gil@duoc.cl")
        compose.assertTarjetaContiene("cliente_pedro.gil@duoc.cl", "Pedro Gil", "+56 (911) 111-1111")
    }

    // ---------------------------------------------------------------- repartidores

    @Test
    fun repartidoresDespachaYLuegoEntregaUnPedidoListo() {
        runBlocking { app.repositorio.avanzarEstado(2).getOrThrow() } // LISTO
        lanzar<RepartidoresActivity>(compose)

        compose.irA("lista_repartidores", "btn_despachar_2").performClick()
        compose.waitForIdle()
        compose.irA("lista_repartidores", "btn_entregar_2").assertIsDisplayed()
        assertEquals(EstadoPedido.EN_CAMINO, app.repositorio.buscarPedido(2)!!.estado)
        assertEquals(2, app.repositorio.let { runBlocking { it.obtenerRepartidores() } }.count { it.disponible })

        compose.onNodeWithTag("btn_entregar_2").performClick()
        compose.waitForIdle()
        assertEquals(EstadoPedido.ENTREGADO, app.repositorio.buscarPedido(2)!!.estado)
        assertEquals(3, runBlocking { app.repositorio.obtenerRepartidores() }.count { it.disponible })
    }

    @Test
    fun repartidoresMuestraDisponibilidadDeCadaUno() {
        lanzar<RepartidoresActivity>(compose)
        compose.irA("lista_repartidores", "repartidor_1")
        compose.assertTarjetaContiene("repartidor_1", "Diego Rojas", "Zona Centro", "Disponible")
    }
}
