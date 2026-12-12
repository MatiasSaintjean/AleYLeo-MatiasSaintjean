package cl.aleyleo.app.model

object Reglas {
    fun subtotal(precio: Long, cantidad: Int): Long {
        require(precio in 1..10000000 && cantidad in 1..999) { "Precio o cantidad inválidos" }
        return precio * cantidad
    }

    fun idQr(texto: String): Int? =
        Regex("^ALELEO:([1-9][0-9]*)$")
            .matchEntire(texto.trim())
            ?.groupValues
            ?.get(1)
            ?.toIntOrNull()

    fun siguienteEstado(actual: String): String? =
        when (actual) {
            "RECIBIDO" -> "EN_PREPARACION"
            "EN_PREPARACION" -> "FINALIZADO"
            else -> null
        }
}
