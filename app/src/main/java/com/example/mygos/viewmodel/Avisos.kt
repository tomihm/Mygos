package com.example.mygos.viewmodel

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

data class Aviso(val texto: String, val esError: Boolean)

// Mensajes cortos que aparecen abajo de la pantalla. Cualquier ViewModel o pantalla los puede mandar
// y se ven aunque la app ya haya navegado a otra pantalla (por ejemplo "Evento publicado")
object Avisos {

    private val _avisos = MutableSharedFlow<Aviso>(extraBufferCapacity = 5)
    val avisos: SharedFlow<Aviso> = _avisos

    fun ok(texto: String) {
        _avisos.tryEmit(Aviso(texto, esError = false))
    }

    fun error(texto: String) {
        _avisos.tryEmit(Aviso(texto, esError = true))
    }
}
