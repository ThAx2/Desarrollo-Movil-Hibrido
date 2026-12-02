# Práctica 11: Manejo de archivos y SDCard (Jetpack Compose)

## Funciones
- Escribe, agrega (modifica), lee y elimina archivos `.txt` con `File`, `FileOutputStream` y `FileInputStream`.
- Tres destinos:
  1. **Memoria interna** (`filesDir`).
  2. **SDCard / externo** (`getExternalFilesDirs`): usa la SDCard extraíble si existe; si no, el almacenamiento externo del dispositivo.
  3. **Documents público**: solo en Android 9 (API 28) o anterior, con permisos en tiempo de ejecución.
- Muestra la ruta real, el estado del destino y la lista de archivos.
- Operaciones de archivo fuera del hilo principal.

## Sobre los permisos
`READ/WRITE_EXTERNAL_STORAGE` están declarados con `maxSdkVersion="28"`. Desde Android 10 el
*scoped storage* los vuelve innecesarios para las carpetas propias de la app, y el acceso a carpetas
públicas debe hacerse con MediaStore o el selector de documentos. Por eso:
- En Android 10 o superior (por ejemplo Galaxy A22) no aparece ningún diálogo de permisos y la opción
  "Documents (público)" muestra que no está disponible.
- Para ver el diálogo de permisos hay que usar un **emulador con Android 9 (API 28) o anterior**.

## Ejecución
Abrir en Android Studio, esperar Gradle Sync (SDK 35) y ejecutar (API 24 o superior).

## Pruebas para el laboratorio
1. Memoria interna: escribir "nota" con un texto, Guardar, Leer.
2. Agregar otra línea y Leer: deben aparecer ambas.
3. SDCard / externo: repetir. Observar la ruta y si dice SDCard extraíble.
4. En un emulador API 28: Documents (público) > Solicitar permiso > Guardar > Leer.
5. Probar un nombre inválido (por ejemplo `a/b`) y leer un archivo que no existe.
6. Ver los archivos: Android Studio > Device Explorer (`/data/data/com.example.archivos/files` y
   `/sdcard/Android/data/com.example.archivos/files`).

## Subir a GitHub (repositorio público)
    git init
    git add .
    git commit -m "Práctica 11: archivos en memoria interna y SDCard"
    git branch -M main
    git remote add origin https://github.com/USUARIO/REPOSITORIO.git
    git push -u origin main
