package com.nicolasariel.pizzeria

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.github.takahirom.roborazzi.captureRoboImage
import com.nicolasariel.pizzeria.receptor.ConectividadReceiver
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renderiza la UI real con los gráficos nativos de Robolectric. Siempre comprueba que la pantalla
 * se dibuja (no queda en blanco); con `-Pevidencias` además guarda los PNG en `docs/evidencias/`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CapturasEvidenciaTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = ApplicationProvider.getApplicationContext<PizzeriaApp>()

    @Before
    fun permitirNotificaciones() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun capturar(nombre: String) {
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        val archivo = File(System.getProperty("evidencias.dir")!!, "$nombre.png").also { it.parentFile!!.mkdirs() }
        // Roborazzi dibuja la UI real en un PNG (captureToImage de Compose se bloquea bajo Robolectric).
        compose.onRoot().captureRoboImage(archivo.path)

        assertTrue("No se generó la captura '$nombre'", archivo.exists() && archivo.length() > 0)
        val imagen = BitmapFactory.decodeFile(archivo.path)
        val colores = HashSet<Int>()
        for (x in 0 until imagen.width step 7) for (y in 0 until imagen.height step 7) colores += imagen.getPixel(x, y)
        assertTrue("La captura '$nombre' parece en blanco (${colores.size} colores)", colores.size > 8)
    }

    private fun desplazarA(lista: String, etiqueta: String) {
        compose.onNodeWithTag(lista).performScrollToNode(hasTestTag(etiqueta))
        compose.waitForIdle()
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun telefono() {
        val servicio = iniciarServicioReal()
        lanzar<MainActivity>(compose)
        capturar("01_inicio_telefono")
        servicio.destroy()
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun telefonoPedidosFormulario() {
        lanzar<PedidosActivity>(compose)
        capturar("02_pedidos_formulario_telefono")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun telefonoPedidosValidacionEnTiempoReal() {
        lanzar<PedidosActivity>(compose)
        compose.onNodeWithTag("campo_cantidad").performTextReplacement("0")
        compose.onNodeWithTag("campo_direccion").performTextInput("ab")
        capturar("03_pedidos_validacion_telefono")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun telefonoPedidosListado() {
        runBlocking { repeat(2) { app.repositorio.avanzarEstado(2).getOrThrow() } } // pedido #2 en camino
        lanzar<PedidosActivity>(compose)
        desplazarA("lista_pedidos", "pedido_2")
        capturar("04_pedidos_listado_telefono")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun telefonoClientes() {
        lanzar<ClientesActivity>(compose)
        capturar("05_clientes_telefono")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun telefonoRepartidores() {
        runBlocking { repeat(2) { app.repositorio.avanzarEstado(2).getOrThrow() } }
        lanzar<RepartidoresActivity>(compose)
        capturar("06_repartidores_telefono")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun telefonoDetalleDesdeEnlaceExterno() {
        val enlace = Intent(Intent.ACTION_VIEW, Uri.parse("pizzeria://pedido/2")).addCategory(Intent.CATEGORY_BROWSABLE)
        val destino = app.packageManager.resolveActivity(enlace, 0)!!.activityInfo
        lanzar<PedidoDetalleActivity>(compose, enlace.setComponent(ComponentName(destino.packageName, destino.name)))
        capturar("07_detalle_enlace_externo_telefono")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tabletInicio() {
        val servicio = iniciarServicioReal()
        lanzar<MainActivity>(compose)
        capturar("08_inicio_tablet")
        servicio.destroy()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tabletPedidos() {
        lanzar<PedidosActivity>(compose)
        capturar("09_pedidos_tablet")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xxhdpi")
    fun receiverYServicioEnAccion() {
        // Evento real de conectividad: sin Wi-Fi -> con Wi-Fi. El receiver sincroniza y la pantalla lo refleja.
        val detectorOriginal = ConectividadReceiver.detectorWifi
        try {
            ConectividadReceiver.detectorWifi = { true }
            ConectividadReceiver.wifiAnterior = false
            val evento = Intent(android.net.ConnectivityManager.CONNECTIVITY_ACTION)
            ConectividadReceiver().onReceive(app, evento)
        } finally {
            ConectividadReceiver.detectorWifi = detectorOriginal
        }
        val servicio = iniciarServicioReal()
        lanzar<MainActivity>(compose)
        capturar("11_receiver_y_servicio_en_accion")
        servicio.destroy()
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-night-xxhdpi")
    fun temaOscuro() {
        val servicio = iniciarServicioReal()
        lanzar<MainActivity>(compose)
        capturar("10_inicio_tema_oscuro")
        servicio.destroy()
    }
}
