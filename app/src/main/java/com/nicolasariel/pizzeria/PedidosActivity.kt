package com.nicolasariel.pizzeria

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nicolasariel.pizzeria.ui.AccionesPedidos
import com.nicolasariel.pizzeria.ui.Compartir
import com.nicolasariel.pizzeria.ui.PantallaPedidos
import com.nicolasariel.pizzeria.ui.PizzeriaTema

/** Gestión de pedidos: formulario, listado, actualizar/cancelar, compartir y exportar. */
class PedidosActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTema {
                PantallaPedidos(
                    estado = vm.estado,
                    acciones = AccionesPedidos(
                        onRegistrar = { cliente, producto, cantidad, direccion, alTerminar ->
                            vm.registrarPedido(cliente, producto, cantidad, direccion, alTerminar)
                        },
                        onActualizar = { vm.avanzarPedido(it.id) },
                        onCancelar = { vm.cancelarPedido(it.id) },
                        onCompartir = { Compartir.pedido(this, it) },
                        onVerDetalle = { pedido ->
                            abrir(PedidoDetalleActivity::class.java) {
                                putExtra(PedidoDetalleActivity.EXTRA_ID_PEDIDO, pedido.id)
                            }
                        },
                        onExportarCsv = { Compartir.csv(this, vm.estado.pedidos) }
                    ),
                    onVolver = ::volver,
                    onMensajeMostrado = vm::mensajeMostrado
                )
            }
        }
    }
}
