package com.nicolasariel.pizzeria.datos.modelo

enum class CategoriaProducto(val etiqueta: String) {
    PIZZA("Pizza"),
    BEBIDA("Bebida"),
    INGREDIENTE("Ingrediente")
}

/**
 * Ciclo de vida de un pedido: `EN_PREPARACION → LISTO → EN_CAMINO → ENTREGADO`.
 * `CANCELADO` es un estado final alcanzable desde cualquier estado no final.
 */
enum class EstadoPedido(val etiqueta: String, val esFinal: Boolean = false) {
    EN_PREPARACION("En preparación"),
    LISTO("Listo para despacho"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado", esFinal = true),
    CANCELADO("Cancelado", esFinal = true);

    /** Siguiente estado del flujo normal, o `null` si el pedido ya terminó. */
    fun siguiente(): EstadoPedido? = when (this) {
        EN_PREPARACION -> LISTO
        LISTO -> EN_CAMINO
        EN_CAMINO -> ENTREGADO
        ENTREGADO, CANCELADO -> null
    }
}

data class Cliente(
    val nombre: String,
    val correo: String,
    val telefono: String
)

data class Repartidor(
    val id: Int,
    val nombre: String,
    val telefono: String,
    val zona: String,
    val disponible: Boolean = true
)

data class Producto(
    val id: Int,
    val nombre: String,
    val categoria: CategoriaProducto,
    val precio: Int
)

data class ItemPedido(
    val producto: Producto,
    val cantidad: Int
) {
    val subtotal: Int get() = producto.precio * cantidad
}

data class Pedido(
    val id: Int,
    val cliente: Cliente,
    val items: List<ItemPedido>,
    val direccion: String,
    val estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val repartidor: Repartidor? = null
) {
    val total: Int get() = items.sumOf { it.subtotal }
}

/** Evento de cambio de un pedido. `anterior` es `null` cuando el pedido acaba de crearse. */
data class CambioPedido(
    val pedido: Pedido,
    val anterior: EstadoPedido?
)

data class Resumen(
    val totalClientes: Int,
    val pedidosActivos: Int,
    val pedidosEntregados: Int,
    val pedidosCancelados: Int,
    val repartidoresDisponibles: Int,
    val ingresos: Int,
    val ultimoCliente: String?,
    val ultimaSincronizacion: String?
)
