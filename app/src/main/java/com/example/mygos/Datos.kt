package com.example.mygos

import androidx.compose.ui.graphics.Color
import com.example.mygos.R
import com.example.mygos.ui.theme.Azul
import com.example.mygos.ui.theme.AzulClaro
import com.example.mygos.ui.theme.AzulGris
import com.example.mygos.ui.theme.Dorado
import com.example.mygos.ui.theme.Ladrillo
import com.example.mygos.ui.theme.Morado
import com.example.mygos.ui.theme.Rosado
import com.example.mygos.ui.theme.Turquesa
import com.example.mygos.ui.theme.VerdeBosque

// foto es una imagen de res/drawable; null si el usuario no tiene (se muestran sus iniciales)
data class Usuario(val id: Int, val nombre: String, val iniciales: String, val color: Color, val foto: Int? = null)

data class Cuenta(val correo: String, val clave: String, val usuario: Usuario)

data class Evento(
    val id: Int,
    val titulo: String,
    val organizador: Usuario,
    val hora: String,
    val mes: String,
    val dia: String,
    val categoria: String,
    val foto: Int,
    val tribus: Int,
    val yaTienesTribu: Boolean,
    val asistentes: List<Usuario>,
    val fecha: String,
    val horario: String,
    val lugar: String,
    // Coordenadas del lugar, para medir la distancia en el modo encuentro
    val latitud: Double,
    val longitud: Double,
    val detalleLugar: String,
    val descripcion: String,
    val buscanGrupo: Int,
    // true si la fecha ya paso: no sale en Explorar y su tribu pasa a "Pasadas"
    val pasado: Boolean = false
)

data class Tribu(
    val id: Int,
    val eventoId: Int,
    val nombre: String,
    val integrantes: List<Usuario>,
    val cupos: Int,
    val intereses: List<String>,
    val plan: String,
    val afinidad: Int
)

// foto es la direccion de la imagen guardada en Xano. Las de ejemplo no tienen foto y se pintan con el color del autor
data class Publicacion(val id: Int, val tribuId: Int, val autor: Usuario, val foto: String?)

data class Mensaje(val id: Int, val tribuId: Int, val autor: Usuario, val texto: String)

val valeM = Usuario(1, "Vale_M", "VM", Rosado, R.drawable.perfil_vale)
val nicoT = Usuario(2, "Nico.T", "NT", Azul, R.drawable.perfil_nico)
val camiR = Usuario(3, "Cami_R", "CR", Morado, R.drawable.perfil_cami)

// Las mismas personas que estan en la tabla usuario de Xano, con el mismo id.
// Las previews las usan y de aqui sale la foto de perfil de cada una (Xano no guarda fotos de perfil)
// Estos no tienen cuenta: en Xano su correo y clave quedan vacios
val anaL = Usuario(4, "Ana.L", "AL", Dorado, R.drawable.perfil_ana)
val sofiB = Usuario(5, "Sofi.B", "SB", Turquesa, R.drawable.perfil_sofi)
val rodriF = Usuario(6, "Rodri.F", "RF", Ladrillo, R.drawable.perfil_rodri)
val daniK = Usuario(7, "Dani.K", "DK", AzulGris, R.drawable.perfil_dani)
val juanP = Usuario(8, "Juan.P", "JP", VerdeBosque, R.drawable.perfil_juan)

val productoraSonora = Usuario(9, "Productora Sonora", "PS", AzulClaro)
val cineclubNorte = Usuario(10, "Cineclub Norte", "CN", Morado)
val ludotecaCentral = Usuario(11, "Ludoteca Central", "LC", VerdeBosque)

val personasDeEjemplo = listOf(valeM, nicoT, camiR, anaL, sofiB, rodriF, daniK, juanP, productoraSonora, cineclubNorte, ludotecaCentral)
