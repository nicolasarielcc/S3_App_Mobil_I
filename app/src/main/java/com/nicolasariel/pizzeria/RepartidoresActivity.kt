package com.nicolasariel.pizzeria

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nicolasariel.pizzeria.ui.PantallaRepartidores
import com.nicolasariel.pizzeria.ui.PizzeriaTema

/** Seguimiento de repartidores: disponibilidad, despacho y entrega de pedidos. */
class RepartidoresActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTema {
                PantallaRepartidores(
                    estado = vm.estado,
                    onAvanzar = { vm.avanzarPedido(it.id) },
                    onVerDetalle = { pedido ->
                        abrir(PedidoDetalleActivity::class.java) {
                            putExtra(PedidoDetalleActivity.EXTRA_ID_PEDIDO, pedido.id)
                        }
                    },
                    onVolver = ::volver,
                    onMensajeMostrado = vm::mensajeMostrado
                )
            }
        }
    }
}
