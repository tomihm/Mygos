package com.example.mygos.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygos.Usuario
import com.example.mygos.repository.CuentaRepository
import com.example.mygos.validacion.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditarPerfilEstado(
    val nombre: String = "",
    val color: Color = Color.Gray,
    val errorNombre: String = "",
    val enviando: Boolean = false,
    val guardado: Boolean = false,
    val error: String = ""
)

class EditarPerfilViewModel(usuario: Usuario) : ViewModel() {

    // Parte con los datos actuales para que el usuario solo cambie lo que quiera
    private val _estado = MutableStateFlow(EditarPerfilEstado(nombre = usuario.nombre, color = usuario.color))
    val estado: StateFlow<EditarPerfilEstado> = _estado.asStateFlow()

    fun cambiarNombre(valor: String) {
        _estado.update { it.copy(nombre = valor, errorNombre = if (it.errorNombre.isNotEmpty()) Validaciones.nombre(valor) else "") }
    }

    fun elegirColor(valor: Color) {
        _estado.update { it.copy(color = valor) }
    }

    fun guardar() {
        val actual = _estado.value
        val error = Validaciones.nombre(actual.nombre)
        if (error.isNotEmpty()) {
            _estado.update { it.copy(errorNombre = error) }
            return
        }
        if (actual.enviando) return
        _estado.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                CuentaRepository.editarPerfil(actual.nombre, actual.color)
                _estado.update { it.copy(enviando = false, guardado = true) }
            } catch (e: Exception) {
                _estado.update { it.copy(enviando = false, error = SIN_CONEXION) }
            }
        }
    }

    fun errorMostrado() {
        _estado.update { it.copy(error = "") }
    }
}
