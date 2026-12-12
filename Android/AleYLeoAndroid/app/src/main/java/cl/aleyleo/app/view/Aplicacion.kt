package cl.aleyleo.app.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import cl.aleyleo.app.viewmodel.TiendaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Aplicacion(vm: TiendaViewModel = viewModel()) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    val errorCatalogo by vm.errorCatalogo.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    val mensaje by vm.mensaje.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snack.showSnackbar(it)
            vm.mensaje.value = null
        }
    }
    LaunchedEffect(usuario?.email) {
        if (usuario != null && (ruta == "login" || ruta == "registro")) {
            nav.navigate("inicio") { popUpTo(nav.graph.id) { inclusive = true } }
        }
    }
    fun ir(destino: String) {
        nav.navigate(destino) { launchSingleTop = true }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ale y Leo", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (ruta != "inicio")
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                        }
                },
                actions = {
                    if (ruta in listOf("inicio", "catalogo", "admin")) {
                        IconButton(onClick = vm::actualizarCatalogo, enabled = !ocupado) {
                            Icon(Icons.Default.Refresh, "Actualizar catálogo")
                        }
                    }
                    TextButton(onClick = { ir("cuenta") }) {
                        Text(usuario?.nombre?.substringBefore(" ") ?: "Mi cuenta")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = {
            NavigationBar {
                listOf(
                        Triple("inicio", "Inicio", Icons.Default.Home),
                        Triple("catalogo", "Catálogo", Icons.Default.Storefront),
                        Triple("favoritos", "Favoritos", Icons.Default.Favorite),
                        Triple("carrito", "Carrito", Icons.Default.ShoppingBag),
                    )
                    .forEach { (destino, titulo, icono) ->
                        NavigationBarItem(
                            selected = ruta == destino,
                            onClick = {
                                nav.navigate(destino) {
                                    popUpTo("inicio")
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(icono, titulo) },
                            label = { Text(titulo) },
                        )
                    }
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            if (ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
            errorCatalogo?.let { error ->
                Row(Modifier.padding(horizontal = 16.dp)) {
                    Text(error, Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = vm::actualizarCatalogo, enabled = !ocupado) {
                        Text("Reintentar")
                    }
                }
            }
            NavHost(nav, startDestination = "inicio") {
                    composable("inicio") { InicioScreen(vm, ::ir) }
                    composable("catalogo") { CatalogoScreen(vm, ::ir) }
                    composable("favoritos") { CatalogoScreen(vm, ::ir, soloFavoritos = true) }
                    composable("producto/{id}") {
                        ProductoScreen(vm, it.arguments?.getString("id")?.toIntOrNull() ?: 0)
                    }
                    composable("login") { LoginScreen(vm, ::ir) }
                    composable("registro") { RegistroScreen(vm) }
                    composable("cuenta") {
                        CuentaScreen(vm, ::ir) {
                            vm.salir()
                            nav.navigate("inicio") { popUpTo(nav.graph.id) { inclusive = true } }
                        }
                    }
                    composable("carrito") { CarritoScreen(vm, ::ir) }
                    composable("pago") {
                        PagoScreen(vm) { id -> nav.navigate("pedido/$id") { popUpTo("carrito") } }
                    }
                    composable("pedidos") { PedidosScreen(vm, ::ir) }
                    composable("pedido/{id}") {
                        PedidoScreen(vm, it.arguments?.getString("id")?.toIntOrNull() ?: 0)
                    }
                    composable("qr") { QrScreen(vm, ::ir) }
                    composable("admin") {
                        if (usuario?.rol == "ADMIN") AdminScreen(vm, ::ir)
                        else Vacio("Acceso reservado a administración")
                    }
                    composable("editar/{id}") {
                        if (usuario?.rol == "ADMIN")
                            EditarProductoScreen(
                                vm,
                                it.arguments?.getString("id")?.toIntOrNull() ?: 0,
                            ) {
                                nav.popBackStack()
                            }
                        else Vacio("Acceso reservado a administración")
                    }
                    composable("categorias") {
                        if (usuario?.rol == "ADMIN") CategoriasScreen(vm)
                        else Vacio("Acceso reservado a administración")
                    }
                }
        }
    }
}
