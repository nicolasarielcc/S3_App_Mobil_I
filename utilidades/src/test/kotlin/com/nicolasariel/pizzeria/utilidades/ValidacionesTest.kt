package com.nicolasariel.pizzeria.utilidades

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun correoValidoSeAcepta() {
        assertTrue(Validaciones.validarCorreo("ana.perez@duoc.cl"))
    }

    @Test
    fun correoInvalidoSeRechaza() {
        assertFalse(Validaciones.validarCorreo("ana.perez@"))
        assertFalse(Validaciones.validarCorreo("sin-arroba.cl"))
    }

    @Test
    fun nombreRechazaNumerosYMuyCorto() {
        assertTrue(Validaciones.validarNombre("María José"))
        assertFalse(Validaciones.validarNombre("Al"))
        assertFalse(Validaciones.validarNombre("Juan123"))
    }

    @Test
    fun telefonoRequiereDiezOMasDigitos() {
        assertTrue(Validaciones.validarTelefono("912345678".padEnd(10, '0')))
        assertTrue(Validaciones.validarTelefono("56912345678"))
        assertFalse(Validaciones.validarTelefono("1234"))
    }

    @Test
    fun formatearTelefonoUsaCodigoPorDefecto() {
        assertEquals("+56 (912) 345-6780", Validaciones.formatearTelefono("9123456780"))
    }

    @Test
    fun formatearTelefonoRespetaCodigoDePais() {
        assertEquals("+54 (911) 234-5678", Validaciones.formatearTelefono("549112345678"))
    }

    @Test
    fun cantidadDentroDelRango() {
        assertTrue(Validaciones.validarCantidad(1))
        assertTrue(Validaciones.validarCantidad(100))
        assertFalse(Validaciones.validarCantidad(0))
        assertFalse(Validaciones.validarCantidad(101))
    }

    @Test
    fun direccionAceptaFormatoHabitualYRechazaVaciaOSimbolos() {
        assertTrue(Validaciones.validarDireccion("Av. Providencia 1234, Depto 5B"))
        assertTrue(Validaciones.validarDireccion("  Los Aromos #45  "))
        assertFalse(Validaciones.validarDireccion("abc"))
        assertFalse(Validaciones.validarDireccion("<script>alert(1)</script>"))
        assertFalse(Validaciones.validarDireccion("x".repeat(81)))
    }
}
