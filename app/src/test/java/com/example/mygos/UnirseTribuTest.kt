package com.example.mygos

import com.example.mygos.data.tribusIniciales
import com.example.mygos.repository.puedeUnirse
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Vale (id 1) esta en la Tribu Primera Fila del evento 1 y en ninguna del evento 2
class UnirseTribuTest {

    @Test
    fun conCupoYSinTribuPuedeUnirse() {
        assertTrue(puedeUnirse(3, 6, tribusIniciales, 2, valeM.id))
    }

    @Test
    fun tribuLlenaNoDeja() {
        assertFalse(puedeUnirse(6, 6, tribusIniciales, 2, valeM.id))
    }

    @Test
    fun yaTieneTribuEnElEventoNoDeja() {
        assertFalse(puedeUnirse(2, 5, tribusIniciales, 1, valeM.id))
    }
}
