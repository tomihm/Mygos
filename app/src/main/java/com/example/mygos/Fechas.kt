package com.example.mygos

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// Xano guarda la fecha del evento como "2026-12-20". Aqui se arman los textos que muestra la app
// (HOY 20, "Mañana · domingo 20 de diciembre") comparando con el dia de hoy del telefono
object Fechas {

    private val meses = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
    private val dias = listOf("domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado")

    // Devuelve null si el texto no es una fecha "aaaa-mm-dd" (por ejemplo eventos antiguos)
    fun leer(texto: String): Calendar? {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formato.isLenient = false
        val fecha = try {
            formato.parse(texto)
        } catch (e: Exception) {
            null
        } ?: return null
        return Calendar.getInstance().apply { time = fecha }
    }

    // El DatePicker entrega la medianoche en UTC, por eso se lee en UTC
    fun desdeSelector(fechaUtc: Long): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formato.timeZone = TimeZone.getTimeZone("UTC")
        return formato.format(fechaUtc)
    }

    // Cuantos dias faltan: 0 es hoy, 1 mañana, negativo si ya paso
    fun diasHasta(fecha: Calendar, hoy: Calendar): Int {
        val a = medianoche(hoy)
        val b = medianoche(fecha)
        // round: los dias con cambio de horario duran 23 o 25 horas
        return Math.round((b - a) / 86_400_000.0).toInt()
    }

    // Texto chico arriba del numero en la tarjeta: HOY o el mes abreviado (DIC)
    fun etiquetaMes(fecha: Calendar, hoy: Calendar): String {
        return if (diasHasta(fecha, hoy) == 0) "HOY" else meses[fecha.get(Calendar.MONTH)].take(3).uppercase()
    }

    fun numeroDia(fecha: Calendar): String = fecha.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')

    // "Hoy · martes 16 de diciembre", "Mañana · ..." o "Sábado 20 de diciembre"
    fun textoLargo(fecha: Calendar, hoy: Calendar): String {
        val texto = "${dias[fecha.get(Calendar.DAY_OF_WEEK) - 1]} ${fecha.get(Calendar.DAY_OF_MONTH)} de ${meses[fecha.get(Calendar.MONTH)]}"
        return when (diasHasta(fecha, hoy)) {
            0 -> "Hoy · $texto"
            1 -> "Mañana · $texto"
            else -> texto.replaceFirstChar { it.uppercase() }
        }
    }

    private fun medianoche(dia: Calendar): Long {
        val copia = dia.clone() as Calendar
        copia.set(Calendar.HOUR_OF_DAY, 0)
        copia.set(Calendar.MINUTE, 0)
        copia.set(Calendar.SECOND, 0)
        copia.set(Calendar.MILLISECOND, 0)
        return copia.timeInMillis
    }
}
