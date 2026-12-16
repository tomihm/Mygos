package com.example.mygos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygos.Evento
import com.example.mygos.repository.CuentaRepository
import com.example.mygos.repository.EventoRepository
import com.example.mygos.repository.TribuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExplorarEstado(
    val categorias: List<String> = EventoRepository.categorias,
    val categoria: String = "Todos",
    val eventos: List<Evento> = emptyList(),
    val misTribus: Int = 0,
    val error: String = "",
    // true mientras llegan los datos de Xano, para mostrar el esqueleto de las tarjetas
    val cargando: Boolean = true
)

class ExplorarViewModel(usuarioId: Int) : ViewModel() {

    private val categoria = MutableStateFlow("Todos")
    private val error = MutableStateFlow("")
    private val cargando = MutableStateFlow(true)

    // Explorar es la primera pantalla, asi que aqui se traen de Xano las personas, las tribus y los eventos.
    // Las personas van primero porque las tribus y eventos las necesitan
    init {
        cargar()
    }

    fun cargar() {
        cargando.value = true
        viewModelScope.launch {
            try {
                CuentaRepository.cargarUsuarios()
                TribuRepository.cargar()
                EventoRepository.cargar()
            } catch (e: Exception) {
                error.value = SIN_CONEXION
            }
            cargando.value = false
        }
    }

    // combine: se recalcula cuando cambia la categoria, los eventos o las tribus del usuario
    val estado: StateFlow<ExplorarEstado> = combine(
        categoria,
        EventoRepository.eventos(),
        TribuRepository.misTribus(usuarioId),
        error,
        cargando
    ) { elegida, eventos, misTribus, mensaje, cargandoAhora ->
        // Los eventos que ya pasaron no se muestran
        val proximos = eventos.filter { !it.pasado }
        ExplorarEstado(
            categoria = elegida,
            eventos = if (elegida == "Todos") proximos else proximos.filter { it.categoria == elegida },
            misTribus = misTribus.size,
            error = mensaje,
            cargando = cargandoAhora
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExplorarEstado())

    fun elegirCategoria(nueva: String) {
        categoria.value = nueva
    }

    fun errorMostrado() {
        error.value = ""
    }
}
