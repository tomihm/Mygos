package com.example.mygos.ui.perfil

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mygos.Usuario
import com.example.mygos.repository.CuentaRepository
import com.example.mygos.ui.componentes.Avatar
import com.example.mygos.ui.componentes.BotonNaranja
import com.example.mygos.ui.componentes.Cabecera
import com.example.mygos.ui.componentes.CampoTexto
import com.example.mygos.ui.componentes.Etiqueta
import com.example.mygos.ui.theme.Fondo
import com.example.mygos.ui.theme.MygosTheme
import com.example.mygos.ui.theme.Nunito
import com.example.mygos.ui.theme.TextoClaro
import com.example.mygos.ui.theme.TextoSuave
import com.example.mygos.valeM
import com.example.mygos.viewmodel.EditarPerfilEstado
import com.example.mygos.viewmodel.EditarPerfilViewModel

@Composable
fun EditarPerfilRuta(
    usuario: Usuario,
    onVolver: () -> Unit,
    viewModel: EditarPerfilViewModel = viewModel { EditarPerfilViewModel(usuario) }
) {
    val context = LocalContext.current
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(estado.guardado) {
        if (estado.guardado) {
            Toast.makeText(context, "Perfil actualizado", Toast.LENGTH_SHORT).show()
            onVolver()
        }
    }
    LaunchedEffect(estado.error) {
        if (estado.error.isNotEmpty()) {
            Toast.makeText(context, estado.error, Toast.LENGTH_SHORT).show()
            viewModel.errorMostrado()
        }
    }
    EditarPerfilScreen(
        usuario = usuario,
        estado = estado,
        onVolver = onVolver,
        onNombre = viewModel::cambiarNombre,
        onColor = viewModel::elegirColor,
        onGuardar = viewModel::guardar
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditarPerfilScreen(
    usuario: Usuario,
    estado: EditarPerfilEstado,
    onVolver: () -> Unit,
    onNombre: (String) -> Unit,
    onColor: (Color) -> Unit,
    onGuardar: () -> Unit
) {
    // Vista previa con lo que se esta escribiendo, antes de guardar
    val previa = usuario.copy(
        nombre = estado.nombre,
        iniciales = if (estado.nombre.isNotBlank()) CuentaRepository.inicialesDe(estado.nombre) else "?",
        color = estado.color
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .navigationBarsPadding()
            .imePadding()
    ) {
        Cabecera(titulo = "Editar perfil", subtitulo = "Así te ve tu tribu", onVolver = onVolver)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Avatar(usuario = previa, tamano = 120.dp, tamanoTexto = 40.sp, borde = 4.dp, colorBorde = estado.color)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = estado.nombre.ifBlank { "Tu nombre" },
                color = TextoClaro,
                fontFamily = Nunito,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            CampoTexto(
                valor = estado.nombre,
                onCambio = onNombre,
                etiqueta = "Nombre de usuario",
                icono = Icons.Filled.Person,
                error = estado.errorNombre,
                ayuda = "Entre 3 y 20 caracteres",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Etiqueta("Tu color")
                Spacer(modifier = Modifier.height(4.dp))
                Text("Se usa en tu avatar y en tu portada", color = TextoSuave, fontFamily = Nunito, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (color in CuentaRepository.coloresPerfil) {
                        CirculoColor(color, elegido = color == estado.color, onClick = { onColor(color) })
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)) {
            BotonNaranja(texto = if (estado.enviando) "Guardando..." else "Guardar cambios", onClick = onGuardar)
        }
    }
}

@Composable
private fun CirculoColor(color: Color, elegido: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(color)
            .border(if (elegido) 3.dp else 0.dp, TextoClaro, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (elegido) {
            Icon(Icons.Filled.Check, contentDescription = "Color elegido", tint = TextoClaro, modifier = Modifier.size(22.dp))
        }
    }
}

@Preview
@Composable
fun EditarPerfilPreview() {
    MygosTheme {
        EditarPerfilScreen(valeM, EditarPerfilEstado(nombre = "Vale_M", color = valeM.color), {}, {}, {}, {})
    }
}
