package com.nicolasariel.pizzeria

import android.app.Application
import com.nicolasariel.pizzeria.datos.repositorio.PizzeriaRepositorio
import com.nicolasariel.pizzeria.notificaciones.Notificaciones
import com.nicolasariel.pizzeria.proveedor.PedidosContract
import com.nicolasariel.pizzeria.receptor.ConectividadReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Punto de entrada de la aplicación. Mantiene la **única instancia** del repositorio que usan
 * las Activities, el Service, el Content Provider y el Broadcast Receiver (todos los crea el
 * sistema, por lo que no pueden recibir dependencias por constructor).
 */
open class PizzeriaApp : Application() {

    /** Fuente de verdad compartida por todos los componentes. */
    val repositorio: PizzeriaRepositorio by lazy { crearRepositorio() }

    /** Punto de extensión para que las pruebas usen un repositorio sin latencia simulada. */
    protected open fun crearRepositorio(): PizzeriaRepositorio = PizzeriaRepositorio()

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var receiver: ConectividadReceiver? = null

    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanales(this)
        receiver = ConectividadReceiver.registrar(this)

        // Cada alta o cambio de estado avisa a quienes observan el Content Provider.
        alcance.launch {
            repositorio.cambios.collect {
                contentResolver.notifyChange(PedidosContract.uriLista(this@PizzeriaApp), null)
            }
        }
    }
}
