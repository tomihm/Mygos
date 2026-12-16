package com.example.mygos.repository

import com.example.mygos.ui.theme.Azul
import com.example.mygos.ui.theme.Morado
import com.example.mygos.ui.theme.Rosado
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.mygos.Usuario
import com.example.mygos.personasDeEjemplo
import com.example.mygos.remote.ClienteApi
import com.example.mygos.remote.MygosApi
import com.example.mygos.remote.UsuarioXano
import com.example.mygos.remote.CambioPerfil
import com.example.mygos.ui.theme.AzulGris
import com.example.mygos.ui.theme.Dorado
import com.example.mygos.ui.theme.Ladrillo
import com.example.mygos.ui.theme.NaranjaOscuro
import com.example.mygos.ui.theme.TextoGris
import com.example.mygos.ui.theme.Turquesa
import com.example.mygos.ui.theme.VerdeBosque

// Las cuentas y personas estan en la tabla usuario de Xano
object CuentaRepository {

    private val api: MygosApi = ClienteApi.mygos

    // Guarda los datos del usuario con sesion abierta, para que siga dentro al volver a abrir la app
    private lateinit var sesion: SharedPreferences

    // Colores que puede tener el avatar de una cuenta (tambien se eligen al editar el perfil)
    val coloresPerfil = listOf(Turquesa, Ladrillo, Dorado, AzulGris, NaranjaOscuro, VerdeBosque, Rosado, Azul, Morado)

    // Todas las personas de Xano, para cambiar los id de integrantes y autores por su nombre y color
    private var usuarios: List<Usuario> = emptyList()

    // El usuario que inicio sesion, null si nadie ha entrado
    var usuarioActual: Usuario? = null
        private set

    fun iniciar(sesion: SharedPreferences) {
        this.sesion = sesion
    }

    // La sesion se lee del telefono y no de Xano, asi la app abre aunque no haya internet
    fun restaurarSesion() {
        val id = sesion.getInt("usuarioId", -1)
        if (id != -1) {
            usuarioActual = Usuario(
                id,
                sesion.getString("nombre", "") ?: "",
                sesion.getString("iniciales", "") ?: "",
                Color(sesion.getInt("color", 0)),
                fotoDePerfil(id)
            )
        }
    }

    private fun guardarSesion(usuario: Usuario?) {
        usuarioActual = usuario
        if (usuario != null) {
            sesion.edit()
                .putInt("usuarioId", usuario.id)
                .putString("nombre", usuario.nombre)
                .putString("iniciales", usuario.iniciales)
                .putInt("color", usuario.color.toArgb())
                .apply()
        } else {
            sesion.edit().clear().apply()
        }
    }

    // Trae a todas las personas de Xano. Hay que llamarla antes de cargar eventos, tribus, muro o chat
    suspend fun cargarUsuarios() {
        usuarios = api.usuarios().map { aUsuario(it) }
    }

    // Si la persona no esta en la lista se muestra igual, con un nombre generico
    fun usuario(id: Int): Usuario {
        return usuarios.find { it.id == id } ?: Usuario(id, "Usuario", "?", TextoGris)
    }

    // Xano entrega todas las cuentas y aqui se busca la del correo. Si fueran muchas, convendria buscarla en Xano
    suspend fun iniciarSesion(correo: String, clave: String): Usuario? {
        val cuenta = buscar(correo)
        guardarSesion(if (cuenta != null && cuenta.clave == clave) aUsuario(cuenta) else null)
        return usuarioActual
    }

    // La cuenta sigue guardada en Xano; solo se olvida quien esta usando la app
    fun cerrarSesion() {
        guardarSesion(null)
    }

    // El correo para mostrarlo en el perfil
    suspend fun correoDe(usuarioId: Int): String {
        return api.usuario(usuarioId).correo
    }

    suspend fun existeCorreo(correo: String): Boolean {
        return buscar(correo) != null
    }

    suspend fun crearCuenta(nombre: String, correo: String, clave: String): Usuario {
        val color = coloresPerfil[api.usuarios().size % coloresPerfil.size]
        val nueva = api.crearUsuario(
            UsuarioXano(
                nombre = nombre.trim(),
                iniciales = inicialesDe(nombre),
                color = color.toArgb(),
                correo = correo.trim().lowercase(),
                clave = clave
            )
        )
        val usuario = aUsuario(nueva)
        guardarSesion(usuario)
        return usuario
    }

    // Guarda el nombre y color nuevos en Xano y en la sesion del telefono
    suspend fun editarPerfil(nombre: String, color: Color): Usuario {
        val actual = usuarioActual ?: error("No hay sesion")
        val fila = api.editarUsuario(actual.id, CambioPerfil(nombre.trim(), inicialesDe(nombre), color.toArgb()))
        val usuario = aUsuario(fila)
        usuarios = usuarios.map { if (it.id == usuario.id) usuario else it }
        guardarSesion(usuario)
        return usuario
    }

    // "Vale_M" -> "VM", "Tomas" -> "TO"
    fun inicialesDe(nombre: String): String {
        val palabras = nombre.trim().split(" ", ".", "_").filter { it.isNotEmpty() }
        val iniciales = if (palabras.size >= 2) "${palabras[0][0]}${palabras[1][0]}" else palabras[0].take(2)
        return iniciales.uppercase()
    }

    // Las personas sin cuenta tienen el correo vacio, asi que nunca calzan con un correo escrito
    private suspend fun buscar(correo: String): UsuarioXano? {
        val limpio = correo.trim().lowercase()
        return api.usuarios().find { it.correo.isNotEmpty() && it.correo == limpio }
    }

    private fun aUsuario(fila: UsuarioXano): Usuario {
        val id = fila.id ?: 0
        return Usuario(id, fila.nombre, fila.iniciales, Color(fila.color), fotoDePerfil(id))
    }

    // Las personas de ejemplo recuperan su foto; las cuentas nuevas no tienen
    private fun fotoDePerfil(id: Int): Int? = personasDeEjemplo.find { it.id == id }?.foto
}
