package com.example.mygos.repository

import com.example.mygos.Evento
import com.example.mygos.R
import com.example.mygos.Tribu
import com.example.mygos.Usuario
import com.example.mygos.remote.ClienteApi
import com.example.mygos.remote.EventoXano
import com.example.mygos.remote.MygosApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.TimeZone

// Los eventos estan en Xano. Se arman junto a las tribus para saber cuantas tiene
// cada uno y si el usuario ya esta en alguna
object EventoRepository {

    private val api: MygosApi = ClienteApi.mygos

    val categorias = listOf("Todos", "Música", "Cine", "Juegos")

    private val base = MutableStateFlow<List<Evento>>(emptyList())

    private val meses = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
    private val dias = listOf("Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")

    suspend fun cargar() {
        base.value = api.eventos().map { aEvento(it) }
    }

    // Flow: cada vez que cambian los eventos o las tribus, entrega la lista de nuevo
    fun eventos(): Flow<List<Evento>> {
        return combine(base, TribuRepository.tribus) { eventos, tribus -> eventos.map { completar(it, tribus) } }
    }

    fun evento(id: Int): Flow<Evento?> {
        return eventos().map { lista -> lista.find { it.id == id } }
    }

    fun deOrganizador(usuarioId: Int): Flow<List<Evento>> {
        return eventos().map { lista -> lista.filter { it.organizador.id == usuarioId } }
    }

    // fechaUtc es lo que entrega el DatePicker: la medianoche del dia elegido en hora UTC
    suspend fun publicar(
        titulo: String,
        categoria: String,
        fechaUtc: Long,
        hora: String,
        lugar: String,
        descripcion: String,
        organizador: Usuario
    ) {
        val dia = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = fechaUtc }
        val numero = dia.get(Calendar.DAY_OF_MONTH)
        val mes = meses[dia.get(Calendar.MONTH)]
        val nuevo = api.crearEvento(
            EventoXano(
                titulo = titulo.trim(),
                organizadorId = organizador.id,
                hora = hora,
                mes = mes.take(3).uppercase(),
                dia = numero.toString().padStart(2, '0'),
                categoria = categoria,
                foto = when (categoria) {
                    "Cine" -> "evento_cine"
                    "Juegos" -> "evento_juegos"
                    else -> "evento_vinilos"
                },
                // el organizador aparece como primer asistente
                asistentes = listOf(organizador.id),
                fecha = "${dias[dia.get(Calendar.DAY_OF_WEEK) - 1]} $numero de $mes",
                horario = hora,
                lugar = lugar.trim(),
                // Los eventos nuevos quedan en el centro de Santiago porque el formulario todavia no pide la ubicacion
                latitud = -33.4372,
                longitud = -70.6506,
                detalleLugar = "Publicado por ${organizador.nombre}",
                descripcion = descripcion.trim(),
                buscanGrupo = 0
            )
        )
        base.update { it + aEvento(nuevo) }
    }

    // Xano guarda el nombre de la imagen y aqui se cambia por la imagen de res/drawable
    private fun fotoDe(nombre: String): Int = when (nombre) {
        "evento_jazz" -> R.drawable.evento_jazz
        "evento_cine" -> R.drawable.evento_cine
        "evento_juegos" -> R.drawable.evento_juegos
        else -> R.drawable.evento_vinilos
    }

    private fun aEvento(fila: EventoXano) = Evento(
        id = fila.id ?: 0,
        titulo = fila.titulo,
        organizador = CuentaRepository.usuario(fila.organizadorId),
        hora = fila.hora,
        mes = fila.mes,
        dia = fila.dia,
        categoria = fila.categoria,
        foto = fotoDe(fila.foto),
        // tribus y yaTienesTribu se calculan en completar
        tribus = 0,
        yaTienesTribu = false,
        asistentes = fila.asistentes.map { CuentaRepository.usuario(it) },
        fecha = fila.fecha,
        horario = fila.horario,
        lugar = fila.lugar,
        latitud = fila.latitud,
        longitud = fila.longitud,
        detalleLugar = fila.detalleLugar,
        descripcion = fila.descripcion,
        buscanGrupo = fila.buscanGrupo
    )

    private fun completar(evento: Evento, tribus: List<Tribu>): Evento {
        val delEvento = tribus.filter { it.eventoId == evento.id }
        val usuarioId = CuentaRepository.usuarioActual?.id
        return evento.copy(
            tribus = delEvento.size,
            yaTienesTribu = delEvento.any { tribu -> tribu.integrantes.any { it.id == usuarioId } }
        )
    }
}
