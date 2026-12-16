package com.example.mygos

import com.example.mygos.repository.CuentaRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class InicialesTest {

    @Test
    fun dosPalabrasUsanLaPrimeraLetraDeCadaUna() {
        assertEquals("VM", CuentaRepository.inicialesDe("Vale_M"))
        assertEquals("VM", CuentaRepository.inicialesDe("vale morales"))
    }

    @Test
    fun unaPalabraUsaSusDosPrimerasLetras() {
        assertEquals("TO", CuentaRepository.inicialesDe("  tomas "))
    }
}
