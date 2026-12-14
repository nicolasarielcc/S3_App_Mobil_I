package com.nicolasariel.pizzeria

import com.nicolasariel.pizzeria.datos.repositorio.PizzeriaRepositorio

/** `Application` de las pruebas: igual a la real, pero con un repositorio sin latencia simulada. */
class PizzeriaAppDePrueba : PizzeriaApp() {
    override fun crearRepositorio() = PizzeriaRepositorio(latenciaMs = 0)
}
