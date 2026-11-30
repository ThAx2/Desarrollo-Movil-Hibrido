package com.example.miniproyecto02

import com.example.miniproyecto02.data.Prioridad
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Prueba unitaria local: valida el modelo de prioridades.
 *
 * Example local unit test, which will execute on the development machine (host).
 */
class ExampleUnitTest {

    @Test
    fun lasPrioridadesTienenEtiqueta() {
        assertEquals("Alta", Prioridad.ALTA.etiqueta)
        assertEquals("Media", Prioridad.MEDIA.etiqueta)
        assertEquals("Baja", Prioridad.BAJA.etiqueta)
    }

    @Test
    fun elOrdenDePrioridadEsAltaMediaBaja() {
        assertEquals(0, Prioridad.ALTA.ordinal)
        assertEquals(1, Prioridad.MEDIA.ordinal)
        assertEquals(2, Prioridad.BAJA.ordinal)
    }
}
