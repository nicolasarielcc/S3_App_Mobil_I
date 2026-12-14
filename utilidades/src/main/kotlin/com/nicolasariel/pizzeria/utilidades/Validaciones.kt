package com.nicolasariel.pizzeria.utilidades

/**
 * Validaciones de entrada para el formulario de clientes y pedidos.
 * Adaptadas de la solución de S1 (regex y rangos).
 */
object Validaciones {

    const val CANTIDAD_MINIMA = 1
    const val CANTIDAD_MAXIMA = 100
    const val CODIGO_PAIS_POR_DEFECTO = "56"

    private val REGEX_CORREO = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_NOMBRE = Regex("^[\\p{L} .'-]{3,60}$")
    private val REGEX_DIRECCION = Regex("^[\\p{L}\\p{N} .,#°'/-]{5,80}$")

    /** Correo con formato `nombre@dominio.com`. */
    fun validarCorreo(correo: String): Boolean = REGEX_CORREO.matches(correo.trim())

    /** Nombre de 3 a 60 caracteres, solo letras, espacios y signos básicos. */
    fun validarNombre(nombre: String): Boolean = REGEX_NOMBRE.matches(nombre.trim())

    /** Teléfono con 10 dígitos o con código de país (11 o 12 dígitos). */
    fun validarTelefono(telefono: String): Boolean =
        telefono.count { it.isDigit() } in 10..12

    /** Dirección de entrega de 5 a 80 caracteres (letras, números y signos de dirección). */
    fun validarDireccion(direccion: String): Boolean = REGEX_DIRECCION.matches(direccion.trim())

    /** Cantidad dentro del rango permitido (1 a 100). */
    fun validarCantidad(cantidad: Int): Boolean = cantidad in CANTIDAD_MINIMA..CANTIDAD_MAXIMA

    /** Normaliza el teléfono al formato `+XX (XXX) XXX-XXXX`. */
    fun formatearTelefono(telefono: String): String {
        val digitos = telefono.filter { it.isDigit() }
        val codigoPais = if (digitos.length > 10) digitos.dropLast(10) else CODIGO_PAIS_POR_DEFECTO
        val resto = digitos.takeLast(10)
        return "+$codigoPais (${resto.substring(0, 3)}) ${resto.substring(3, 6)}-${resto.substring(6, 10)}"
    }
}
