package cl.aleyleo.app.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.app.model.Reglas
import cl.aleyleo.app.viewmodel.TiendaViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

@Composable
fun QrScreen(vm: TiendaViewModel, ir: (String) -> Unit) {
    val context = LocalContext.current
    val productos by vm.productos.collectAsStateWithLifecycle()
    var contenido by rememberSaveable { mutableStateOf("") }
    var aviso by rememberSaveable { mutableStateOf("") }
    var leyendo by remember { mutableStateOf(false) }
    val opciones = remember {
        GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
    }
    val scanner = remember(context, opciones) { GmsBarcodeScanning.getClient(context, opciones) }
    val id = Reglas.idQr(contenido)
    val producto = productos.find { it.id == id && it.activo }
    Pagina {
        Titulo("Descubre una pieza", "Escanea su QR para consultar los detalles.")
        ImagenArtesania("vasija")
        Button(
            onClick = {
                leyendo = true
                aviso = ""
                scanner
                    .startScan()
                    .addOnSuccessListener { barcode ->
                        contenido = barcode.rawValue.orEmpty()
                        aviso =
                            if (Reglas.idQr(contenido) == null)
                                "Este QR no corresponde a una pieza de Ale y Leo."
                            else "Lectura completada"
                    }
                    .addOnCanceledListener { aviso = "Escaneo cancelado" }
                    .addOnFailureListener {
                        aviso =
                            "No se pudo abrir el lector. Revisa Google Play Services e Internet. ${it.localizedMessage.orEmpty()}"
                    }
                    .addOnCompleteListener { leyendo = false }
            },
            enabled = !leyendo,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (leyendo) "Leyendo…" else "Escanear QR")
        }
        if (aviso.isNotBlank()) Text(aviso)
        if (contenido.isNotBlank()) Text("Contenido leído: $contenido")
        if (producto != null)
            Button(
                onClick = { ir("producto/${producto.id}") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Ver ${producto.nombre}")
            }
        else if (id != null) Vacio("El código es válido, pero la pieza no está disponible.")
        Text(
            "Los códigos de la tienda tienen el formato ALELEO:1. Usa las tarjetas QR incluidas con el proyecto.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
