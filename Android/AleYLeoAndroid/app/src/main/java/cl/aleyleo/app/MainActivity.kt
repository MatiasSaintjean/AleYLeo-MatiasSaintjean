package cl.aleyleo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import cl.aleyleo.app.view.Aplicacion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme =
                    lightColorScheme(
                        primary = Color(0xFF974C35),
                        onPrimary = Color.White,
                        secondary = Color(0xFF58694E),
                        background = Color(0xFFFFF9F2),
                        surface = Color(0xFFFFF9F2),
                        surfaceVariant = Color(0xFFF0E4D6),
                        onSurface = Color(0xFF302A24),
                    )
            ) {
                Aplicacion()
            }
        }
    }
}
