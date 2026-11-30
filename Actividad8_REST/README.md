# REST Explorer — Actividad 8.1 (Arquitectura REST)

Aplicación Android nativa en **Kotlin + Jetpack Compose (Material 3)** que consume la API
pública **JSONPlaceholder** (`https://jsonplaceholder.typicode.com/`) para demostrar el
consumo de un servicio REST: métodos HTTP, códigos de estado, estructura del cuerpo JSON y
mapeo de campos JSON a recursos de la interfaz.

---

## 1. Requisitos cubiertos

| Requisito de la actividad | Dónde se demuestra |
|---|---|
| Uso de los métodos HTTP `GET`, `POST`, `PUT`, `DELETE` | Lista de publicaciones (GET), formulario "Nueva publicación" (POST), menú de cada tarjeta → Editar (PUT) y Eliminar (DELETE) |
| Códigos de estado `200`, `201`, `404` | Pestaña **HTTP**: cada petición muestra método, código, mensaje, `Content-Type`, duración y cuerpo. Un `Snackbar` confirma la operación con el código real (`201 Created`, `200 OK`) |
| Estructura del cuerpo JSON: primitivos, listas y objetos anidados | Pestaña **Usuarios** (`address` → `geo` y `company` son objetos anidados) y el visor **JSON** de cada recurso |
| Mapeo de campos JSON a recursos multimedia | `id` de la publicación → URL de la miniatura remota; `email` del usuario → URL del avatar remoto (Coil) |

---

## 2. Endpoints consumidos

```
GET    /posts                  → lista de publicaciones
GET    /posts/{id}/comments    → comentarios anidados de una publicación
GET    /users                  → usuarios con objetos anidados
POST   /posts                  → 201 Created
PUT    /posts/{id}             → 200 OK
DELETE /posts/{id}             → 200 OK
```

> JSONPlaceholder es una API de pruebas: `POST`, `PUT` y `DELETE` se **simulan** en el
> servidor y no persisten. La app lo indica explícitamente en el diálogo de eliminación.

---

## 3. Arquitectura

Flujo unidireccional en capas; la interfaz nunca conoce Retrofit ni los DTO.

```
Compose (UI)  →  ViewModel (StateFlow)  →  Repository  →  Retrofit + OkHttp  →  API REST
                        ↑                                      │
                        └────── HttpMonitor ← MonitoringInterceptor
```

```
app/src/main/java/com/example/actividad8rest/
├── core/                    HttpMonitor, errores legibles, utilidades JSON
├── data/
│   ├── remote/              DTOs, JsonPlaceholderApi, RetrofitClient,
│   │                        MonitoringInterceptor, HttpEvento
│   └── repository/          JsonPlaceholderRepository
├── domain/
│   ├── model/               Publicacion, Usuario, Comentario
│   └── mapper/              DTO ⇄ modelo de dominio
├── presentation/
│   ├── posts/               lista, tarjeta, formulario, detalle + comentarios
│   ├── users/               lista de usuarios con objetos anidados
│   ├── diagnostics/         historial HTTP en vivo
│   └── components/          estados de carga/error, chips de método, visor JSON
└── ui/theme/                paleta Material 3 (azul/slate), tipografía
```

**Decisiones técnicas**

- **Retrofit 2 + OkHttp + kotlinx.serialization**: cliente REST tipado y conversión de JSON
  sin reflexión.
- **`MonitoringInterceptor`**: intercepta cada respuesta y publica un `HttpEvento` en
  `HttpMonitor` (un `StateFlow` global). Así la pestaña de diagnóstico muestra el tráfico
  real de la app sin duplicar llamadas.
- **Estado por `StateFlow` + `data class` inmutable** en cada ViewModel; navegación por
  estado (`rememberSaveable`) para mantener el proyecto simple.
- **Coil** para las imágenes remotas y **Material 3** con color dinámico desactivado para
  conservar la identidad visual.

---

## 4. Pantallas

| # | Pantalla | Archivo |
|---|---|---|
| 1 | Publicaciones (`GET /posts`) con búsqueda local | `capturas/01_publicaciones.png` |
| 2 | Formulario de alta (`POST /posts`) | `capturas/02_formulario_post.png` |
| 3 | Detalle + comentarios (`GET /posts/{id}/comments`) | `capturas/03_detalle_comentarios.png` |
| 4 | Usuarios con objetos anidados (`GET /users`) | `capturas/04_usuarios_anidados.png` |
| 5 | Diagnóstico HTTP (métodos, códigos, tiempos) | `capturas/05_diagnostico_http.png` |
| 6 | Visor JSON y confirmación de estado | `capturas/06_visor_json.png` |

Las capturas son **mockups renderizados** (HTML/CSS en `mockups/pantallas.html`) con las
mismas medidas, tipografía y colores de la app.

---

## 5. Compilación

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

- `compileSdk 37` · `minSdk 24` · AGP 9.4.1 · Gradle 9.6
- APK resultante: `app/build/outputs/apk/debug/app-debug.apk`
- Permiso requerido: `android.permission.INTERNET`

---

## 6. Autor

Práctica de la materia **Desarrollo Móvil Híbrido** — Actividad 8.1.
