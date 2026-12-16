package com.example.mygos.remote

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

// Filas de las tablas de Xano tal como llegan en el JSON. Las personas se guardan por su id
// y el repositorio las cambia por el Usuario completo. id es null al crear: Xano lo asigna

data class UsuarioXano(
    val id: Int? = null,
    val nombre: String,
    val iniciales: String,
    // Color guardado como numero ARGB
    val color: Int,
    val correo: String,
    val clave: String
)

data class EventoXano(
    val id: Int? = null,
    val titulo: String,
    @SerializedName("organizador_id") val organizadorId: Int,
    val hora: String,
    val mes: String,
    val dia: String,
    val categoria: String,
    // Nombre de la imagen en res/drawable, por ejemplo "evento_jazz"
    val foto: String,
    val asistentes: List<Int>,
    val fecha: String,
    val horario: String,
    val lugar: String,
    val latitud: Double,
    val longitud: Double,
    @SerializedName("detalle_lugar") val detalleLugar: String,
    val descripcion: String,
    @SerializedName("buscan_grupo") val buscanGrupo: Int
)

data class TribuXano(
    val id: Int? = null,
    @SerializedName("evento_id") val eventoId: Int,
    val nombre: String,
    val integrantes: List<Int>,
    val cupos: Int,
    val intereses: List<String>,
    val plan: String,
    val afinidad: Int
)

// Lo que se puede cambiar al editar el perfil
data class CambioPerfil(val nombre: String, val iniciales: String, val color: Int)

// Solo se cambian los integrantes al unirse o salir de una tribu
data class CambioIntegrantes(val integrantes: List<Int>)

data class FotoMuroXano(
    val id: Int? = null,
    @SerializedName("tribu_id") val tribuId: Int,
    @SerializedName("autor_id") val autorId: Int,
    // Direccion de la imagen en Xano; vacio en las fotos de ejemplo
    val foto: String
)

data class MensajeXano(
    val id: Int? = null,
    @SerializedName("tribu_id") val tribuId: Int,
    @SerializedName("autor_id") val autorId: Int,
    val texto: String
)

// Lo que responde Xano al subir una imagen. path va pegado al dominio de Xano para armar la direccion
data class ImagenSubida(val path: String)

// Endpoints de las tablas de la app. Xano genero el CRUD de cada tabla; aqui estan solo los que se usan
interface MygosApi {

    @GET("usuario")
    suspend fun usuarios(): List<UsuarioXano>

    @GET("usuario/{id}")
    suspend fun usuario(@Path("id") id: Int): UsuarioXano

    @POST("usuario")
    suspend fun crearUsuario(@Body usuario: UsuarioXano): UsuarioXano

    @GET("evento")
    suspend fun eventos(): List<EventoXano>

    @POST("evento")
    suspend fun crearEvento(@Body evento: EventoXano): EventoXano

    @GET("tribu")
    suspend fun tribus(): List<TribuXano>

    @GET("tribu/{id}")
    suspend fun tribu(@Path("id") id: Int): TribuXano

    @PATCH("usuario/{id}")
    suspend fun editarUsuario(@Path("id") id: Int, @Body cambio: CambioPerfil): UsuarioXano

    @PATCH("tribu/{id}")
    suspend fun cambiarIntegrantes(@Path("id") id: Int, @Body cambio: CambioIntegrantes): TribuXano

    @GET("foto_muro")
    suspend fun fotosMuro(): List<FotoMuroXano>

    @POST("foto_muro")
    suspend fun crearFotoMuro(@Body foto: FotoMuroXano): FotoMuroXano

    @GET("mensaje")
    suspend fun mensajes(): List<MensajeXano>

    @POST("mensaje")
    suspend fun crearMensaje(@Body mensaje: MensajeXano): MensajeXano

    // Sube el archivo de la imagen. Xano lo guarda y devuelve donde quedo
    @Multipart
    @POST("subir_foto")
    suspend fun subirFoto(@Part imagen: MultipartBody.Part): ImagenSubida
}
