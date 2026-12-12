package cl.aleyleo.app.repository

import cl.aleyleo.app.BuildConfig
import cl.aleyleo.app.model.*
import java.time.Instant
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

internal interface TiendaApi {
    @GET("productos") suspend fun productos(): List<ProductoRemoto>
    @GET("categorias") suspend fun categorias(): List<Categoria>
    @POST("auth/login") suspend fun login(@Body datos: LoginDatos): Sesion
    @POST("auth/registro") suspend fun registro(@Body datos: RegistroDatos): Sesion
    @GET("pedidos") suspend fun pedidos(@Header("Authorization") token: String): List<PedidoRemoto>
    @POST("pedidos")
    suspend fun comprar(
        @Header("Authorization") token: String,
        @Header("Idempotency-Key") clave: String,
        @Body datos: CompraDatos,
    ): PedidoRemoto
    @PATCH("admin/pedidos/{id}/estado")
    suspend fun estado(@Header("Authorization") token: String, @Path("id") id: Int, @Body datos: EstadoDatos): PedidoRemoto
    @POST("admin/productos")
    suspend fun crearProducto(@Header("Authorization") token: String, @Body datos: ProductoDatos): ProductoRemoto
    @PUT("admin/productos/{id}")
    suspend fun editarProducto(@Header("Authorization") token: String, @Path("id") id: Int, @Body datos: ProductoDatos): ProductoRemoto
    @DELETE("admin/productos/{id}")
    suspend fun eliminarProducto(@Header("Authorization") token: String, @Path("id") id: Int): Unit
    @POST("admin/categorias")
    suspend fun crearCategoria(@Header("Authorization") token: String, @Body datos: CategoriaDatos): Categoria
    @PUT("admin/categorias/{id}")
    suspend fun editarCategoria(@Header("Authorization") token: String, @Path("id") id: Int, @Body datos: CategoriaDatos): Categoria
    @DELETE("admin/categorias/{id}")
    suspend fun eliminarCategoria(@Header("Authorization") token: String, @Path("id") id: Int): Unit

    companion object {
        fun crear(): TiendaApi = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TiendaApi::class.java)
    }
}

internal data class LoginDatos(val email: String, val clave: String)
internal data class RegistroDatos(val email: String, val nombre: String, val direccion: String, val clave: String)
internal data class UsuarioRemoto(val email: String, val nombre: String, val direccion: String, val rol: String) {
    fun usuario() = Usuario(email, nombre, direccion, "", "", rol)
}
internal data class Sesion(val token: String, val usuario: UsuarioRemoto)
internal data class ProductoRemoto(
    val id: Int, val nombre: String, val descripcion: String, val material: String,
    val precio: Long, val stock: Int, val categoria: Categoria, val imagen: String, val activo: Boolean,
) {
    fun producto() = Producto(id, nombre, descripcion, material, precio, stock, categoria.id, imagen, activo)
}
internal data class PedidoRemoto(
    val id: Int, val cliente: UsuarioRemoto, val fecha: String, val direccion: String,
    val total: Long, val estado: String, val pago: String, val detalles: List<DetalleRemoto>,
) {
    fun pedido() = Pedido(id, cliente.email, Instant.parse(fecha).toEpochMilli(), direccion, total, estado, pago)
}
internal data class DetalleRemoto(val id: Int, val productoId: Int, val nombre: String, val precio: Long, val cantidad: Int) {
    fun detalle(pedidoId: Int) = DetallePedido(id, pedidoId, productoId, nombre, precio, cantidad)
}
internal data class LineaDatos(val productoId: Int, val cantidad: Int)
internal data class CompraDatos(val direccion: String, val pagoSimulado: Boolean, val items: List<LineaDatos>)
internal data class EstadoDatos(val estado: String)
internal data class CategoriaDatos(val nombre: String)
internal data class ProductoDatos(
    val nombre: String, val descripcion: String, val material: String, val precio: Long,
    val stock: Int, val categoriaId: Int, val imagen: String,
) {
    constructor(p: Producto) : this(p.nombre.trim(), p.descripcion.trim(), p.material.trim(), p.precio, p.stock, p.categoriaId, p.imagen)
}
