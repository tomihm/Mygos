package com.example.mygos.repository

import com.example.mygos.Publicacion
import com.example.mygos.Usuario
import com.example.mygos.remote.ClienteApi
import com.example.mygos.remote.FotoMuroXano
import com.example.mygos.remote.MygosApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody

// Las fotos del muro estan en Xano: la imagen en su almacenamiento y la fila en la tabla foto_muro. Las nuevas quedan primero
object MuroRepository {

    private val api: MygosApi = ClienteApi.mygos

    private val publicaciones = MutableStateFlow<List<Publicacion>>(emptyList())

    suspend fun cargar() {
        publicaciones.value = api.fotosMuro().map { fila ->
            Publicacion(fila.id ?: 0, fila.tribuId, CuentaRepository.usuario(fila.autorId), fila.foto.ifEmpty { null })
        }
    }

    fun deTribu(tribuId: Int): Flow<List<Publicacion>> {
        return publicaciones.map { lista -> lista.filter { it.tribuId == tribuId }.sortedByDescending { it.id } }
    }

    // Primero sube la imagen (jpg) y despues guarda la fila con la direccion donde quedo
    suspend fun publicar(tribuId: Int, autor: Usuario, imagen: ByteArray) {
        val archivo = MultipartBody.Part.createFormData(
            "imagen",
            "foto_${System.currentTimeMillis()}.jpg",
            RequestBody.create(MediaType.parse("image/jpeg"), imagen)
        )
        val subida = api.subirFoto(archivo)
        val fila = api.crearFotoMuro(FotoMuroXano(tribuId = tribuId, autorId = autor.id, foto = ClienteApi.DOMINIO + subida.path))
        publicaciones.update { it + Publicacion(fila.id ?: 0, tribuId, autor, fila.foto) }
    }
}
