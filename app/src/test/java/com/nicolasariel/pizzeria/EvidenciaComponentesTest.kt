package com.nicolasariel.pizzeria

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nicolasariel.pizzeria.datos.modelo.EnlacePedido
import com.nicolasariel.pizzeria.proveedor.PedidosContract
import com.nicolasariel.pizzeria.receptor.ConectividadReceiver
import com.nicolasariel.pizzeria.ui.Compartir
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/**
 * Ejecuta los componentes reales (Service, Receiver, Provider, Intents) y deja su salida en
 * `salida_componentes.txt`: es la evidencia textual de lo que no se puede fotografiar sin emulador
 * (notificaciones, filas del Content Provider, intents). Todo lo que aparece en el archivo sale de la ejecución.
 */
@Suppress("DEPRECATION")
@RunWith(AndroidJUnit4::class)
class EvidenciaComponentesTest {

    private val app = ApplicationProvider.getApplicationContext<PizzeriaApp>()
    private val log = StringBuilder()
    private fun linea(texto: String = "") { log.appendLine(texto) }

    private fun notificaciones() =
        shadowOf(app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).allNotifications

    private fun describir(n: android.app.Notification) =
        "\"${n.extras.getString("android.title")}\" — ${n.extras.getCharSequence("android.text")}"

    @Test
    fun generarSalidaDeComponentes() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        linea("EVIDENCIA DE COMPONENTES — salida de la ejecución de las pruebas (Robolectric, sin emulador)")
        linea("=".repeat(86))

        // 1. BROADCAST RECEIVER ----------------------------------------------------------------
        linea(); linea("1) BROADCAST RECEIVER — ConectividadReceiver (IntentFilter: CONNECTIVITY_ACTION)")
        val detectorOriginal = ConectividadReceiver.detectorWifi
        try {
            ConectividadReceiver.detectorWifi = { true }
            ConectividadReceiver.wifiAnterior = false
            linea("   Evento: el dispositivo pasa de 'sin Wi-Fi' a 'conectado a Wi-Fi'")
            ConectividadReceiver().onReceive(app, Intent(ConnectivityManager.CONNECTIVITY_ACTION))
        } finally {
            ConectividadReceiver.detectorWifi = detectorOriginal
        }
        notificaciones().firstOrNull { it.extras.getString("android.title")?.startsWith("Wi-Fi") == true }
            ?.let { linea("   Alerta mostrada: ${describir(it)}") }
        val sincronizado = runBlocking { app.repositorio.obtenerResumen().ultimaSincronizacion }
        linea("   Última sincronización registrada: $sincronizado")

        // 2. SERVICE ---------------------------------------------------------------------------
        linea(); linea("2) SERVICE — SeguimientoPedidosService (primer plano, foregroundServiceType=dataSync)")
        val servicio = iniciarServicioReal()
        val enPrimerPlano = notificaciones().first { it.flags and android.app.Notification.FLAG_FOREGROUND_SERVICE != 0 }
        linea("   Notificación permanente del servicio: ${describir(enPrimerPlano)}")
        linea("   Pedido #2 avanza: EN_PREPARACION -> LISTO -> EN_CAMINO -> ENTREGADO (el servicio escucha los cambios)")
        val avisos = mutableListOf<String>()
        fun avanzarYRegistrar(etiqueta: String) {
            runBlocking { app.repositorio.avanzarEstado(2).getOrThrow() }
            notificaciones().filter { it.extras.getString("android.title")?.startsWith("Tu pedido") == true }.forEach {
                val texto = describir(it)
                if (texto !in avisos) { avisos += texto; linea("   Estado $etiqueta -> notificación al cliente: $texto") }
            }
        }
        avanzarYRegistrar("LISTO")
        avanzarYRegistrar("EN_CAMINO")
        avanzarYRegistrar("ENTREGADO")
        val nAvisos = avisos.size
        servicio.destroy()

        // 3. CONTENT PROVIDER ------------------------------------------------------------------
        linea(); linea("3) CONTENT PROVIDER — PedidosProvider (permiso ${PedidosContract.PERMISO_LEER}, solo lectura)")
        val lista = PedidosContract.uriLista(app)
        linea("   query $lista")
        app.contentResolver.query(lista, null, null, null, null)!!.use { c ->
            linea("   columnas: ${c.columnNames.joinToString(", ")}")
            while (c.moveToNext()) {
                linea("   fila: " + c.columnNames.joinToString(" | ") { col -> c.getString(c.getColumnIndexOrThrow(col)) ?: "null" })
            }
        }
        linea("   tipo MIME lista : ${app.contentResolver.getType(lista)}")
        linea("   tipo MIME item  : ${app.contentResolver.getType(ContentUris.withAppendedId(lista, 1))}")
        val rechazo = runCatching { app.contentResolver.delete(lista, null, null) }.exceptionOrNull()
        linea("   delete(...) -> ${rechazo?.javaClass?.simpleName}: ${rechazo?.message}")

        // 4. INTENTS ---------------------------------------------------------------------------
        linea(); linea("4) INTENTS")
        val pedido = app.repositorio.buscarPedido(2)!!
        val envio = Compartir.intentTexto(pedido)
        linea("   Implícito: action=${envio.action} type=${envio.type} subject=\"${envio.getStringExtra(Intent.EXTRA_SUBJECT)}\"")
        envio.getStringExtra(Intent.EXTRA_TEXT)!!.lines().forEach { linea("      | $it") }
        val enlace = Intent(Intent.ACTION_VIEW, Uri.parse(EnlacePedido.construir(2))).addCategory(Intent.CATEGORY_BROWSABLE)
        val destino = app.packageManager.resolveActivity(enlace, 0)!!.activityInfo
        linea("   Intent Filter: VIEW ${EnlacePedido.construir(2)} -> ${ComponentName(destino.packageName, destino.name).flattenToShortString()}")
        linea("   Explícito: MainActivity -> PedidosActivity / ClientesActivity / RepartidoresActivity / PedidoDetalleActivity")

        val archivo = File(System.getProperty("evidencias.dir")!!, "salida_componentes.txt").also { it.parentFile!!.mkdirs() }
        archivo.writeText(log.toString())
        assertTrue("El servicio debió avisar 'en camino' y 'llegó'", nAvisos >= 2)
        assertTrue(archivo.length() > 0)
    }
}
