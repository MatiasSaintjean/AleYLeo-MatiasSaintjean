package cl.aleyleo.app.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.app.model.Producto
import cl.aleyleo.app.viewmodel.TiendaViewModel

@Composable
fun AdminScreen(vm: TiendaViewModel, ir: (String) -> Unit) {
    val productos by vm.productos.collectAsStateWithLifecycle()
    var borrar by remember { mutableStateOf<Producto?>(null) }
    Pagina {
        Titulo("Administración", "Organiza las piezas y los pedidos de la tienda.")
        Button(onClick = { ir("editar/0") }, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar artesanía")
        }
        OutlinedButton(onClick = { ir("categorias") }, modifier = Modifier.fillMaxWidth()) {
            Text("Gestionar categorías")
        }
        OutlinedButton(onClick = { ir("pedidos") }, modifier = Modifier.fillMaxWidth()) {
            Text("Revisar pedidos")
        }
        productos
            .filter { it.activo }
            .forEach { p ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(p.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("${pesos(p.precio)} · Stock: ${p.stock}")
                        Row {
                            TextButton(onClick = { ir("editar/${p.id}") }) { Text("Editar") }
                            TextButton(onClick = { borrar = p }) { Text("Eliminar") }
                        }
                    }
                }
            }
    }
    borrar?.let { p ->
        AlertDialog(
            onDismissRequest = { borrar = null },
            title = { Text("¿Retirar ${p.nombre}?") },
            text = {
                Text(
                    "Dejará de aparecer en el catálogo. Los pedidos anteriores conservarán su detalle."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.eliminarProducto(p)
                        borrar = null
                    }
                ) {
                    Text("Retirar")
                }
            },
            dismissButton = { TextButton(onClick = { borrar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
fun EditarProductoScreen(vm: TiendaViewModel, id: Int, volver: () -> Unit) {
    val productos by vm.productos.collectAsStateWithLifecycle()
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    val original = productos.find { it.id == id }
    var nombre by rememberSaveable(id) { mutableStateOf(original?.nombre ?: "") }
    var descripcion by rememberSaveable(id) { mutableStateOf(original?.descripcion ?: "") }
    var material by rememberSaveable(id) { mutableStateOf(original?.material ?: "") }
    var precio by rememberSaveable(id) { mutableStateOf(original?.precio?.toString() ?: "") }
    var stock by rememberSaveable(id) { mutableStateOf(original?.stock?.toString() ?: "") }
    var categoria by rememberSaveable(id) { mutableStateOf(original?.categoriaId ?: 0) }
    var imagen by rememberSaveable(id) { mutableStateOf(original?.imagen ?: "vasija") }
    Pagina {
        Titulo(if (id == 0) "Nueva artesanía" else "Editar artesanía")
        Campo("Nombre", nombre, { nombre = it })
        Campo("Descripción", descripcion, { descripcion = it })
        Campo("Material o técnica", material, { material = it })
        Campo("Precio en pesos", precio, { precio = it })
        Campo("Stock", stock, { stock = it })
        Text("Categoría")
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            categorias.forEach { c ->
                FilterChip(categoria == c.id, { categoria = c.id }, label = { Text(c.nombre) })
            }
        }
        Text("Imagen referencial")
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("vasija", "taza", "tapiz", "bolso", "aros", "collar").forEach { tipo ->
                FilterChip(imagen == tipo, { imagen = tipo }, label = { Text(tipo) })
            }
        }
        ImagenArtesania(imagen)
        Button(
            onClick = {
                vm.guardarProducto(
                    Producto(
                        id,
                        nombre.trim(),
                        descripcion.trim(),
                        material.trim(),
                        precio.toLongOrNull() ?: 0,
                        stock.toIntOrNull() ?: -1,
                        categoria,
                        imagen,
                    ),
                    volver,
                )
            },
            enabled = !ocupado,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Guardar artesanía")
        }
    }
}

@Composable
fun CategoriasScreen(vm: TiendaViewModel) {
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    var nombre by rememberSaveable { mutableStateOf("") }
    var id by rememberSaveable { mutableStateOf(0) }
    var borrar by remember { mutableStateOf<Int?>(null) }
    Pagina {
        Titulo("Categorías")
        Campo(if (id == 0) "Nueva categoría" else "Editar categoría", nombre, { nombre = it })
        Button(onClick = { vm.guardarCategoria(id, nombre) }, enabled = !ocupado) {
            Text("Guardar")
        }
        if (id != 0)
            TextButton(
                onClick = {
                    id = 0
                    nombre = ""
                }
            ) {
                Text("Cancelar edición")
            }
        categorias.forEach { c ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(c.nombre)
                    Row {
                        TextButton(
                            onClick = {
                                id = c.id
                                nombre = c.nombre
                            }
                        ) {
                            Text("Editar")
                        }
                        TextButton(onClick = { borrar = c.id }) { Text("Eliminar") }
                    }
                }
            }
        }
    }
    borrar?.let { valor ->
        AlertDialog(
            onDismissRequest = { borrar = null },
            title = { Text("¿Eliminar categoría?") },
            text = { Text("Solo se puede eliminar si no tiene productos activos.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.eliminarCategoria(valor)
                        borrar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = { TextButton(onClick = { borrar = null }) { Text("Cancelar") } },
        )
    }
}
