package com.nicolasariel.pizzeria

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import com.nicolasariel.pizzeria.ui.PizzeriaViewModel
import com.nicolasariel.pizzeria.ui.fabricaPizzeriaViewModel

/**
 * Base de las Activities: entrega un [PizzeriaViewModel] que usa el repositorio compartido de
 * [PizzeriaApp] y recarga los datos al volver a primer plano (otro componente pudo cambiarlos).
 */
abstract class BaseActivity : ComponentActivity() {

    protected val app: PizzeriaApp get() = application as PizzeriaApp

    protected val vm: PizzeriaViewModel by viewModels { fabricaPizzeriaViewModel(app.repositorio) }

    override fun onStart() {
        super.onStart()
        vm.cargar()
    }

    /** Navegación con intent **explícito** hacia otra Activity de la aplicación. */
    protected fun abrir(destino: Class<*>, configurar: Intent.() -> Unit = {}) {
        startActivity(Intent(this, destino).apply(configurar))
    }

    /**
     * Vuelve a la pantalla anterior; si esta Activity abrió una tarea nueva (p. ej. desde una
     * notificación o un enlace externo) lleva primero a la pantalla principal.
     */
    protected fun volver() {
        if (isTaskRoot) startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
