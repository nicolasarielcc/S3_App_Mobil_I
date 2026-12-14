package com.nicolasariel.pizzeria.notificaciones

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nicolasariel.pizzeria.PedidoDetalleActivity
import com.nicolasariel.pizzeria.R
import com.nicolasariel.pizzeria.datos.modelo.EnlacePedido
import com.nicolasariel.pizzeria.datos.modelo.EstadoPedido
import com.nicolasariel.pizzeria.datos.modelo.Pedido

/** Canales y notificaciones de la aplicación (servicio en primer plano, avisos de pedido y de Wi-Fi). */
object Notificaciones {

    const val CANAL_SEGUIMIENTO = "seguimiento_pedidos"
    const val CANAL_ALERTAS = "alertas_pedidos"

    const val ID_SERVICIO = 1
    const val ID_WIFI = 2
    private const val BASE_ID_PEDIDO = 1000

    fun crearCanales(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CANAL_SEGUIMIENTO,
                context.getString(R.string.canal_seguimiento_nombre),
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = context.getString(R.string.canal_seguimiento_descripcion) }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CANAL_ALERTAS,
                context.getString(R.string.canal_alertas_nombre),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = context.getString(R.string.canal_alertas_descripcion) }
        )
    }

    /** Notificación permanente que exige Android mientras el servicio corre en primer plano. */
    fun construirServicio(context: Context): Notification =
        NotificationCompat.Builder(context, CANAL_SEGUIMIENTO)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle("Seguimiento de pedidos activo")
            .setContentText("Te avisaremos cuando un pedido vaya en camino o llegue")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    /**
     * Avisa al cliente del cambio de estado de su pedido. Solo notifica `EN_CAMINO` y `ENTREGADO`;
     * al tocarla abre el detalle mediante el enlace `pizzeria://pedido/{id}`.
     * Devuelve `true` si se publicó la notificación.
     */
    fun notificarPedido(context: Context, pedido: Pedido): Boolean {
        val (titulo, texto) = when (pedido.estado) {
            EstadoPedido.EN_CAMINO -> "Tu pedido #${pedido.id} está en camino" to
                "${pedido.cliente.nombre}, ${pedido.repartidor?.nombre ?: "un repartidor"} va hacia ${pedido.direccion}"
            EstadoPedido.ENTREGADO -> "Tu pedido #${pedido.id} ha llegado" to
                "${pedido.cliente.nombre}, ¡buen provecho!"
            else -> return false
        }
        return publicar(context, BASE_ID_PEDIDO + pedido.id, titulo, texto, abrirPedido(context, pedido.id))
    }

    /** Alerta que muestra el Broadcast Receiver al conectarse a Wi-Fi y sincronizar pedidos. */
    fun alertaSincronizacion(context: Context, pedidosActivos: Int): Boolean = publicar(
        context,
        ID_WIFI,
        "Wi-Fi conectado: pedidos sincronizados",
        "$pedidosActivos ${if (pedidosActivos == 1) "pedido activo sincronizado" else "pedidos activos sincronizados"}",
        null
    )

    /** Intent explícito con enlace de datos, igual al que dispara un enlace externo. */
    fun abrirPedido(context: Context, idPedido: Int): PendingIntent {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(EnlacePedido.construir(idPedido)),
            context,
            PedidoDetalleActivity::class.java
        )
        return PendingIntent.getActivity(
            context,
            idPedido,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    fun puedeNotificar(context: Context): Boolean {
        val permiso = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permiso && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun publicar(
        context: Context,
        id: Int,
        titulo: String,
        texto: String,
        alTocar: PendingIntent?
    ): Boolean {
        if (!puedeNotificar(context)) return false
        val notificacion = NotificationCompat.Builder(context, CANAL_ALERTAS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .apply { alTocar?.let { setContentIntent(it) } }
            .build()
        @Suppress("MissingPermission") // verificado en puedeNotificar()
        NotificationManagerCompat.from(context).notify(id, notificacion)
        return true
    }
}
