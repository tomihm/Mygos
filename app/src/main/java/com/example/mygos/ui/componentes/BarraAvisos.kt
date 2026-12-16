package com.example.mygos.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mygos.ui.theme.BotonOscuro
import com.example.mygos.ui.theme.Naranja
import com.example.mygos.ui.theme.Nunito
import com.example.mygos.ui.theme.TextoClaro
import com.example.mygos.ui.theme.Verde
import com.example.mygos.viewmodel.Avisos

// SnackbarHost solo guarda texto; aqui se agrega si es error para pintar el icono y color
private class AvisoVisual(override val message: String, val esError: Boolean) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction = false
    override val duration = SnackbarDuration.Short
}

// Va una sola vez encima de toda la navegacion (MainActivity). Muestra los avisos de uno en uno
// y hace vibrar el telefono: suave si salio bien, distinto si hubo error
@Composable
fun BarraAvisos(modifier: Modifier = Modifier) {
    val estado = remember { SnackbarHostState() }
    val vibracion = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        Avisos.avisos.collect { aviso ->
            vibracion.performHapticFeedback(if (aviso.esError) HapticFeedbackType.Reject else HapticFeedbackType.Confirm)
            estado.showSnackbar(AvisoVisual(aviso.texto, aviso.esError))
        }
    }
    SnackbarHost(hostState = estado, modifier = modifier) { datos ->
        val esError = (datos.visuals as? AvisoVisual)?.esError == true
        val forma = RoundedCornerShape(16.dp)
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .shadow(12.dp, forma)
                .clip(forma)
                .background(BotonOscuro)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (esError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = if (esError) Naranja else Verde,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(datos.visuals.message, color = TextoClaro, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }
}
