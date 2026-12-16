package com.example.mygos.viewmodel

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygos.Publicacion
import com.example.mygos.Tribu
import com.example.mygos.Usuario
import com.example.mygos.repository.CuentaRepository
import com.example.mygos.repository.MuroRepository
import com.example.mygos.repository.TribuRepository
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// insignias guarda "idPersona:insignia" de las que ya se dieron, para pintar el chip marcado
data class MuroEstado(
    val tribu: Tribu? = null,
    val publicaciones: List<Publicacion> = emptyList(),
    val insignias: Set<String> = emptySet(),
    val subiendo: Boolean = false,
    val error: String = ""
)

class MuroViewModel(tribuId: Int, private val usuario: Usuario) : ViewModel() {

    private val local = MutableStateFlow(MuroEstado())

    val estado: StateFlow<MuroEstado> = combine(
        local,
        TribuRepository.tribu(tribuId),
        MuroRepository.deTribu(tribuId)
    ) { actual, tribu, publicaciones ->
        actual.copy(tribu = tribu, publicaciones = publicaciones)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MuroEstado())

    init {
        viewModelScope.launch {
            try {
                CuentaRepository.cargarUsuarios()
                MuroRepository.cargar()
            } catch (e: Exception) {
                local.update { it.copy(error = SIN_CONEXION) }
            }
        }
    }

    // Se llama cuando la camara termino de guardar la foto. Se achica y se sube a Xano
    fun publicarFoto(foto: String, resolver: ContentResolver) {
        val tribu = estado.value.tribu ?: return
        local.update { it.copy(subiendo = true) }
        viewModelScope.launch {
            try {
                val imagen = withContext(Dispatchers.IO) { comprimir(foto, resolver) }
                if (imagen == null) {
                    local.update { it.copy(error = "No se pudo leer la foto") }
                } else {
                    MuroRepository.publicar(tribu.id, usuario, imagen)
                    Avisos.ok("Foto publicada en el muro")
                }
            } catch (e: Exception) {
                local.update { it.copy(error = SIN_CONEXION) }
            }
            local.update { it.copy(subiendo = false) }
        }
    }

    // inSampleSize = 4 la deja a un cuarto del tamano y se guarda como jpg, asi pesa poco al subirla
    private fun comprimir(foto: String, resolver: ContentResolver): ByteArray? {
        val opciones = BitmapFactory.Options().apply { inSampleSize = 4 }
        val bitmap = resolver.openInputStream(Uri.parse(foto))?.use { BitmapFactory.decodeStream(it, null, opciones) } ?: return null
        val salida = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, salida)
        return salida.toByteArray()
    }

    fun errorMostrado() {
        local.update { it.copy(error = "") }
    }

    // Tocar una insignia la da y tocarla otra vez la quita
    fun alternarInsignia(personaId: Int, insignia: String) {
        val clave = "$personaId:$insignia"
        local.update { it.copy(insignias = if (clave in it.insignias) it.insignias - clave else it.insignias + clave) }
    }
}
