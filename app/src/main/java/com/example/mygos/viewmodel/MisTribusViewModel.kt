package com.example.mygos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygos.Evento
import com.example.mygos.Tribu
import com.example.mygos.repository.EventoRepository
import com.example.mygos.repository.TribuRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn

// Cada tribu va junto a su evento para mostrar el nombre, la fecha y la foto
data class TribuConEvento(val tribu: Tribu, val evento: Evento)

class MisTribusViewModel(usuarioId: Int) : ViewModel() {

    val recargando = MutableStateFlow(false)

    // Al deslizar hacia abajo se vuelven a pedir las tribus y eventos a Xano. Si falla se queda con lo que tenia
    fun recargar() {
        recargando.value = true
        viewModelScope.launch {
            try {
                TribuRepository.cargar()
                EventoRepository.cargar()
            } catch (e: Exception) {
            }
            recargando.value = false
        }
    }

    val tribus: StateFlow<List<TribuConEvento>> = combine(
        TribuRepository.misTribus(usuarioId),
        EventoRepository.eventos()
    ) { tribus, eventos ->
        tribus.mapNotNull { tribu ->
            eventos.find { it.id == tribu.eventoId }?.let { TribuConEvento(tribu, it) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Los 3 eventos mas cercanos donde todavia no tiene tribu (los eventos ya vienen ordenados por fecha)
    val sugeridos: StateFlow<List<Evento>> = EventoRepository.eventos()
        .map { eventos -> eventos.filter { !it.pasado && !it.yaTienesTribu }.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
