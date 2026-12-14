package com.nicolasariel.pizzeria

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nicolasariel.pizzeria.servicio.SeguimientoPedidosService
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/** Intents explícitos, implícitos e Intent Filter, ejercitados desde la UI real. */
@RunWith(AndroidJUnit4::class)
class NavegacionIntentsTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = ApplicationProvider.getApplicationContext<PizzeriaApp>()

    @Before
    fun permitirNotificaciones() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    // ---------------------------------------------------------------- pantalla principal

    @Test
    fun pantallaPrincipalMuestraLogoResumenYBotones() {
        lanzar<MainActivity>(compose)
        compose.onNodeWithTag("logo").assertIsDisplayed()
        compose.onNodeWithTag("resumen_texto").assertIsDisplayed()
        compose.onNodeWithText("Hoy hay 1 pedido activo y 3 repartidores disponibles.", substring = true).assertIsDisplayed()
        listOf("btn_pedidos", "btn_clientes", "btn_repartidores").forEach {
            compose.onNodeWithTag(it).assertIsDisplayed()
        }
    }

    @Test
    fun botonPedidosAbreLaActivityDePedidosConIntentExplicito() {
        val escenario = lanzar<MainActivity>(compose)
        compose.onNodeWithTag("btn_pedidos").performClick()
        val intent = escenario.siguienteIntent()!!
        assertEquals(PedidosActivity::class.java.name, intent.component!!.className)
        assertNull("Es explícito: no lleva acción", intent.action)
    }

    @Test
    fun botonClientesAbreLaActivityDeClientes() {
        val escenario = lanzar<MainActivity>(compose)
        compose.onNodeWithTag("btn_clientes").performClick()
        assertEquals(ClientesActivity::class.java.name, escenario.siguienteIntent()!!.component!!.className)
    }

    @Test
    fun botonRepartidoresAbreLaActivityDeRepartidores() {
        val escenario = lanzar<MainActivity>(compose)
        compose.onNodeWithTag("btn_repartidores").performClick()
        assertEquals(RepartidoresActivity::class.java.name, escenario.siguienteIntent()!!.component!!.className)
    }

    // ---------------------------------------------------------------- service

    @Test
    fun alAbrirLaAppIniciaElServicioEnPrimerPlano() {
        lanzar<MainActivity>(compose)
        val servicio = shadowOf(app).nextStartedService
        assertNotNull("Debe iniciar el servicio de seguimiento", servicio)
        assertEquals(SeguimientoPedidosService::class.java.name, servicio.component!!.className)
    }

    @Test
    fun elInterruptorMuestraElServicioActivoYLoDetiene() {
        val servicio = iniciarServicioReal() // estado real: SeguimientoPedidosService.activo == true
        lanzar<MainActivity>(compose)
        compose.onNodeWithText("Servicio activo", substring = true).assertIsDisplayed()

        compose.onNodeWithTag("switch_servicio").performClick()
        compose.waitForIdle()

        val detenido = shadowOf(app).nextStoppedService
        assertNotNull(detenido)
        assertEquals(SeguimientoPedidosService::class.java.name, detenido.component!!.className)
        servicio.destroy()
    }

    // ---------------------------------------------------------------- implícitos y explícito con extras

    @Test
    fun compartirPedidoLanzaIntentImplicitoDeTextoPlano() {
        val escenario = lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "btn_compartir_2").performClick()

        val chooser = escenario.siguienteIntent()!!
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        val envio = chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertEquals(Intent.ACTION_SEND, envio.action)
        assertEquals("text/plain", envio.type)
        assertNull("Implícito: sin componente de destino", envio.component)
        assertEquals("Pedido #2 - Pizzería", envio.getStringExtra(Intent.EXTRA_SUBJECT))
        val texto = envio.getStringExtra(Intent.EXTRA_TEXT)!!
        assertTrue(texto.contains("Luis Soto"))
        assertTrue(texto.contains("Los Aromos 45, Ñuñoa"))
        assertTrue(texto.endsWith("pizzeria://pedido/2"))
    }

    @Test
    fun exportarCsvComparteUnArchivoConPermisoTemporalDeLectura() {
        val escenario = lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "btn_exportar_csv").performClick()

        val chooser = escenario.siguienteIntent()!!
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        val envio = chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertEquals("text/csv", envio.type)
        assertTrue(envio.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)

        val uri = envio.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)!!
        assertEquals("content", uri.scheme)
        assertEquals("${app.packageName}.archivos", uri.authority)

        val archivo = File(app.cacheDir, "exportaciones").listFiles()!!.single { it.name == uri.lastPathSegment }
        val lineas = archivo.readLines()
        assertEquals("id;cliente;correo;productos;estado;total;direccion;repartidor", lineas[0])
        assertEquals(3, lineas.size) // encabezado + 2 pedidos
        assertTrue(lineas[1].contains("Luis Soto"))
    }

    @Test
    fun verDetalleAbreLaActivityDeDetalleConElIdComoExtra() {
        val escenario = lanzar<PedidosActivity>(compose)
        compose.irA("lista_pedidos", "btn_detalle_2").performClick()

        val intent = escenario.siguienteIntent()!!
        assertEquals(PedidoDetalleActivity::class.java.name, intent.component!!.className)
        assertEquals(2, intent.getIntExtra(PedidoDetalleActivity.EXTRA_ID_PEDIDO, -1))
    }

    // ---------------------------------------------------------------- intent filter (enlace externo)

    private fun enlace(id: String) =
        Intent(Intent.ACTION_VIEW, Uri.parse("pizzeria://pedido/$id")).addCategory(Intent.CATEGORY_BROWSABLE)

    /** Resuelve el intent igual que el sistema al tocar un enlace y lo lanza en la Activity elegida. */
    private fun abrirEnlace(id: String) = lanzar<PedidoDetalleActivity>(
        compose,
        enlace(id).setComponent(app.packageManager.resolveActivity(enlace(id), 0)!!.activityInfo.let {
            android.content.ComponentName(it.packageName, it.name)
        })
    )

    @Test
    fun enlaceExternoAbreElDetalleDelPedidoIndicado() {
        abrirEnlace("2")
        compose.onNodeWithText("Pedido #2").assertIsDisplayed()
        compose.onNodeWithTag("detalle_pedido").assertIsDisplayed()
        compose.onNodeWithText("Luis Soto").assertIsDisplayed()
        compose.onNodeWithTag("detalle_estado").assertIsDisplayed()
        compose.onNodeWithText("Los Aromos 45, Ñuñoa").assertIsDisplayed()
    }

    @Test
    fun enlaceConPedidoInexistenteInformaQueNoSeEncontro() {
        abrirEnlace("999")
        compose.onNodeWithTag("pedido_no_encontrado").assertIsDisplayed()
    }

    @Test
    fun volverDesdeUnEnlaceExternoLlevaALaPantallaPrincipal() {
        val escenario = abrirEnlace("2")
        compose.onNodeWithTag("btn_volver").performClick()

        val intent = escenario.siguienteIntent()!!
        assertEquals(MainActivity::class.java.name, intent.component!!.className)
    }

    @Test
    fun compartirDesdeElDetalleUsaElMismoIntentImplicito() {
        val escenario = abrirEnlace("1")
        compose.onNodeWithTag("btn_compartir_detalle").performClick()

        val envio = escenario.siguienteIntent()!!.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertEquals(Intent.ACTION_SEND, envio.action)
        assertTrue(envio.getStringExtra(Intent.EXTRA_TEXT)!!.contains("Ana Pérez"))
    }

    @Test
    fun actualizarDesdeElDetalleAvanzaElEstadoYSeVeEnElRepositorio() {
        abrirEnlace("2")
        compose.onNodeWithTag("btn_actualizar_detalle").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Listo para despacho").assertIsDisplayed()
        assertEquals("LISTO", app.repositorio.buscarPedido(2)!!.estado.name)
    }
}
