package cl.aleyleo.app.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.app.viewmodel.TiendaViewModel

@Composable
fun LoginScreen(vm: TiendaViewModel, ir: (String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    Pagina {
        Titulo("Qué bueno verte", "Ingresa para guardar favoritos y preparar tu pedido.")
        Campo("Correo", email, { email = it })
        OutlinedTextField(
            clave,
            { clave = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Button(
            onClick = { vm.login(email, clave) },
            enabled = !ocupado,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Iniciar sesión")
        }
        TextButton(onClick = { ir("registro") }) { Text("Crear una cuenta") }
    }
}

@Composable
fun RegistroScreen(vm: TiendaViewModel) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    Pagina {
        Titulo("Sé parte de Ale y Leo", "Usa datos ficticios para esta demostración.")
        Campo("Nombre", nombre, { nombre = it })
        Campo("Correo", email, { email = it })
        Campo("Dirección ficticia", direccion, { direccion = it })
        OutlinedTextField(
            clave,
            { clave = it },
            label = { Text("Contraseña (mínimo 8 caracteres)") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Button(
            onClick = { vm.registrar(email, nombre, direccion, clave) },
            enabled = !ocupado,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Crear cuenta")
        }
    }
}

@Composable
fun CuentaScreen(vm: TiendaViewModel, ir: (String) -> Unit, salir: () -> Unit) {
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    val ocupado by vm.ocupado.collectAsStateWithLifecycle()
    Pagina {
        Titulo("Mi cuenta")
        val u = usuario
        if (u == null) {
            Vacio("Puedes explorar el catálogo sin cuenta. Inicia sesión para realizar pedidos.")
            Button(onClick = { ir("login") }) { Text("Iniciar sesión") }
            OutlinedButton(onClick = { ir("registro") }) { Text("Crear cuenta") }
        } else {
            Text(u.nombre, style = MaterialTheme.typography.titleLarge)
            Text(u.email)
            Text(u.direccion)
            Button(onClick = { ir("pedidos") }, modifier = Modifier.fillMaxWidth()) {
                Text(if (u.rol == "ADMIN") "Todos los pedidos" else "Mis pedidos")
            }
            if (u.rol == "ADMIN")
                OutlinedButton(onClick = { ir("admin") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Administrar tienda")
                }
            OutlinedButton(onClick = salir, enabled = !ocupado) { Text("Cerrar sesión") }
        }
    }
}
