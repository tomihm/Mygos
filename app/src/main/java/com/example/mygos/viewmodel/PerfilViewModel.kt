package com.example.mygos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygos.repository.CuentaRepository
import com.example.mygos.repository.EventoRepository
import com.example.mygos.repository.TribuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class PerfilEstado(
    val correo: String = "",
    val tribus: Int = 0,
    val eventos: Int = 0,
    // La tribu del evento mas cercano que todavia no pasa; null si no tiene ninguna
    val proximoPlan: TribuConEvento? = null,
    // Intereses de todas sus tribus, sin repetir
    val intereses: List<String> = emptyList(),
    val confirmarCierre: Boolean = false
)

class PerfilViewModel(usuarioId: Int) : ViewModel() {

    private val confirmarCierre = MutableStateFlow(false)

    // El correo se lee una vez de Xano; las tribus y eventos se actualizan solos
    val estado: StateFlow<PerfilEstado> = combine(
        // Parte vacio para no esperar a Xano: las tribus y eventos se ven al tiro y el correo aparece cuando llega.
        // Si no hay internet el perfil se muestra igual, sin el correo
        flow {
            emit("")
            emit(try { CuentaRepository.correoDe(usuarioId) } catch (e: Exception) { "" })
        },
        TribuRepository.misTribus(usuarioId),
        EventoRepository.eventos(),
        confirmarCierre
    ) { correo, tribus, eventos, confirmar ->
        // eventos ya viene ordenado por fecha, asi que la primera tribu proxima es la mas cercana
        val proximo = eventos.filter { !it.pasado }
            .firstNotNullOfOrNull { evento -> tribus.find { it.eventoId == evento.id }?.let { TribuConEvento(it, evento) } }
        PerfilEstado(
            correo = correo,
            tribus = tribus.size,
            eventos = eventos.count { it.organizador.id == usuarioId },
            proximoPlan = proximo,
            intereses = tribus.flatMap { it.intereses }.distinct(),
            confirmarCierre = confirmar
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PerfilEstado())

    fun pedirCerrarSesion() {
        confirmarCierre.update { true }
    }

    fun cancelarCierre() {
        confirmarCierre.update { false }
    }

    fun cerrarSesion() {
        confirmarCierre.update { false }
        CuentaRepository.cerrarSesion()
    }
}
