package cl.aleyleo.app

import cl.aleyleo.app.model.Reglas
import org.junit.Assert.*
import org.junit.Test

class ReglasTest {
    @Test
    fun calculaPesosSinDecimales() {
        assertEquals(54000L, Reglas.subtotal(18000, 3))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rechazaCantidadNegativa() {
        Reglas.subtotal(18000, -1)
    }

    @Test
    fun interpretaSoloQrDeLaTienda() {
        assertEquals(12, Reglas.idQr("ALELEO:12"))
        assertNull(Reglas.idQr("https://otra-pagina.test"))
        assertNull(Reglas.idQr("ALELEO:0"))
        assertNull(Reglas.idQr("ALELEO:999999999999999"))
    }

    @Test
    fun pedidoFinalNoPuedeAvanzar() {
        assertEquals("EN_PREPARACION", Reglas.siguienteEstado("RECIBIDO"))
        assertEquals("FINALIZADO", Reglas.siguienteEstado("EN_PREPARACION"))
        assertNull(Reglas.siguienteEstado("FINALIZADO"))
    }
}
