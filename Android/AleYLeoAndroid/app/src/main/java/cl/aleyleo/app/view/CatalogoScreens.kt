package cl.aleyleo.app.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.app.viewmodel.TiendaViewModel

@Composable
fun InicioScreen(vm: TiendaViewModel, ir: (String) -> Unit) {
    val productos by vm.productos.collectAsStateWithLifecycle()
    Pagina {
        Text(
            "HECHO A MANO · HECHO CON HISTORIA",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium,
        )
        Titulo(
            "Pequeñas piezas.\nGrandes historias.",
            "Artesanías que llevan un poco de nosotros a tu hogar.",
        )
        ImagenArtesania("vasija")
        Button(onClick = { ir("catalogo") }, modifier = Modifier.fillMaxWidth()) {
            Text("Descubrir el catálogo")
        }
        OutlinedButton(onClick = { ir("qr") }, modifier = Modifier.fillMaxWidth()) {
            Text("Escanear una artesanía")
        }
        Text("Nuestra selección", style = MaterialTheme.typography.titleLarge)
        productos
            .filter { it.activo }
            .take(2)
            .forEach { p ->
                Card(Modifier.fillMaxWidth().clickable { ir("producto/${p.id}") }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(p.nombre)
                        Text(pesos(p.precio), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        Text(
            "Prototipo académico · Catálogo y pagos ficticios",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
fun CatalogoScreen(vm: TiendaViewModel, ir: (String) -> Unit, soloFavoritos: Boolean = false) {
    val productos by vm.productos.collectAsStateWithLifecycle()
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    val favoritos by vm.favoritos.collectAsStateWithLifecycle()
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    var busqueda by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf(0) }
    val lista =
        productos.filter { p ->
            p.activo &&
                (categoria == 0 || p.categoriaId == categoria) &&
                p.nombre.contains(busqueda, true) &&
                (!soloFavoritos || favoritos.any { it.productoId == p.id })
        }
    Pagina {
        Titulo(
            if (soloFavoritos) "Tus favoritos" else "Explora lo artesanal",
            "Piezas únicas, creadas con dedicación.",
        )
        if (soloFavoritos && usuario == null) {
            Vacio("Inicia sesión para guardar tus piezas favoritas.")
            Button(onClick = { ir("login") }) { Text("Iniciar sesión") }
        }
        Campo("Buscar artesanía", busqueda, { busqueda = it })
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = categoria == 0,
                onClick = { categoria = 0 },
                label = { Text("Todas") },
            )
            categorias.forEach { c ->
                FilterChip(
                    selected = categoria == c.id,
                    onClick = { categoria = c.id },
                    label = { Text(c.nombre) },
                )
            }
        }
        Text("${lista.size} piezas", style = MaterialTheme.typography.labelLarge)
        if (lista.isEmpty()) Vacio("No hay productos para mostrar con esta selección.")
        lista.forEach { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ImagenArtesania(p.imagen, Modifier.clickable { ir("producto/${p.id}") })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(p.nombre, style = MaterialTheme.typography.titleLarge)
                            Text(pesos(p.precio))
                        }
                        val marcado = favoritos.any { it.productoId == p.id }
                        IconButton(onClick = { vm.favorito(p.id) }) {
                            Icon(
                                if (marcado) Icons.Default.Favorite
                                else Icons.Default.FavoriteBorder,
                                if (marcado) "Quitar de favoritos" else "Guardar favorito",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Text(if (p.stock > 0) "${p.stock} disponibles" else "Agotado")
                    OutlinedButton(
                        onClick = { ir("producto/${p.id}") },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Ver pieza")
                    }
                }
            }
        }
    }
}

@Composable
fun ProductoScreen(vm: TiendaViewModel, id: Int) {
    val productos by vm.productos.collectAsStateWithLifecycle()
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    val p = productos.find { it.id == id && it.activo }
    Pagina {
        if (p == null) Vacio("Esta artesanía no está disponible.")
        else {
            Text(
                categorias.find { it.id == p.categoriaId }?.nombre ?: "Artesanía",
                color = MaterialTheme.colorScheme.secondary,
            )
            Titulo(p.nombre)
            ImagenArtesania(p.imagen)
            Text(
                pesos(p.precio),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(p.descripcion)
            Text("Material / técnica: ${p.material}")
            Text("Disponibles: ${p.stock}")
            Button(
                onClick = { vm.agregar(p.id) },
                enabled = p.stock > 0 && !ocupado,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Agregar al carrito")
            }
            OutlinedButton(
                onClick = { vm.favorito(p.id) },
                enabled = !ocupado,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Guardar / quitar favorito")
            }
            Text("Código de la pieza: ALELEO:${p.id}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
