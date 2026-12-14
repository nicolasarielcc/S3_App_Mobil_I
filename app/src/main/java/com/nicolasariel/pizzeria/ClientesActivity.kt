package com.nicolasariel.pizzeria

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nicolasariel.pizzeria.ui.PantallaClientes
import com.nicolasariel.pizzeria.ui.PizzeriaTema

/** Registro y listado de clientes. */
class ClientesActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTema {
                PantallaClientes(
                    estado = vm.estado,
                    onRegistrar = vm::registrarCliente,
                    onVolver = ::volver,
                    onMensajeMostrado = vm::mensajeMostrado
                )
            }
        }
    }
}
