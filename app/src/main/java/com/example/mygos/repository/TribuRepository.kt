package com.example.mygos.repository

import com.example.mygos.Tribu
import com.example.mygos.Usuario
import com.example.mygos.remote.CambioIntegrantes
import com.example.mygos.remote.ClienteApi
import com.example.mygos.remote.MygosApi
import com.example.mygos.remote.TribuXano
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// Las tribus estan en Xano. Aqui queda la ultima lista que se trajo, para que las pantallas se actualicen solas
object TribuRepository {

    private val api: MygosApi = ClienteApi.mygos

    private val _tribus = MutableStateFlow<List<Tribu>>(emptyList())
    val tribus: StateFlow<List<Tribu>> = _tribus.asStateFlow()

    suspend fun cargar() {
        _tribus.value = api.tribus().map { aTribu(it) }
    }

    fun tribusDe(eventoId: Int): Flow<List<Tribu>> {
        return tribus.map { lista -> lista.filter { it.eventoId == eventoId } }
    }

    fun tribu(id: Int): Flow<Tribu?> {
        return tribus.map { lista -> lista.find { it.id == id } }
    }

    // Las tribus donde el usuario es integrante, para "Mis tribus"
    fun misTribus(usuarioId: Int): Flow<List<Tribu>> {
        return tribus.map { lista -> lista.filter { tribu -> tribu.integrantes.any { it.id == usuarioId } } }
    }

    // Antes de unirse se vuelve a leer la tribu en Xano, por si otra persona tomo el ultimo cupo.
    // Devuelve false si la tribu ya no tiene cupos o si el usuario ya esta en otra tribu del mismo evento
    suspend fun unirse(tribu: Tribu, usuario: Usuario): Boolean {
        val actual = api.tribu(tribu.id)
        if (usuario.id in actual.integrantes) return true
        if (!puedeUnirse(actual.integrantes.size, actual.cupos, _tribus.value, actual.eventoId, usuario.id)) return false
        guardarIntegrantes(tribu.id, actual.integrantes + usuario.id)
        return true
    }

    // Saca al usuario de la tribu y su cupo queda libre para otra persona
    suspend fun salir(tribu: Tribu, usuario: Usuario) {
        val actual = api.tribu(tribu.id)
        guardarIntegrantes(tribu.id, actual.integrantes - usuario.id)
    }

    private suspend fun guardarIntegrantes(tribuId: Int, integrantes: List<Int>) {
        val cambiada = aTribu(api.cambiarIntegrantes(tribuId, CambioIntegrantes(integrantes)))
        _tribus.update { lista -> lista.map { if (it.id == tribuId) cambiada else it } }
    }

    private fun aTribu(fila: TribuXano) = Tribu(
        id = fila.id ?: 0,
        eventoId = fila.eventoId,
        nombre = fila.nombre,
        integrantes = fila.integrantes.map { CuentaRepository.usuario(it) },
        cupos = fila.cupos,
        intereses = fila.intereses,
        plan = fila.plan,
        afinidad = fila.afinidad
    )
}

// Hay cupo y el usuario no esta en ninguna tribu de ese evento
fun puedeUnirse(integrantes: Int, cupos: Int, tribus: List<Tribu>, eventoId: Int, usuarioId: Int): Boolean {
    if (integrantes >= cupos) return false
    return tribus.none { otra -> otra.eventoId == eventoId && otra.integrantes.any { it.id == usuarioId } }
}
