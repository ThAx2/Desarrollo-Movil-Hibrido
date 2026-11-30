# Práctica 10: Uso de la Cámara y Permisos (Jetpack Compose)

## Funciones
- Permiso CAMERA en tiempo de ejecución (`RequestPermission`).
- Manejo de permiso denegado y acceso a Ajustes.
- Captura con `ActivityResultContracts.TakePicture` y la cámara nativa.
- `FileProvider` para compartir un archivo de la caché privada. No requiere permiso de almacenamiento.
- La foto se muestra con Coil. La caché es temporal: la foto no se guarda en la galería.

## Ejecución
Abrir en Android Studio, esperar Gradle Sync (SDK 35) y ejecutar en
un dispositivo o emulador con cámara (API 24 o superior).

## Pruebas
1. Instalar y pulsar "Solicitar permiso".
2. Denegar y revisar el mensaje.
3. Solicitar de nuevo y conceder (o usar "Abrir Ajustes" si aparece).
4. Tomar una foto y confirmarla; revisar la vista previa.
5. Tomar otra y cancelar; debe conservarse la anterior.
6. Girar el teléfono; la foto debe seguir visible.

Para repetir el flujo de permisos: borrar los datos de la app o desinstalarla.

## Subir a GitHub (repositorio público)
    git init
    git add .
    git commit -m "Práctica 10: cámara y permisos con Compose"
    git branch -M main
    git remote add origin https://github.com/USUARIO/REPOSITORIO.git
    git push -u origin main
