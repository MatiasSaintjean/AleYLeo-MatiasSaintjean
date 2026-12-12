package cl.aleyleo.app.dao

import androidx.room.*
import cl.aleyleo.app.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TiendaDao {
    @Query("SELECT * FROM productos ORDER BY id") fun productos(): Flow<List<Producto>>

    @Query("SELECT * FROM categorias ORDER BY nombre") fun categorias(): Flow<List<Categoria>>

    @Query("SELECT * FROM favoritos WHERE email = :email")
    fun favoritos(email: String): Flow<List<Favorito>>

    @Query("SELECT * FROM carrito WHERE email = :email")
    fun carrito(email: String): Flow<List<ItemCarrito>>

    @Query("SELECT * FROM pedidos WHERE email = :email OR :admin = 1 ORDER BY id DESC")
    fun pedidos(email: String, admin: Boolean): Flow<List<Pedido>>

    @Query("SELECT * FROM detalles WHERE pedidoId = :id")
    fun detalles(id: Int): Flow<List<DetallePedido>>

    @Query("SELECT * FROM usuarios WHERE email = :email")
    suspend fun usuario(email: String): Usuario?

    @Insert suspend fun insertarUsuario(usuario: Usuario)

    @Query("SELECT COUNT(*) FROM categorias") suspend fun cantidadCategorias(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCategoria(categoria: Categoria)

    @Query("DELETE FROM categorias WHERE id = :id") suspend fun eliminarCategoria(id: Int)

    @Query("SELECT COUNT(*) FROM productos WHERE categoriaId = :id AND activo = 1")
    suspend fun productosCategoria(id: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarProducto(producto: Producto)

    @Query("SELECT * FROM productos WHERE id = :id") suspend fun producto(id: Int): Producto?

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarFavorito(favorito: Favorito)

    @Query("DELETE FROM favoritos WHERE email = :email AND productoId = :id")
    suspend fun quitarFavorito(email: String, id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarItem(item: ItemCarrito)

    @Query("SELECT * FROM carrito WHERE email = :email")
    suspend fun items(email: String): List<ItemCarrito>

    @Query("DELETE FROM carrito WHERE email = :email AND productoId = :id")
    suspend fun quitarItem(email: String, id: Int)

    @Query("DELETE FROM carrito WHERE email = :email") suspend fun vaciarCarrito(email: String)

    @Query("SELECT * FROM intentos_compra WHERE email = :email")
    suspend fun intentoCompra(email: String): IntentoCompra?

    @Query("SELECT EXISTS(SELECT 1 FROM intentos_compra WHERE email = :email)")
    fun compraPendiente(email: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarIntentoCompra(intento: IntentoCompra)

    @Query("DELETE FROM intentos_compra WHERE email = :email")
    suspend fun eliminarIntentoCompra(email: String)

    @Insert suspend fun insertarPedido(pedido: Pedido): Long

    @Insert suspend fun insertarDetalle(detalle: DetallePedido)

    @Query("SELECT * FROM pedidos WHERE id = :id") suspend fun pedido(id: Int): Pedido?

    @Query("UPDATE pedidos SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstado(id: Int, estado: String)
}
