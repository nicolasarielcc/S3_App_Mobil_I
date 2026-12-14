package com.nicolasariel.pizzeria

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.nicolasariel.pizzeria.notificaciones.Notificaciones
import com.nicolasariel.pizzeria.servicio.SeguimientoPedidosService
import com.nicolasariel.pizzeria.ui.PantallaInicio
import com.nicolasariel.pizzeria.ui.PizzeriaTema

/** Pantalla principal: resumen y navegación (intents explícitos) hacia pedidos, clientes y repartidores. */
class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTema {
                val servicioActivo by SeguimientoPedidosService.activo.collectAsState()
                var seguimientoAutomatico by rememberSaveable { mutableStateOf(false) }

                // Al pedir permiso de notificaciones, el servicio arranca igual (con o sin permiso concedido).
                val pedirPermiso = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { SeguimientoPedidosService.iniciar(this@MainActivity) }

                fun activarServicio() {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notificaciones.puedeNotificar(this)) {
                        pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        SeguimientoPedidosService.iniciar(this)
                    }
                }

                // El seguimiento se activa solo la primera vez que se abre la aplicación.
                LaunchedEffect(Unit) {
                    if (!seguimientoAutomatico) {
                        seguimientoAutomatico = true
                        activarServicio()
                    }
                }

                PantallaInicio(
                    estado = vm.estado,
                    servicioActivo = servicioActivo,
                    onCambiarServicio = { activar ->
                        if (activar) activarServicio() else SeguimientoPedidosService.detener(this)
                    },
                    onIrPedidos = { abrir(PedidosActivity::class.java) },
                    onIrClientes = { abrir(ClientesActivity::class.java) },
                    onIrRepartidores = { abrir(RepartidoresActivity::class.java) },
                    onMensajeMostrado = vm::mensajeMostrado
                )
            }
        }
    }
}
