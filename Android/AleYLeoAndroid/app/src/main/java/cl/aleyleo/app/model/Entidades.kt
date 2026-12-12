package cl.aleyleo.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val email: String,
    val nombre: String,
    val direccion: String,
    val claveHash: String,
    val sal: String,
    val rol: String = "CLIENTE",
)

@Entity(tableName = "categorias")
data class Categoria(@PrimaryKey(autoGenerate = true) val id: Int = 0, val nombre: String)

@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val material: String,
    val precio: Long,
    val stock: Int,
    val categoriaId: Int,
    val imagen: String = "vasija",
    val activo: Boolean = true,
)

@Entity(tableName = "favoritos", primaryKeys = ["email", "productoId"])
data class Favorito(val email: String, val productoId: Int)

@Entity(tableName = "carrito", primaryKeys = ["email", "productoId"])
data class ItemCarrito(val email: String, val productoId: Int, val cantidad: Int)

@Entity(tableName = "intentos_compra")
data class IntentoCompra(@PrimaryKey val email: String, val clave: String, val solicitud: String)

@Entity(tableName = "pedidos")
data class Pedido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val fecha: Long = System.currentTimeMillis(),
    val direccion: String,
    val total: Long,
    val estado: String = "RECIBIDO",
    val pago: String = "SIMULADO",
)

// Guardamos una copia del nombre y precio: editar el catálogo no cambia pedidos anteriores.
@Entity(tableName = "detalles")
data class DetallePedido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pedidoId: Int,
    val productoId: Int,
    val nombre: String,
    val precio: Long,
    val cantidad: Int,
)
