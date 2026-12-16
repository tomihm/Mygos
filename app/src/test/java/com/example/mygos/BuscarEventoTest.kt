package com.example.mygos

import com.example.mygos.data.eventosIniciales
import com.example.mygos.viewmodel.coincide
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuscarEventoTest {

    // "Festival de Jazz en el Parque", en Parque Central, de Productora Sonora
    private val jazz = eventosIniciales[0]

    @Test
    fun buscaSinImportarMayusculasNiTildes() {
        assertTrue(coincide(jazz, "JAZZ"))
        assertTrue(coincide(jazz.copy(titulo = "Música en vivo"), "musica"))
    }

    @Test
    fun buscaEnLugarYOrganizador() {
        assertTrue(coincide(jazz, "parque central"))
        assertTrue(coincide(jazz, "sonora"))
    }

    @Test
    fun busquedaVaciaMuestraTodoYOtraPalabraNo() {
        assertTrue(coincide(jazz, "  "))
        assertFalse(coincide(jazz, "catan"))
    }
}
