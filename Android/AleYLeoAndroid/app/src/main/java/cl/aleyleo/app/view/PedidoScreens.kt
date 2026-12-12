package cl.aleyleo.app.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.app.model.Reglas
import cl.aleyleo.app.viewmodel.TiendaViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CarritoScreen(vm: TiendaViewModel, ir: (String) -> Unit) {
    val carrito by vm.carrito.collectAsStateWithLifecycle()
    val productos by vm.productos.collectAsStateWithLifecycle()
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    val total =
        carrito.sumOf { item ->
            (productos.find { it.id == item.productoId }?.precio ?: 0) * item.cantidad
        }
    Pagina {
        Titulo("Tu carrito", "Elige hoy, conserva tu selección para después.")
        if (usuario == null)
            Button(onClick = { ir("login") }) { Text("Inicia sesión para comprar") }
        if (carrito.isEmpty()) Vacio("Todavía no agregaste piezas a tu carrito.")
        carrito.forEach { item ->
            val p = productos.find { it.id == item.productoId }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        p?.nombre ?: "Producto no disponible",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (p?.activo != true)
                        Text(
                            "Producto retirado. Elimínalo para continuar.",
                            color = MaterialTheme.colorScheme.error,
                        )
                    Text(pesos((p?.precio ?: 0) * item.cantidad))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { vm.cantidad(item.productoId, item.cantidad - 1) },
                            enabled = !ocupado,
                        ) {
                            Text("−")
                        }
                        Text("${item.cantidad}", Modifier.padding(top = 16.dp))
                        OutlinedButton(
                            onClick = { vm.cantidad(item.productoId, item.cantidad + 1) },
                            enabled = !ocupado,
                        ) {
                            Text("+")
                        }
                        TextButton(
                            onClick = { vm.cantidad(item.productoId, 0) },
                            enabled = !ocupado,
                        ) {
                            Text("Quitar")
                        }
                    }
                }
            }
        }
        if (carrito.isNotEmpty()) {
            Text("Total: ${pesos(total)}", style = MaterialTheme.typography.headlineSmall)
            Button(
                onClick = { ir("pago") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !ocupado,
            ) {
                Text("Continuar con el pedido")
            }
        }
    }
}

@Composable
fun PagoScreen(vm: TiendaViewModel, completado: (Int) -> Unit) {
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    val pendiente by vm.compraPendiente.collectAsStateWithLifecycle()
    var direccion by rememberSaveable { mutableStateOf(usuario?.direccion ?: "") }
    var aceptado by rememberSaveable { mutableStateOf(false) }
    if (pendiente) {
        Pagina {
            Titulo("Compra pendiente", "Confirma si el servidor recibió el pedido. Se usará la solicitud original.")
            Button(onClick = { vm.recuperarCompra(completado) }, enabled = !ocupado && usuario != null) {
                Text("Verificar pedido pendiente")
            }
        }
        return
    }
    Pagina {
        Titulo("Confirma tu pedido", "Pago de demostración: no se realizará ningún cobro.")
        Campo("Dirección ficticia de entrega", direccion, { direccion = it })
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("Método: pago electrónico simulado")
                Text("No ingreses números de tarjeta ni datos bancarios.")
                Row {
                    Checkbox(aceptado, { aceptado = it })
                    Text("Confirmo la simulación del pago", Modifier.padding(top = 12.dp))
                }
            }
        }
        Button(
            onClick = { vm.comprar(direccion, aceptado, completado) },
            enabled = !ocupado && usuario != null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Finalizar pedido simulado")
        }
    }
}

@Composable
fun PedidosScreen(vm: TiendaViewModel, ir: (String) -> Unit) {
    val pedidos by vm.pedidos.collectAsStateWithLifecycle()
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    LaunchedEffect(usuario?.email) { vm.actualizarPedidos() }
    Pagina {
        Titulo("Pedidos", "Consulta el detalle y el estado de cada solicitud.")
        if (usuario == null) {
            Button(onClick = { ir("login") }) { Text("Iniciar sesión") }
        } else {
            OutlinedButton(onClick = vm::actualizarPedidos, enabled = !ocupado) {
                Text("Actualizar pedidos")
            }
            if (pedidos.isEmpty() && !ocupado) Vacio("Aún no hay pedidos registrados.")
        }
        pedidos.forEach { p ->
            Card(Modifier.fillMaxWidth().clickable { ir("pedido/${p.id}") }) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pedido #${p.id}", style = MaterialTheme.typography.titleMedium)
                    Text(p.estado.replace('_', ' '))
                    Text(pesos(p.total))
                    Text(
                        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CL"))
                            .format(Date(p.fecha))
                    )
                }
            }
        }
    }
}

@Composable
fun PedidoScreen(vm: TiendaViewModel, id: Int) {
    val pedidos by vm.pedidos.collectAsStateWithLifecycle()
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    val detalles by
        remember(id) { vm.detalles(id) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val p = pedidos.find { it.id == id }
    Pagina {
        Titulo("Pedido #$id")
        if (p == null) Vacio("Pedido no disponible para esta cuenta.")
        else {
            Text(
                p.estado.replace('_', ' '),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text("Cliente: ${p.email}")
            Text("Dirección: ${p.direccion}")
            Text("Pago: ${p.pago} · Sin cobro real")
            detalles.forEach { d ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(d.nombre)
                        Text("${d.cantidad} × ${pesos(d.precio)} = ${pesos(d.precio * d.cantidad)}")
                    }
                }
            }
            Text("Total: ${pesos(p.total)}", style = MaterialTheme.typography.headlineSmall)
            if (usuario?.rol == "ADMIN" && Reglas.siguienteEstado(p.estado) != null)
                Button(onClick = { vm.avanzarPedido(id) }, enabled = !ocupado) {
                    Text("Pasar a ${Reglas.siguienteEstado(p.estado)?.replace('_', ' ')}")
                }
        }
    }
}
