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
import java.text.Normalizer

data class ExplorarEstado(
    val categorias: List<String> = EventoRepository.categorias,
    val categoria: String = "Todos",
    val busqueda: String = "",
    val eventos: List<Evento> = emptyList(),
    val misTribus: Int = 0,
    val error: String = "",
    // true mientras llegan los datos de Xano, para mostrar el esqueleto de las tarjetas
    val cargando: Boolean = true
)

class ExplorarViewModel(usuarioId: Int) : ViewModel() {

    private val categoria = MutableStateFlow("Todos")
    private val busqueda = MutableStateFlow("")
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

    // combine: se recalcula cuando cambia la categoria, la busqueda, los eventos o las tribus del usuario.
    // La categoria y la busqueda van juntas porque combine recibe hasta 5 flujos
    val estado: StateFlow<ExplorarEstado> = combine(
        combine(categoria, busqueda) { c, b -> c to b },
        EventoRepository.eventos(),
        TribuRepository.misTribus(usuarioId),
        error,
        cargando
    ) { (elegida, texto), eventos, misTribus, mensaje, cargandoAhora ->
        // Los eventos que ya pasaron no se muestran
        val proximos = eventos.filter { !it.pasado }
        val deCategoria = if (elegida == "Todos") proximos else proximos.filter { it.categoria == elegida }
        ExplorarEstado(
            categoria = elegida,
            busqueda = texto,
            eventos = deCategoria.filter { coincide(it, texto) },
            misTribus = misTribus.size,
            error = mensaje,
            cargando = cargandoAhora
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExplorarEstado())

    fun elegirCategoria(nueva: String) {
        categoria.value = nueva
    }

    fun buscar(texto: String) {
        busqueda.value = texto
    }

    fun errorMostrado() {
        error.value = ""
    }
}

// Busca en el nombre, el lugar y el organizador, sin importar mayusculas ni tildes
fun coincide(evento: Evento, texto: String): Boolean {
    val buscado = sinTildes(texto.trim())
    if (buscado.isEmpty()) return true
    return listOf(evento.titulo, evento.lugar, evento.organizador.nombre).any { sinTildes(it).contains(buscado) }
}

private fun sinTildes(texto: String): String {
    return Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}"), "")
}
