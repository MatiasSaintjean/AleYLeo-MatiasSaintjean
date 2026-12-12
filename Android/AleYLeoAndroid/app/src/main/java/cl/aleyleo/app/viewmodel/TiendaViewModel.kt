package cl.aleyleo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.aleyleo.app.database.AppDatabase
import cl.aleyleo.app.model.*
import cl.aleyleo.app.repository.PedidoRemoto
import cl.aleyleo.app.repository.TiendaRepository
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONObject
import retrofit2.HttpException

@OptIn(ExperimentalCoroutinesApi::class)
class TiendaViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = TiendaRepository(AppDatabase.getDatabase(app))
    val usuario = MutableStateFlow<Usuario?>(null)
    val ocupado = MutableStateFlow(false)
    val mensaje = MutableStateFlow<String?>(null)
    val errorCatalogo = MutableStateFlow<String?>(null)
    private val started = SharingStarted.WhileSubscribed(5000)
    val productos = MutableStateFlow<List<Producto>>(emptyList())
    val categorias = MutableStateFlow<List<Categoria>>(emptyList())
    val favoritos = usuario.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.dao.favoritos(u.email)
    }.stateIn(viewModelScope, started, emptyList())
    val carrito = usuario.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.dao.carrito(u.email)
    }.stateIn(viewModelScope, started, emptyList())
    val compraPendiente = usuario.flatMapLatest { u ->
        if (u == null) flowOf(false) else repo.dao.compraPendiente(u.email)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    private val pedidosRemotos = MutableStateFlow<List<PedidoRemoto>>(emptyList())
    val pedidos = pedidosRemotos.map { lista -> lista.map { it.pedido() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        actualizarCatalogo()
    }

    private fun accion(block: suspend () -> Unit) {
        if (ocupado.value) return
        ocupado.value = true
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje.value = describir(e)
            } finally {
                ocupado.value = false
            }
        }
    }

    private fun describir(e: Exception): String {
        if (e is IOException) return "No se pudo conectar con el servidor. Verifica la conexión e inténtalo de nuevo."
        if (e is HttpException) {
            val texto = runCatching {
                val json = JSONObject(e.response()?.errorBody()?.string().orEmpty())
                val campos = json.optJSONArray("campos")
                if (campos != null && campos.length() > 0) {
                    (0 until campos.length()).joinToString("\n") { campos.getString(it) }
                } else json.optString("error")
            }.getOrNull()
            if (e.code() == 401 && usuario.value != null) {
                salir()
                return "Tu sesión venció. Inicia sesión de nuevo."
            }
            if (!texto.isNullOrBlank()) return texto
            return when (e.code()) {
                401 -> "Correo o contraseña incorrectos"
                403 -> "No tienes permiso para realizar esta operación"
                404 -> "El registro ya no está disponible"
                else -> "El servidor no pudo completar la operación (HTTP ${e.code()})"
            }
        }
        return e.message ?: "No se pudo completar la operación"
    }

    private suspend fun cargarCatalogo() {
        try {
            val (nuevasCategorias, nuevosProductos) = repo.catalogo()
            categorias.value = nuevasCategorias
            productos.value = nuevosProductos
            errorCatalogo.value = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorCatalogo.value = describir(e)
        }
    }

    fun actualizarCatalogo() = accion { cargarCatalogo() }

    fun login(email: String, clave: String) = accion {
        usuario.value = repo.login(email, clave)
        cargarCatalogo()
    }

    fun registrar(email: String, nombre: String, direccion: String, clave: String) = accion {
        usuario.value = repo.registrar(email, nombre, direccion, clave)
        cargarCatalogo()
    }

    fun salir() {
        repo.salir()
        usuario.value = null
        pedidosRemotos.value = emptyList()
    }

    fun favorito(id: Int) = accion {
        val u = usuario.value ?: error("Inicia sesión para guardar favoritos")
        if (repo.dao.favoritos(u.email).first().any { it.productoId == id }) {
            repo.dao.quitarFavorito(u.email, id)
        } else {
            repo.dao.guardarFavorito(Favorito(u.email, id))
        }
    }

    fun agregar(id: Int) = accion {
        val u = usuario.value ?: error("Inicia sesión para agregar al carrito")
        val cantidad = repo.dao.items(u.email).find { it.productoId == id }?.cantidad ?: 0
        repo.cantidad(u.email, productos.value.find { it.id == id }, id, cantidad + 1)
        mensaje.value = "Producto agregado al carrito"
    }

    fun cantidad(id: Int, cantidad: Int) = accion {
        val u = usuario.value ?: error("Inicia sesión")
        repo.cantidad(u.email, productos.value.find { it.id == id }, id, cantidad)
    }

    fun comprar(direccion: String, pago: Boolean, completado: (Int) -> Unit) = accion {
        val u = usuario.value ?: error("Inicia sesión")
        confirmarPedido(u.email, completado) { repo.comprar(u.email, direccion, pago) }
    }

    fun recuperarCompra(completado: (Int) -> Unit) = accion {
        val u = usuario.value ?: error("Inicia sesión")
        confirmarPedido(u.email, completado) { repo.recuperarCompra(u.email) }
    }

    private suspend fun confirmarPedido(
        email: String, completado: (Int) -> Unit, enviar: suspend () -> PedidoRemoto,
    ) {
        val pedido = try {
            enviar()
        } catch (e: HttpException) {
            if (e.code() == 409 || e.code() == 404) cargarCatalogo()
            throw e
        }
        guardarPedido(pedido)
        try {
            repo.confirmarCompraLocal(email)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            mensaje.value = "El pedido #${pedido.id} fue recibido. No se pudo limpiar el carrito local."
        }
        completado(pedido.id)
        cargarCatalogo()
    }

    private fun guardarPedido(pedido: PedidoRemoto) {
        pedidosRemotos.update { lista ->
            (lista.filterNot { it.id == pedido.id } + pedido).sortedByDescending { it.id }
        }
    }

    fun actualizarPedidos() = accion {
        val u = usuario.value ?: return@accion
        val nuevos = repo.pedidos()
        if (usuario.value == u) pedidosRemotos.value = nuevos
    }

    fun detalles(id: Int): Flow<List<DetallePedido>> = pedidosRemotos.map { lista ->
        lista.find { it.id == id }?.detalles?.map { it.detalle(id) }.orEmpty()
    }.distinctUntilChanged()

    fun guardarProducto(p: Producto, completado: () -> Unit) = accion {
        require(categorias.value.any { it.id == p.categoriaId }) { "Selecciona una categoría" }
        repo.guardarProducto(p)
        cargarCatalogo()
        completado()
    }

    fun eliminarProducto(p: Producto) = accion {
        repo.eliminarProducto(p.id)
        cargarCatalogo()
    }

    fun guardarCategoria(id: Int, nombre: String) = accion {
        repo.guardarCategoria(id, nombre)
        cargarCatalogo()
    }

    fun eliminarCategoria(id: Int) = accion {
        repo.eliminarCategoria(id)
        cargarCatalogo()
    }

    fun avanzarPedido(id: Int) = accion {
        val pedido = pedidosRemotos.value.find { it.id == id } ?: error("Pedido inexistente")
        val estado = Reglas.siguienteEstado(pedido.estado) ?: error("El pedido ya finalizó")
        guardarPedido(repo.avanzarPedido(id, estado))
    }
}
