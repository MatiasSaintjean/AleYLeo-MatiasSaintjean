package cl.aleyleo.app.repository

import androidx.room.withTransaction
import cl.aleyleo.app.database.AppDatabase
import cl.aleyleo.app.model.*
import com.google.gson.Gson
import java.util.UUID
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

internal class TiendaRepository(private val db: AppDatabase, private val api: TiendaApi = TiendaApi.crear()) {
    val dao = db.tiendaDao()
    private var sesion: Sesion? = null
    private val gson = Gson()

    suspend fun catalogo(): Pair<List<Categoria>, List<Producto>> = coroutineScope {
        val categorias = async { api.categorias() }
        val productos = async { api.productos().map { it.producto() } }
        categorias.await().sortedBy { it.nombre } to productos.await()
    }

    suspend fun login(email: String, clave: String): Usuario =
        abrirSesion(api.login(LoginDatos(email.trim(), clave)))

    suspend fun registrar(email: String, nombre: String, direccion: String, clave: String): Usuario =
        abrirSesion(api.registro(RegistroDatos(email.trim(), nombre.trim(), direccion.trim(), clave)))

    private fun abrirSesion(nueva: Sesion): Usuario {
        sesion = nueva
        return nueva.usuario.usuario()
    }

    fun salir() {
        sesion = null
    }

    private fun token() = "Bearer " + (sesion?.token ?: error("Inicia sesión para continuar"))

    suspend fun cantidad(email: String, producto: Producto?, id: Int, cantidad: Int) {
        check(dao.intentoCompra(email) == null) { "Resuelve la compra pendiente antes de editar el carrito" }
        if (cantidad <= 0) {
            dao.quitarItem(email, id)
            return
        }
        require(producto != null && producto.activo && cantidad <= producto.stock && cantidad <= 999) {
            "No hay stock suficiente"
        }
        dao.guardarItem(ItemCarrito(email, id, cantidad))
    }

    suspend fun comprar(email: String, direccion: String, pago: Boolean): PedidoRemoto {
        require(direccion.trim().length >= 5) { "Completa la dirección" }
        require(pago) { "Confirma el pago simulado" }
        val (intento, datos) = db.withTransaction {
            val items = dao.items(email).sortedBy { it.productoId }
            require(items.isNotEmpty()) { "El carrito está vacío" }
            val compra = CompraDatos(direccion.trim(), pago, items.map {
                LineaDatos(it.productoId, it.cantidad)
            })
            val solicitud = gson.toJson(compra)
            val pendiente = dao.intentoCompra(email)
            require(pendiente == null || pendiente.solicitud == solicitud) {
                "Hay una compra pendiente. Reintenta con la misma dirección y carrito."
            }
            val intento = pendiente ?: IntentoCompra(email, UUID.randomUUID().toString(), solicitud)
                .also { dao.guardarIntentoCompra(it) }
            intento to compra
        }
        return enviarCompra(intento, datos)
    }

    suspend fun recuperarCompra(email: String): PedidoRemoto {
        val intento = dao.intentoCompra(email) ?: error("No hay una compra pendiente")
        return enviarCompra(intento, gson.fromJson(intento.solicitud, CompraDatos::class.java))
    }

    private suspend fun enviarCompra(intento: IntentoCompra, datos: CompraDatos): PedidoRemoto =
        try {
            api.comprar(token(), intento.clave, datos)
        } catch (e: retrofit2.HttpException) {
            if (e.code() in listOf(400, 404, 409, 422)) dao.eliminarIntentoCompra(intento.email)
            throw e
        }

    suspend fun confirmarCompraLocal(email: String) = db.withTransaction {
        dao.vaciarCarrito(email)
        dao.eliminarIntentoCompra(email)
    }

    suspend fun pedidos() = api.pedidos(token())

    suspend fun guardarProducto(p: Producto) {
        val datos = ProductoDatos(p)
        if (p.id == 0) api.crearProducto(token(), datos) else api.editarProducto(token(), p.id, datos)
    }

    suspend fun eliminarProducto(id: Int) = api.eliminarProducto(token(), id)

    suspend fun guardarCategoria(id: Int, nombre: String) {
        val datos = CategoriaDatos(nombre.trim())
        if (id == 0) api.crearCategoria(token(), datos) else api.editarCategoria(token(), id, datos)
    }

    suspend fun eliminarCategoria(id: Int) = api.eliminarCategoria(token(), id)

    suspend fun avanzarPedido(id: Int, estado: String) = api.estado(token(), id, EstadoDatos(estado))
}
