# Práctica 09: Galería de Imágenes (Jetpack Compose + Coil)

## Funciones
- Cuadrícula adaptativa con `LazyVerticalGrid` y `GridCells.Adaptive(100.dp)`.
- Carga asíncrona con `AsyncImage` de Coil.
- Estados de carga (placeholder e indicador circular) y de error.
- Vista de detalle con zoom por pellizco, botón Reintentar y regreso con Atrás.
- La posición del scroll se conserva al volver del detalle.
- Caché en memoria (25 %) y en disco (50 MB). Miniaturas de 400 px.
- La tarjeta "Prueba de error" usa una URL inválida a propósito.

## Ejecución
1. Abrir la carpeta `GaleriaImagenes` en Android Studio (Ladybug o posterior).
2. Esperar a que termine Gradle Sync (requiere internet e instalar el SDK 35).
3. Ejecutar en un emulador o dispositivo con Android 7.0 (API 24) o superior.

## Estructura
- `GaleriaApp.kt`: configuración de Coil (cachés).
- `data/Photo.kt`: modelo y lista de imágenes (picsum.photos).
- `ui/GalleryApp.kt`: navegación entre pantallas.
- `ui/GalleryScreen.kt`: cuadrícula.
- `ui/DetailScreen.kt`: vista ampliada.
- `ui/NetworkImage.kt`: estados de carga y error.

## Subir a GitHub
    git init
    git add .
    git commit -m "Práctica 09: galería de imágenes con Compose y Coil"
    git branch -M main
    git remote add origin https://github.com/USUARIO/REPOSITORIO.git
    git push -u origin main

## Evidencias a capturar
- [ ] Cuadrícula en vertical
- [ ] Cuadrícula en horizontal (cambian las columnas)
- [ ] Estado de carga
- [ ] Estado de error
- [ ] Vista de detalle
- [ ] Video corto del scroll
- [ ] Android Studio Profiler (memoria) durante el scroll
