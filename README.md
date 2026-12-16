<div align="center">

# mygos

### Encuentra tu tribu
 
App Android para descubrir eventos e ir acompañado: eliges un evento y la app te arma un grupo con gente afín para ir juntos. **Nadie llega solo.**
 
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android%207.0+-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white)
 
`MVP académico` · `DSY1105 Desarrollo de Aplicaciones Móviles` · `Duoc UC`
 
</div>

## ✨ Funcionalidades
 
| | Funcionalidad | Estado |
|---|---|---|
| 🔐 | **Crear cuenta e iniciar sesión** con validación por campo e íconos | ✅ Listo |
| 🧭 | **Explorar eventos** ordenados por fecha, con filtro por categoría (Todos, Música, Cine, Juegos) y **buscador** por nombre, lugar u organizador | ✅ Listo |
| 📅 | **Fechas reales**: "HOY", "Mañana" o el día de la semana según la fecha del teléfono; los eventos pasados no salen en Explorar | ✅ Listo |
| 🔄 | **Deslizar hacia abajo para recargar** en Explorar y Mis tribus | ✅ Listo |
| 📤 | **Compartir evento** con el menú de Android | ✅ Listo |
| 👥 | **Tribus**: carrusel animado para elegir grupo (la tarjeta sale volando al unirte o saltar), detalle, unirse (una tribu por evento) y salir | ✅ Listo |
| 🎉 | **¡Ya tienes tribu!** con animación de celebración y vibración | ✅ Listo |
| 🗂️ | **Mis tribus** separadas en próximas y pasadas, con sugerencias de eventos donde aún no tienes tribu | ✅ Listo |
| 💬 | **Chat de la tribu** con mensajes guardados en Xano | ✅ Listo |
| 📷 | **Muro de la tribu**: tomar fotos con la **cámara**, subirlas a Xano y dar insignias | ✅ Listo |
| 📍 | **Modo encuentro**: distancia al lugar con **GPS**, "Ya llegué" y cómo llegar | ✅ Listo |
| 🧑‍💼 | **Organizador**: publicar evento (con fecha y hora) y ver mis eventos | ✅ Listo |
| 👤 | **Perfil** con foto, resumen, tu próximo plan, tus intereses y cerrar sesión | ✅ Listo |
| ✏️ | **Editar perfil**: nombre y color del avatar, guardados en Xano | ✅ Listo |
| 🔔 | **Avisos** con el estilo de la app (éxito o error) y vibración al confirmar | ✅ Listo |
| 🖼️ | **Fotos de perfil** ficticias para los usuarios de prueba | ✅ Listo |
| 🌐 | **Foro de la comunidad** con backend en **Xano**: ver, abrir, publicar, editar, borrar y comentar | ✅ Listo |
 
---
 
## 🛠️ Tecnologías
 
- **Kotlin** + **Jetpack Compose** + **Material 3**
- **MVVM**: cada pantalla tiene un `ViewModel` con su estado en `StateFlow`
- **Navigation Compose** con transiciones animadas entre pantallas
- **Cámara**: permiso `CAMERA` en tiempo de ejecución + `FileProvider` + `ActivityResultContracts.TakePicture`
- **GPS**: permisos de ubicación + `FusedLocationProviderClient` (Google Play Services Location)
- **Retrofit** + **Gson** para consumir la API REST hecha en **Xano**, con corrutinas (`suspend`). Todos los datos (cuentas, eventos, tribus, chat, muro y foro) se guardan en Xano
- **SharedPreferences** solo para recordar quién tiene la sesión abierta en el teléfono
- **Avisos**: `SnackbarHost` propio encima de toda la navegación (`ui/componentes/BarraAvisos.kt`) y vibración con `LocalHapticFeedback`
- **Deslizar para recargar** con `PullToRefreshBox` de Material 3
- **Compartir** con un `Intent.ACTION_SEND`
- **Pruebas unitarias** con JUnit en `app/src/test`
- Animaciones de Compose: `AnimatedVisibility`, `animateColorAsState`, `Animatable`, `spring`, `rememberInfiniteTransition`, `animateItem`
- Modales: `AlertDialog` (salir de tribu, cerrar sesión), `DatePickerDialog` y selector de hora
- Tipografías **Nunito** e **Instrument Serif Italic**, paleta propia en `ui/theme`
 
---
 
## 📂 Estructura
 
```
app/src/main/java/com/example/mygos/
├── MainActivity.kt, MygosApp.kt   # Entrada de la app; MygosApp restaura la sesión
├── Datos.kt                       # Modelos: Usuario, Cuenta, Evento, Tribu, Publicacion, Mensaje
├── Fechas.kt                      # Convierte la fecha guardada ("2026-12-20") en HOY, Mañana o el día
├── data/                          # Datos de ejemplo para las previews
├── remote/                        # Retrofit: endpoints de Xano (ForoApi, MygosApi), filas del JSON y cliente
├── repository/                    # Fuente de datos de cada tema (cuentas, eventos, tribus, chat, muro, foro)
├── validacion/Validaciones.kt     # Todas las reglas de los formularios, sin UI
├── viewmodel/                     # Un ViewModel por pantalla, con su estado
├── navegacion/Navegacion.kt       # Rutas, NavHost y guardia de sesión
└── ui/
    ├── componentes/               # Piezas reutilizables: botones, campos, cabecera, barra inferior, avisos
    ├── cuenta/                    # Bienvenida, iniciar sesión, crear cuenta
    ├── eventos/                   # Explorar, detalle de evento, publicar, mis eventos
    ├── tribus/                    # Carrusel, detalle, ya tienes tribu, mis tribus, chat, muro, encuentro
    ├── perfil/                    # Perfil y editar perfil
    ├── foro/                      # Foro de la comunidad (API externa)
    └── theme/                     # Colores, tipografía y tema
```
 
Cada pantalla tiene dos funciones: `XRuta` conecta el ViewModel y `XScreen` solo dibuja (por eso tiene preview).
 
---
 
## 🧾 Rúbrica → dónde está
 
| Indicador | Dónde mirar |
|---|---|
| 2.1.1 Interfaz y navegación | `navegacion/Navegacion.kt`, `ui/` |
| 2.1.2 Formularios con validación visual | `ui/cuenta/CuentaScreen.kt`, `ui/eventos/PublicarEventoScreen.kt`, `CampoTexto` y `CampoSelector` en `ui/componentes` |
| 2.2.1 Validación desacoplada | `validacion/Validaciones.kt` + ViewModels de formularios |
| 2.2.2 Animaciones | tarjeta del carrusel en `ui/tribus/TribusScreen.kt`, celebración en `TribuScreen.kt`, transiciones en `Navegacion.kt`, sacudida en `CampoTexto`, error del login en `CuentaScreen.kt`, pulso en `EncuentroScreen.kt`, `animateItem` en chat |
| 2.3.1 Modularidad y persistencia | paquetes de arriba + todo guardado en Xano (`remote/`, `repository/`) |
| API externa en Xano | `remote/ForoApi.kt`, `remote/MygosApi.kt`, `repository/`, `viewmodel/ForoViewModel.kt`, `ui/foro/ForoScreen.kt` |
| Pruebas unitarias | `app/src/test/java/com/example/mygos/` |
| APK firmado e ícono | `signingConfigs` en `app/build.gradle.kts`, `res/drawable/ic_launcher_*.xml` |
| 2.4.1 Recursos del dispositivo | cámara en `ui/tribus/MuroScreen.kt`, GPS en `ui/tribus/EncuentroScreen.kt`, permisos en `AndroidManifest.xml` |
 
---
 
## 🌐 API externa (Xano)

Toda la app usa un backend propio hecho en [Xano](https://www.xano.com). Xano genera los endpoints REST de cada tabla y los datos quedan guardados en la nube. La app no tiene base de datos local.

| Tabla | Campos | Repositorio |
|---|---|---|
| `usuario` | nombre, iniciales, color, correo, clave | `CuentaRepository` |
| `evento` | titulo, organizador_id, fecha (`aaaa-mm-dd`), lugar, latitud, longitud, asistentes (lista de id)… | `EventoRepository` |
| `tribu` | evento_id, nombre, integrantes (lista de id), cupos, intereses, plan, afinidad | `TribuRepository` |
| `foto_muro` | tribu_id, autor_id, foto (dirección de la imagen) | `MuroRepository` |
| `mensaje` | tribu_id, autor_id, texto | `ChatRepository` |
| `publicacion` | titulo, cuerpo, autor | `ForoRepository` |
| `comentario` | publicacion_id, autor, texto | `ForoRepository` |

Las personas se guardan por su id y el repositorio las cambia por el `Usuario` completo. Las fotos del muro se suben con `POST /subir_foto` (multipart) y en `foto_muro` queda la dirección donde quedó la imagen.

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET / POST | `/usuario` | Iniciar sesión, revisar correo repetido, crear cuenta |
| GET | `/usuario/{id}` | Correo en el perfil |
| PATCH | `/usuario/{id}` | Editar nombre y color del perfil |
| GET / POST | `/evento` | Explorar, publicar evento |
| GET | `/tribu`, `/tribu/{id}` | Tribus de cada evento, revisar cupos antes de unirse |
| PATCH | `/tribu/{id}` | Unirse o salir de una tribu |
| GET / POST | `/mensaje` | Chat de la tribu |
| GET / POST | `/foto_muro` | Muro de la tribu |
| POST | `/subir_foto` | Subir la imagen tomada con la cámara |

Endpoints del foro:

| # | Método | Endpoint | Uso en la app |
|---|---|---|---|
| 1 | GET | `/publicacion` | Lista del foro, las más nuevas primero |
| 2 | GET | `/publicacion/{id}` | Abrir una publicación |
| 3 | POST | `/publicacion` | Publicar |
| 4 | PATCH | `/publicacion/{id}` | Guardar cambios |
| 5 | DELETE | `/publicacion/{id}` | Borrar |
| 6 | GET | `/comentario` | Comentarios de la publicación abierta |
| 7 | POST | `/comentario` | Comentar |

Capas: pantalla (UI) → ViewModel (estado, validación y errores de conexión) → repositorio → `ForoApi` / `MygosApi` (Retrofit). Los repositorios guardan la última lista traída en un `StateFlow`, así las pantallas se actualizan solas después de cada cambio.

---

## 🧪 Pruebas unitarias

```bash
./gradlew testDebugUnitTest
```

- `ValidacionesTest`: correo, clave, fecha y título de publicación.
- `FechasTest`: "Hoy", "Mañana", el día de la semana, eventos pasados y la fecha que entrega el selector.
- `BuscarEventoTest`: el buscador encuentra por nombre, lugar u organizador sin importar tildes ni mayúsculas.
- `InicialesTest`: las iniciales del avatar al crear la cuenta o editar el nombre.
- `UnirseTribuTest`: no deja unirse a una tribu llena ni a una segunda tribu del mismo evento.
- `ForoRepositoryTest`: usa una API falsa (sin internet) para revisar que las publicaciones más nuevas van primero, que al publicar se envía el texto sin espacios sobrantes y que solo llegan los comentarios de la publicación abierta.

---

## 📦 APK firmado

El APK release se firma con `mygos-release.jks`. El keystore y `keystore.properties` (rutas y claves) no se suben al repositorio.

```bash
./gradlew assembleRelease
# queda en app/build/outputs/apk/release/app-release.apk
```

El ícono es propio: los dos anillos de la bienvenida (amarillo y naranja) sobre el fondo oscuro de la app (`res/drawable/ic_launcher_*.xml`).

---

## 🚀 Cómo ejecutarlo
 
1. Clona el repositorio
```bash
   git clone https://github.com/tomihm/Mygos.git
```
2. Ábrelo en **Android Studio** y espera a que sincronice Gradle.
3. Ejecuta en un emulador o dispositivo con **Android 7.0 (API 24)** o superior, con internet (los datos vienen de Xano).
4. Entra con una cuenta de prueba (`vale@mygos.cl`, `nico@mygos.cl` o `cami@mygos.cl`, clave `1234`) o crea una.
5. Para probar el modo encuentro en el emulador: **Extended controls → Location**, fija un punto cerca de Santiago centro (por ejemplo -33.4489, -70.6693).
 
---
 
## 🗺️ Próximos pasos
 
- [ ] Ubicación real del evento al publicarlo
- [ ] Foto de perfil tomada con la cámara
- [ ] Mapa dentro del modo encuentro
---
 
## 📸 Créditos
 
Las fotos de ejemplo de los eventos vienen de Wikimedia Commons. El detalle de autores y licencias está en [`CREDITOS_IMAGENES.md`](CREDITOS_IMAGENES.md).
 
---
 
<div align="center">
Hecho por **[Tomás Hernández](https://github.com/tomihm)** · Estudiante de Analista Programador en Duoc UC
 
</div>
