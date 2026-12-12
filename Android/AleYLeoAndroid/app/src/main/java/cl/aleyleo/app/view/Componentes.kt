package cl.aleyleo.app.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

fun pesos(valor: Long): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(valor)

@Composable
fun Pagina(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = contenido,
    )
}

@Composable
fun Titulo(texto: String, bajada: String = "") {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(texto, style = MaterialTheme.typography.headlineMedium)
        if (bajada.isNotEmpty())
            Text(
                bajada,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
    }
}

@Composable
fun Campo(
    etiqueta: String,
    valor: String,
    cambio: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        valor,
        cambio,
        label = { Text(etiqueta) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
    )
}

@Composable
fun Vacio(texto: String) {
    Card(Modifier.fillMaxWidth()) { Text(texto, Modifier.padding(24.dp)) }
}

// Ilustraciones locales: el catálogo no depende de Internet para mostrar imágenes.
@Composable
fun ImagenArtesania(tipo: String, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF0E4D6))
            .semantics { contentDescription = "Ilustración de $tipo" }
    ) {
        val w = size.width
        val h = size.height
        val tinta = Color(0xFF974C35)
        val verde = Color(0xFF647557)
        drawOval(Color(0xFFD9C8B7), Offset(w * .24f, h * .82f), Size(w * .52f, h * .07f))
        when (tipo) {
            "taza" -> {
                drawCircle(tinta, h * .18f, Offset(w * .65f, h * .5f), style = Stroke(12f))
                drawRoundRect(
                    tinta,
                    Offset(w * .33f, h * .25f),
                    Size(w * .3f, h * .52f),
                    androidx.compose.ui.geometry.CornerRadius(20f),
                )
                drawLine(
                    Color(0xFFE5BA83),
                    Offset(w * .34f, h * .43f),
                    Offset(w * .62f, h * .43f),
                    9f,
                )
            }
            "tapiz",
            "bolso" -> {
                drawLine(verde, Offset(w * .28f, h * .22f), Offset(w * .72f, h * .22f), 12f)
                drawRect(verde, Offset(w * .33f, h * .25f), Size(w * .34f, h * .48f))
                for (i in 0..7) {
                    val x = w * (.35f + i * .04f)
                    drawLine(Color(0xFFE5BA83), Offset(x, h * .3f), Offset(x, h * .81f), 5f)
                }
                if (tipo == "bolso")
                    drawArc(
                        verde,
                        180f,
                        180f,
                        false,
                        Offset(w * .39f, h * .08f),
                        Size(w * .22f, h * .4f),
                        style = Stroke(9f),
                    )
            }
            "aros",
            "collar" -> {
                if (tipo == "aros") {
                    for (x in listOf(.4f, .6f)) {
                        drawCircle(verde, h * .13f, Offset(w * x, h * .58f), style = Stroke(13f))
                        drawLine(tinta, Offset(w * x, h * .28f), Offset(w * x, h * .43f), 6f)
                    }
                } else {
                    drawArc(
                        verde,
                        0f,
                        180f,
                        false,
                        Offset(w * .32f, h * .03f),
                        Size(w * .36f, h * .75f),
                        style = Stroke(6f),
                    )
                    drawCircle(tinta, h * .13f, Offset(w * .5f, h * .7f))
                }
            }
            else -> {
                val path =
                    Path().apply {
                        moveTo(w * .43f, h * .18f)
                        lineTo(w * .57f, h * .18f)
                        cubicTo(w * .5f, h * .42f, w * .78f, h * .8f, w * .55f, h * .82f)
                        lineTo(w * .45f, h * .82f)
                        cubicTo(w * .22f, h * .8f, w * .5f, h * .42f, w * .43f, h * .18f)
                        close()
                    }
                drawPath(path, tinta)
                drawLine(
                    Color(0xFFE5BA83),
                    Offset(w * .39f, h * .62f),
                    Offset(w * .61f, h * .62f),
                    9f,
                )
            }
        }
    }
}
