package com.nicolasariel.pizzeria

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nicolasariel.pizzeria.notificaciones.Notificaciones
import com.nicolasariel.pizzeria.servicio.SeguimientoPedidosService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

/** Integración Service ↔ repositorio ↔ notificaciones, con el servicio realmente creado e iniciado. */
@RunWith(AndroidJUnit4::class)
class SeguimientoPedidosServiceTest {

    private val app = ApplicationProvider.getApplicationContext<PizzeriaApp>()
    private val notificaciones get() = shadowOf(app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)

    private fun iniciarServicio() = Robolectric
        .buildService(SeguimientoPedidosService::class.java, Intent(app, SeguimientoPedidosService::class.java))
        .create()
        .startCommand(0, 1)

    private fun titulo(id: Int): String? =
        notificaciones.getNotification(id)?.extras?.getString("android.title")

    private suspend fun nuevoPedido() =
        app.repositorio.registrarPedido("ana.perez@duoc.cl", 1, 1, "Av. Siempre Viva 742").getOrThrow()

    @Test
    fun arrancaEnPrimerPlanoConSuNotificacionPermanenteYTipoDataSync() {
        val controlador = iniciarServicio()
        val sombra = shadowOf(controlador.get())

        assertEquals(Notificaciones.ID_SERVICIO, sombra.lastForegroundNotificationId)
        assertEquals(Notificaciones.CANAL_SEGUIMIENTO, sombra.lastForegroundNotification.channelId)
        assertTrue(SeguimientoPedidosService.activo.value)
        controlador.destroy()
    }

    @Test
    fun avisaCuandoElPedidoVaEnCaminoYCuandoLlega() = runBlocking<Unit> {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val controlador = iniciarServicio()
        val pedido = nuevoPedido()
        val id = 1000 + pedido.id

        app.repositorio.avanzarEstado(pedido.id).getOrThrow() // LISTO: sin aviso
        assertNull("LISTO no debe notificar", titulo(id))

        app.repositorio.avanzarEstado(pedido.id).getOrThrow() // EN_CAMINO
        assertEquals("Tu pedido #${pedido.id} está en camino", titulo(id))
        val enCamino = notificaciones.getNotification(id)
        assertEquals(Notificaciones.CANAL_ALERTAS, enCamino.channelId)
        assertTrue(enCamino.extras.getCharSequence("android.text").toString().contains("Diego Rojas"))

        app.repositorio.avanzarEstado(pedido.id).getOrThrow() // ENTREGADO
        assertEquals("Tu pedido #${pedido.id} ha llegado", titulo(id))
        controlador.destroy()
    }

    @Test
    fun alTocarLaNotificacionAbreElDetalleConElEnlaceDelPedido() = runBlocking<Unit> {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val controlador = iniciarServicio()
        val pedido = nuevoPedido()
        repeat(2) { app.repositorio.avanzarEstado(pedido.id).getOrThrow() }

        val intent = shadowOf(notificaciones.getNotification(1000 + pedido.id).contentIntent).savedIntent
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals(Uri.parse("pizzeria://pedido/${pedido.id}"), intent.data)
        assertEquals(PedidoDetalleActivity::class.java.name, intent.component!!.className)
        controlador.destroy()
    }

    @Test
    fun sinPermisoDeNotificacionesNoPublicaPeroNoFalla() = runBlocking<Unit> {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val controlador = iniciarServicio()
        val pedido = nuevoPedido()
        repeat(2) { app.repositorio.avanzarEstado(pedido.id).getOrThrow() }

        assertNull(titulo(1000 + pedido.id))
        assertTrue("El servicio debe seguir activo", SeguimientoPedidosService.activo.value)
        controlador.destroy()
    }

    @Test
    fun iniciarDosVecesNoDuplicaLosAvisos() = runBlocking<Unit> {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val controlador = iniciarServicio()
        controlador.startCommand(0, 2)
        val pedido = nuevoPedido()
        repeat(2) { app.repositorio.avanzarEstado(pedido.id).getOrThrow() }

        // Una sola notificación por pedido (mismo id) aunque se haya iniciado dos veces.
        assertEquals(1, notificaciones.allNotifications.count { it.extras.getString("android.title")?.contains("en camino") == true })
        controlador.destroy()
    }

    @Test
    fun alDetenerseDejaDeNotificarYSeMarcaInactivo() = runBlocking<Unit> {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val controlador = iniciarServicio()
        controlador.destroy()
        assertFalse(SeguimientoPedidosService.activo.value)

        val pedido = nuevoPedido()
        repeat(2) { app.repositorio.avanzarEstado(pedido.id).getOrThrow() }
        assertNull(titulo(1000 + pedido.id))
    }

    @Test
    fun alAgotarseElTiempoDeAndroid15SeDetieneSolo() {
        val controlador = iniciarServicio()
        controlador.get().onTimeout(1, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        assertTrue(shadowOf(controlador.get()).isStoppedBySelf)
        controlador.destroy()
    }

    @Test
    fun noEsEnlazable() {
        val controlador = iniciarServicio()
        assertNull(controlador.get().onBind(Intent()))
        assertNotNull(controlador.get())
        controlador.destroy()
    }
}
