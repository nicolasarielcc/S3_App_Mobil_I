package com.nicolasariel.pizzeria

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nicolasariel.pizzeria.datos.modelo.EnlacePedido
import com.nicolasariel.pizzeria.ui.Compartir
import com.nicolasariel.pizzeria.ui.PantallaDetallePedido
import com.nicolasariel.pizzeria.ui.PizzeriaTema

/**
 * Detalle/confirmación de un pedido. Se abre con un intent explícito (extra [EXTRA_ID_PEDIDO]),
 * desde una notificación o desde un enlace externo `pizzeria://pedido/{id}` (Intent Filter).
 */
class PedidoDetalleActivity : BaseActivity() {

    private var idPedido by mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        idPedido = leerId(intent)
        setContent {
            PizzeriaTema {
                PantallaDetallePedido(
                    idPedido = idPedido,
                    estado = vm.estado,
                    onCompartir = { Compartir.pedido(this, it) },
                    onActualizar = { vm.avanzarPedido(it.id) },
                    onVolver = ::volver,
                    onMensajeMostrado = vm::mensajeMostrado
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        idPedido = leerId(intent)
    }

    /** El id viene del enlace de datos (`pizzeria://pedido/7`) o del extra del intent explícito. */
    private fun leerId(intent: Intent): Int? =
        EnlacePedido.extraerId(intent.dataString)
            ?: intent.getIntExtra(EXTRA_ID_PEDIDO, -1).takeIf { it > 0 }

    companion object {
        const val EXTRA_ID_PEDIDO = "com.nicolasariel.pizzeria.extra.ID_PEDIDO"
    }
}
