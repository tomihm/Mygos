package com.example.mygos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FechasTest {

    // Miercoles 16 de diciembre de 2026, a media tarde
    private val hoy = Fechas.leer("2026-12-16")!!.apply { set(java.util.Calendar.HOUR_OF_DAY, 15) }

    @Test
    fun eventoDeHoyDiceHoy() {
        val dia = Fechas.leer("2026-12-16")!!
        assertEquals(0, Fechas.diasHasta(dia, hoy))
        assertEquals("HOY", Fechas.etiquetaMes(dia, hoy))
        assertEquals("Hoy · miércoles 16 de diciembre", Fechas.textoLargo(dia, hoy))
    }

    @Test
    fun eventoDeMananaYDeOtroDia() {
        assertEquals("Mañana · jueves 17 de diciembre", Fechas.textoLargo(Fechas.leer("2026-12-17")!!, hoy))
        val sabado = Fechas.leer("2026-12-19")!!
        assertEquals("Sábado 19 de diciembre", Fechas.textoLargo(sabado, hoy))
        assertEquals("DIC", Fechas.etiquetaMes(sabado, hoy))
        assertEquals("19", Fechas.numeroDia(sabado))
    }

    @Test
    fun eventoPasadoDaNegativo() {
        assertEquals(-39, Fechas.diasHasta(Fechas.leer("2026-11-07")!!, hoy))
    }

    @Test
    fun textoViejoNoSeLee() {
        assertNull(Fechas.leer("Sábado 7 de noviembre"))
    }

    @Test
    fun fechaDelSelectorEnUtc() {
        // medianoche UTC del 20 de diciembre de 2026
        assertEquals("2026-12-20", Fechas.desdeSelector(1_797_724_800_000L))
    }
}
