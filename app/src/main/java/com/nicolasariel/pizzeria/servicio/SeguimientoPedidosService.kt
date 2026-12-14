package com.nicolasariel.pizzeria.servicio

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.nicolasariel.pizzeria.PizzeriaApp
import com.nicolasariel.pizzeria.notificaciones.Notificaciones
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Service en primer plano que escucha los cambios de estado de los pedidos y envía
 * notificaciones automáticas al cliente cuando su pedido **va en camino** o **ha llegado**.
 *
 * Al ser un foreground service (tipo `dataSync`, con su notificación permanente) sigue
 * funcionando cuando la app está en segundo plano.
 */
class SeguimientoPedidosService : Service() {

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var escucha: Job? = null

    // La constante es de API 29; en 26–28 ServiceCompat ignora el tipo, por lo que es seguro usarla.
    @SuppressLint("InlinedApi")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this,
            Notificaciones.ID_SERVICIO,
            Notificaciones.construirServicio(this),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
        if (escucha?.isActive != true) {
            val repositorio = (application as PizzeriaApp).repositorio
            // Unconfined: la suscripción queda activa de inmediato, sin ventana en la que se pierdan eventos.
            escucha = alcance.launch(Dispatchers.Unconfined) {
                repositorio.cambios.collect { cambio ->
                    try {
                        val publicada = Notificaciones.notificarPedido(this@SeguimientoPedidosService, cambio.pedido)
                        Log.i(TAG, "Pedido #${cambio.pedido.id} -> ${cambio.pedido.estado} (notificación: $publicada)")
                    } catch (e: RuntimeException) {
                        Log.e(TAG, "No se pudo notificar el pedido #${cambio.pedido.id}", e)
                    }
                }
            }
        }
        _activo.value = true
        return START_NOT_STICKY
    }

    /** Android 15 limita los servicios `dataSync`; al agotarse el tiempo se detiene limpiamente. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        stopSelf(startId)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        _activo.value = false
        alcance.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "SeguimientoPedidos"

        private val _activo = MutableStateFlow(false)

        /** `true` mientras el servicio está en ejecución (lo observa la pantalla principal). */
        val activo: StateFlow<Boolean> = _activo.asStateFlow()

        fun iniciar(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, SeguimientoPedidosService::class.java))
        }

        fun detener(context: Context) {
            context.stopService(Intent(context, SeguimientoPedidosService::class.java))
        }
    }
}
