package com.example.mygos.repository

import com.example.mygos.Mensaje
import com.example.mygos.Usuario
import com.example.mygos.remote.ClienteApi
import com.example.mygos.remote.MensajeXano
import com.example.mygos.remote.MygosApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// Mensajes del chat de cada tribu, guardados en Xano y en el orden en que se enviaron
object ChatRepository {

    private val api: MygosApi = ClienteApi.mygos

    private val mensajes = MutableStateFlow<List<Mensaje>>(emptyList())

    // Xano entrega todos los mensajes y deTribu deja los de una tribu. Si fueran muchos, convendria filtrarlos en Xano
    suspend fun cargar() {
        mensajes.value = api.mensajes().map { fila ->
            Mensaje(fila.id ?: 0, fila.tribuId, CuentaRepository.usuario(fila.autorId), fila.texto)
        }
    }

    fun deTribu(tribuId: Int): Flow<List<Mensaje>> {
        return mensajes.map { lista -> lista.filter { it.tribuId == tribuId }.sortedBy { it.id } }
    }

    suspend fun enviar(tribuId: Int, autor: Usuario, texto: String) {
        val fila = api.crearMensaje(MensajeXano(tribuId = tribuId, autorId = autor.id, texto = texto.trim()))
        mensajes.update { it + Mensaje(fila.id ?: 0, tribuId, autor, fila.texto) }
    }
}
